package org.bellasprak.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String ORIGIN = "https://bellasprak.invalid";
    private static final int OPEN_FILE = 1;
    private static final int SAVE_BACKUP = 2;
    private final Handler main = new Handler(Looper.getMainLooper());
    private WebView web;
    private AndroidSpeech speech;
    private ValueCallback<Uri[]> fileCallback;
    private byte[] pendingBackup;

    @Override public void onCreate(Bundle savedState) {
        super.onCreate(savedState);
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(245, 247, 251));
        WebView.setWebContentsDebuggingEnabled(
            (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(true); // File inputs read only the URI granted by the picker.
        web.getSettings().setBlockNetworkLoads(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String path = uri.getEncodedPath();
                if (!"GET".equals(request.getMethod()) || !ORIGIN.equals(uri.getScheme() + "://" + uri.getEncodedAuthority()) ||
                    path == null || !path.matches("/(?:lingodeck\\.html|assets/(?:css|icons|js)/[a-zA-Z0-9.-]+)")) {
                    return missingResource();
                }
                String mime = path.endsWith(".js") ? "text/javascript" : path.endsWith(".css") ? "text/css"
                    : path.endsWith(".svg") ? "image/svg+xml" : "text/html";
                try {
                    return new WebResourceResponse(mime, "UTF-8", 200, "OK",
                        java.util.Collections.singletonMap("Content-Security-Policy", "default-src 'none'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'"),
                        getAssets().open(path.substring(1)));
                } catch (IOException error) {
                    return missingResource();
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), OPEN_FILE);
                } catch (android.content.ActivityNotFoundException error) {
                    fileCallback = null;
                    callback.onReceiveValue(null);
                    notifyUser("No file picker is available.");
                }
                return true;
            }
        });
        speech = new AndroidSpeech(this, new AndroidSpeech.Events() {
            @Override public void voicesChanged() { publishVoices(); }
            @Override public void progress(String id, String event) {
                main.post(() -> runScript("Bellasprak.android.receive(" + JSONObject.quote(id)
                    + "," + JSONObject.quote(event) + ")"));
            }
        }, main::post);
        web.addJavascriptInterface(new Bridge(), "BellasprakNative");
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            web.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets padding = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(padding.left, padding.top, padding.right, padding.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        web.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(web);
        web.loadUrl(ORIGIN + "/lingodeck.html");
    }

    private static WebResourceResponse missingResource() {
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
            java.util.Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
    }

    private void runScript(String script) {
        if (web != null) {
            web.evaluateJavascript("if (window.Bellasprak && Bellasprak.android) {" + script + "}", null);
        }
    }

    private void publishVoices() {
        runScript("Bellasprak.android.setVoices(" + speech.voices() + ")");
    }

    private final class Bridge {
        @JavascriptInterface public void discoverVoices() {
            main.post(MainActivity.this::publishVoices);
        }

        @JavascriptInterface public void speak(String id, String text, String language, String voice, float rate) {
            main.post(() -> speech.speak(id, text, language, voice, rate));
        }

        @JavascriptInterface public void cancelSpeech() {
            main.post(speech::stop);
        }

        @JavascriptInterface public void saveBackup(String filename, String json) {
            main.post(() -> {
                if (pendingBackup != null) return;
                pendingBackup = json.getBytes(StandardCharsets.UTF_8);
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json")
                    .putExtra(Intent.EXTRA_TITLE, filename);
                try {
                    startActivityForResult(intent, SAVE_BACKUP);
                } catch (android.content.ActivityNotFoundException error) {
                    pendingBackup = null;
                    notifyUser("No file picker is available.");
                }
            });
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == OPEN_FILE && fileCallback != null) {
            ValueCallback<Uri[]> callback = fileCallback;
            fileCallback = null;
            callback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
        }
        if (request == SAVE_BACKUP) {
            byte[] backup = pendingBackup;
            pendingBackup = null;
            if (result != RESULT_OK || data == null || data.getData() == null || backup == null) return;
            Uri destination = data.getData();
            new Thread(() -> {
                try (OutputStream output = getContentResolver().openOutputStream(destination, "wt")) {
                    if (output == null) throw new IOException("Backup destination unavailable");
                    output.write(backup);
                } catch (IOException | SecurityException error) {
                    main.post(() -> notifyUser("The library backup could not be saved."));
                    return;
                }
                main.post(() -> notifyUser("Library backup saved."));
            }, "library-backup").start();
        }
    }

    private void notifyUser(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (speech != null) publishVoices();
    }

    @Override protected void onPause() {
        speech.stop();
        runScript("Bellasprak.android.pause()");
        super.onPause();
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(function () { var open = document.querySelector('dialog[open]');"
            + " if (!open) return false; open.close(); return true; }())",
            closed -> { if (!"true".equals(closed)) finish(); });
    }

    @Override protected void onDestroy() {
        speech.close();
        web.destroy();
        web = null;
        super.onDestroy();
    }
}
