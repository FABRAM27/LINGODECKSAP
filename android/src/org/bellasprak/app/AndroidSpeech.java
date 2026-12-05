package org.bellasprak.app;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;

final class AndroidSpeech {
    interface Events {
        void voicesChanged();
        void progress(String id, String event);
    }

    private final TextToSpeech engine;
    private final Events events;
    private boolean ready;

    AndroidSpeech(Context context, Events events, java.util.concurrent.Executor mainThread) {
        this.events = events;
        engine = new TextToSpeech(context, status -> mainThread.execute(() -> {
            ready = status == TextToSpeech.SUCCESS;
            if (ready) {
                engineListener();
            }
            events.voicesChanged();
        }));
    }

    private void engineListener() {
        engine.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { events.progress(id, "start"); }
            @Override public void onDone(String id) { events.progress(id, "end"); }
            @Override public void onError(String id) { events.progress(id, "synthesis-failed"); }
            @Override public void onError(String id, int code) { onError(id); }
            @Override public void onStop(String id, boolean interrupted) { events.progress(id, "canceled"); }
        });
    }

    JSONArray voices() {
        JSONArray result = new JSONArray();
        Set<Voice> voices = ready ? engine.getVoices() : Collections.emptySet();
        if (voices == null) return result;
        for (Voice voice : voices) {
            if (voice.getLocale().getLanguage().isEmpty()) continue;
            try {
                JSONObject item = new JSONObject();
                item.put("name", voice.getName());
                item.put("voiceURI", voice.getName());
                item.put("lang", voice.getLocale().toLanguageTag());
                item.put("localService", !voice.isNetworkConnectionRequired());
                item.put("quality", voice.getQuality());
                item.put("installed", voice.getFeatures() == null ||
                    !voice.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED));
                result.put(item);
            } catch (JSONException error) {
                throw new IllegalStateException(error);
            }
        }
        return result;
    }

    void speak(String id, String text, String languageTag, String voiceName, float rate) {
        if (!ready || text.length() > TextToSpeech.getMaxSpeechInputLength()) {
            events.progress(id, "synthesis-failed");
            return;
        }
        Set<Voice> voices = engine.getVoices();
        Voice selected = voices == null ? null : voices.stream()
            .filter(voice -> voice.getName().equals(voiceName)).findFirst().orElse(null);
        int status = selected == null
            ? engine.setLanguage(Locale.forLanguageTag(languageTag))
            : engine.setVoice(selected);
        if (status < TextToSpeech.SUCCESS ||
            engine.setSpeechRate(rate) != TextToSpeech.SUCCESS ||
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) {
            events.progress(id, "synthesis-failed");
        }
    }

    void stop() {
        if (ready) engine.stop();
    }

    void close() {
        ready = false;
        engine.stop();
        engine.shutdown();
    }
}
