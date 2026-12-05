# Build, test, and release

[Documentation home](handbook.md) · [Verification log](verification.md) · [Troubleshooting](troubleshooting.md#build-and-launch)

## From a clean checkout

```sh
git clone https://github.com/FABRAM27/LINGODECKSAP.git
cd LINGODECKSAP
git rev-parse HEAD
```

For the source and tests inspected for this handbook, use `git switch --detach fb394e2fcc94327609124a6840d3c01e2b86659c`. For the released application and artifacts, use `git fetch --tags` and inspect `v1.0.0-android`. The [verification log](verification.md) records the actual checkout and toolchain.

### Browser edition

The browser build is the existing `lingodeck.html` and `assets/` tree. Python 3 is sufficient to serve it locally, with no npm install required for users.

```sh
python -m http.server 8765 --bind 127.0.0.1
```

Open [http://127.0.0.1:8765/lingodeck.html](http://127.0.0.1:8765/lingodeck.html). Keep using that exact address and browser profile for the same library. `localhost` and `127.0.0.1` use separate origins. The browser ZIP contains the same entry and assets. Extract both and serve them using the command above, or open the HTML directly in a browser that allows local files. Successful startup shows Source with prefilled sample text and an enabled **Parse data** button once IndexedDB initialization completes. [Sample exercise](usage.md#sample-session)

To create the browser distribution ZIP from the checkout root:

```sh
mkdir -p android/build
zip -r android/build/Bellasprak-browser.zip lingodeck.html assets
unzip -t android/build/Bellasprak-browser.zip
```

### Tests

Use Node.js 20 or newer and npm. Playwright 1.62.1 is pinned in the [lockfile](../package-lock.json). Install a compatible Chromium, plus its system dependencies as needed.

```sh
npm ci
npx playwright install chromium
npm run test:unit
npm run test:browser
npm test
```

The full command runs both suites with test-file concurrency 1. The browser suite uses `CHROMIUM_PATH` if set, otherwise `/usr/bin/chromium` if it exists, otherwise Playwright's installed browser. With system Chromium available, `npx playwright install chromium` can be omitted for this suite. The runner serves the real assets over loopback. Expect a summary with no unexpected failures. A managed-policy `file:` skip is scoped to direct opening. Test time depends on the host. [Scripts](../package.json) · [Unit cases](../tests/modules.test.cjs) · [Browser cases](../tests/browser.test.cjs) · [Test server](../tests/helpers/static-server.cjs)

### Android edition

Use Bash, JDK 17 or newer, `zip`, Android SDK command-line tools for SDK setup, Platform 35, and Build Tools 35.0.0. Add platform-tools for `adb`. [Build script](../android/build.sh) · [Manifest](../android/AndroidManifest.xml)

```sh
export ANDROID_HOME=/path/to/android/sdk
sdkmanager "platforms;android-35" "build-tools;35.0.0" "platform-tools"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
javac -version
adb version
```

Set `BELLASPRAK_KEYSTORE` to an authorized keystore path outside the checkout, `BELLASPRAK_KEY_ALIAS` to its key alias and `BELLASPRAK_STORE_PASSWORD` through an approved secret channel. `ANDROID_SDK_ROOT` is accepted if `ANDROID_HOME` is unset. The build needs an alias whose key password works with the supplied store password, since the current script only passes `--ks-pass`.

For a local installation test, create a disposable key. Use a writable scratch directory outside the checkout and a local test password. Remove these variables from your shell after testing.

```sh
signing_scratch=$(mktemp -d)
export BELLASPRAK_KEYSTORE="$signing_scratch/handbook-test.p12"
export BELLASPRAK_KEY_ALIAS=handbook-test
read -rsp 'Disposable keystore password: ' BELLASPRAK_STORE_PASSWORD
printf '\n'
export BELLASPRAK_STORE_PASSWORD
keytool -genkeypair -keystore "$BELLASPRAK_KEYSTORE" \
  -alias "$BELLASPRAK_KEY_ALIAS" -keyalg RSA -keysize 2048 -validity 30 \
  -dname 'CN=Bellasprak handbook test' -storepass:env BELLASPRAK_STORE_PASSWORD
android/build.sh
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs android/build/Bellasprak.apk
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging android/build/Bellasprak.apk
```

The script copies the browser files into APK assets, compiles resources with AAPT2, compiles Java with `--release 8`, converts it with D8, adds `classes.dex`, zipaligns, signs and verifies. The default output is `android/build/Bellasprak.apk`; an optional path argument chooses another location. Expect package `org.bellasprak.app`, API minimum 26 and target 35, versionCode 1 and versionName 1.0.0 at this baseline. The build has no Gradle or application runtime npm step.

Open the published APK on an Android device and authorize installs from the opening app if prompted. For a test device with USB debugging enabled, authorize the workstation and run:

```sh
adb devices -l
adb install -r android/build/Bellasprak.apk
adb shell am start -n org.bellasprak.app/.MainActivity
adb shell pm path org.bellasprak.app
```

Expect `Success` from installation and a package path. Also check for a visible, interactive Source screen. A package path by itself establishes installation only. A test key cannot update an installation signed by the release key. Prefer a separate device or AVD for a disposable-key build. See [signature mismatch recovery](troubleshooting.md#build-and-launch). For Chrome inspection of a test build, set `BELLASPRAK_DEBUGGABLE=1` and pass an alternate output path to the build script. Use `chrome://inspect/#devices` with an attached authorized device. The published build uses the default non-debuggable manifest.

## Signing access and versioning

Ask the repository owner or delegated Android release maintainer for authorized access to the existing release signer through their approved private channel. The 1.0.0 signer was created outside the checkout in a private build workspace. The repository contains the signed APK and public certificate, and has no documented durable credential store or release-signing automation. Confirm who holds the production keystore and how it is backed up before committing to an update. Keep the keystore and password off GitHub, out of logs, and outside the checkout. The existing APK's signing certificate SHA-256 is `e5b40429573fd0fcc536304a4468798346428392919eaa531a910639c651d772`. Verify it against the downloaded release before using it to confirm signer continuity.

For an in-place Android update, keep the package ID and production signer, increase `versionCode` and set `versionName` in [AndroidManifest.xml](../android/AndroidManifest.xml). Keep the asset origin stable for existing IndexedDB. Check a backup and an upgrade on a device with existing sample data. A new unrelated signing key requires an install migration decision. Export and verify a backup before any uninstall. Production signer access and an upgrade test are tracked in [verification](verification.md).

## Publish a version

The existing public release uses `v1.0.0-android` and stores `distribution/Bellasprak.apk` plus `distribution/Bellasprak-browser.zip` on the tag commit. The release page links directly to those files. Its Releases asset list is empty. The 1.0.0 uploader received HTTP 401 on the separate upload endpoint, so the tagged-file approach was used. Preserve existing tags and downloads.

1. With repository write permission and a verified production signer, choose the version, run tests and record the exact source SHA. Build the non-debuggable APK and create the browser ZIP from that source. Check the signature, certificate, version metadata and archive contents. Run the device and browser smoke tests and state outstanding gaps in the release record.
2. From a clean, committed source revision, use a detached distribution worktree to keep binaries on a new release tag. Set `release_tag` to the new version tag and `dist_worktree` to an unused path. Use the actual audited artifact paths if they differ from the defaults.

   ```sh
   release_tag=vX.Y.Z-android
   dist_worktree=/path/to/unused-distribution-worktree
   git worktree add --detach "$dist_worktree" HEAD
   mkdir -p "$dist_worktree/distribution"
   cp android/build/Bellasprak.apk android/build/Bellasprak-browser.zip "$dist_worktree/distribution/"
   git -C "$dist_worktree" add distribution
   git -C "$dist_worktree" commit -m "Distribute Bellasprak $release_tag"
   git -C "$dist_worktree" tag -a "$release_tag" -m "Bellasprak $release_tag"
   git push origin "refs/tags/$release_tag"
   ```

3. Prepare release notes with version, source commit, two versioned links of the form `https://github.com/FABRAM27/LINGODECKSAP/raw/refs/tags/<tag>/distribution/<filename>`, and actual verification outcomes. With GitHub release permission, create the entry using `gh release create "$release_tag" --verify-tag --title "Bellasprak $release_tag" --notes-file /path/to/release-notes.md`. Update the root README's download links and retain the browser edition. If deleting or changing old artifacts is proposed, resolve that separately with the maintainer.
4. Re-download the public APK and ZIP with `curl -fL`, compare hashes against the staged artifacts, verify the APK signature and inspect the ZIP. Open the public release and branch README links. The URLs resolve through the published version tag. Preserve that tag to keep the downloads stable. [Current release](https://github.com/FABRAM27/LINGODECKSAP/releases/tag/v1.0.0-android)

## 1.0.0 artifact reference

| Artifact in release tag | Confirmed SHA-256 |
| --- | --- |
| `distribution/Bellasprak.apk` | `353bdf206baf26b9a06c0332141288ae62faba23b3ce0ab3c61592bd3e955a3a` |
| `distribution/Bellasprak-browser.zip` | `7f43901813def7293e2340235b641934a777ffa30317e2b88ae3f288d4d59e94` |

A fresh build with a disposable key is tested for successful build and signature verification. Its APK bytes and certificate are expected to differ from the release.
