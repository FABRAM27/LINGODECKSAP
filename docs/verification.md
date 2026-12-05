# Verification checklist and handoff

[Documentation home](handbook.md) · [Known gaps and next checks](troubleshooting.md#known-gaps-and-next-checks)

## Scope and counting

The initial checklist comes from the reachable controls in [lingodeck.html](../lingodeck.html), dynamic actions and optional browser callbacks in [app.js](../assets/js/app.js), both speech backends, IndexedDB and file formats, the Android build, and the release artifacts. The seven milestone groups are represented below. This inventory added explicit rows for origin/conflict recovery, optional browser-agent callbacks, and artifact provenance because they affect a fresh checkout. Android runtime, audible speech, and signing-access checks are separate from source inspection and mocks. Windows PWA installation is outside current product scope because it is an assessment only.

**Content** tracks whether the relevant guide, evidence or unblock instruction exists. **Verified** means the content and claim or procedure were checked at the stated scope. **Written** means verification is pending. **Blocked** means a prerequisite or environment prevented completion and the row points to a next check. **Missing** means the content is absent. **Not applicable** is excluded from both denominators. A written blocker counts toward coverage without increasing verified completion.

**Documentation coverage is 34/34 (100%). Verified completion is 28/34 (82.4%).** The applicable rows include 28 Verified and 6 Blocked. One Not applicable row is excluded.

## Acceptance checklist

| Check | Documentation | Content | Evidence and next check | Status |
| --- | --- | --- | --- | --- |
| 1.1 Purpose, audience and typical session | [Start here](handbook.md#start-here) | Yes | Product README, original Source/Practice brief, sample exercise H1–H3 | Verified |
| 1.2 History, product rationale and missing decisions | [Purpose and decisions](handbook.md#purpose-and-decisions) | Yes | Compared original brief, Git history, release configuration and current modules. [Open rationale questions](troubleshooting.md#known-gaps-and-next-checks) | Verified |
| 1.3 Pronunciation quality and predictable selection | [Preferred Voices](voices.md) | Yes | Historical natural-voice request and actual defaults/ranking traced. Audible results tracked separately below. | Verified |
| 2.1 Source controls, supported imports and overlap handling | [Source and decks](usage.md#source-and-decks) | Yes | Browser session H3 and parser/file input/overlap regressions | Verified |
| 2.2 Deck tree, retrieval, metadata retention, deletion and review markers | [Source and decks](usage.md#source-and-decks) | Yes | Source handlers, retention, deck deletion and completion tests | Verified |
| 2.3 Practice navigation, loops, progress, shuffle and Focus | [Practice](usage.md#practice) | Yes | Matched controls and tests for rounds, progress and preserved answers | Verified |
| 2.4 Fields, answers, references, repeat, Useful Keys and shortcuts | [Practice](usage.md#practice) | Yes | Checked UI and targeted suite cases, including correctly checked handoff answer | Verified |
| 2.5 Appearance and display scale | [Appearance and Voices](usage.md#appearance-and-voices) | Yes | Settings markup and CSS, viewport/appearance tests, 110% backup transfer in H3 | Verified |
| 2.6 Voices usage and locale assignment | [Appearance and Voices](usage.md#appearance-and-voices) | Yes | UI inspection and mocked browser preview, row, column and replay cases | Verified |
| 2.7 Backup, restore and format compatibility | [Library backup and restore](usage.md#library-backup-and-restore) | Yes | Browser JSON through a second profile running the unpacked release; validation and legacy regression tests | Verified |
| 2.8 Android picker and cross-edition transfer | [Resume Android verification](troubleshooting.md#resume-android-verification) | Yes | Native handoff in source. Renderer blocked picker in the release test. Execute step 4 on a working device. | Blocked |
| 3.1 Entry points, module map and optional agent callbacks | [Architecture](architecture.md) | Yes | Entry script order, native Activity and callback registration checked, browser optional-API tests passed | Verified |
| 3.2 Import, practice and settings flows to persisted state | [Flow traces](architecture.md#flow-traces-and-first-tests) | Yes | Verified named source symbols and corresponding tests | Verified |
| 3.3 Backup and restore flows through both editions | [Flow traces](architecture.md#flow-traces-and-first-tests) | Yes | Matched browser and Android code to listed ownership, browser round trip passed | Verified |
| 3.4 Speech flow and edition boundary | [Playback lifecycle](voices.md#playback-lifecycle) | Yes | JS-to-native bridge and callback code traced, engine behavior tracked separately | Verified |
| 4.1 Browser run from clean checkout and ZIP | [Browser edition](build-release.md#browser-edition) | Yes | Python HTTP from clean clone and extracted ZIP, H2–H3 | Verified |
| 4.2 Test prerequisites, exact commands and expected scope | [Tests](build-release.md#tests) | Yes | Clean `npm ci` and `npm test` with system Chromium, 72 passes and one scoped skip | Verified |
| 4.3 Android SDK build, signing inputs and output | [Android edition](build-release.md#android-edition) | Yes | Fresh clone plus Android Platform 35/Build Tools 35.0.0 and disposable signer produced verified APK | Verified |
| 4.4 Published artifacts, tag, version and signature | [Artifact reference](build-release.md#100-artifact-reference) | Yes | Release/API and tagged files checked, public SHA-256 and certificate verified | Verified |
| 4.5 Production signing access, documented release procedure and upgrade | [Signing](build-release.md#signing-access-and-versioning) · [Publish a version](build-release.md#publish-a-version) | Yes | Historical 1.0.0 tag/release inspected. Confirm production signer custody, repeat publication with authorized credentials at next version, and run in-place upgrade. | Blocked |
| 4.6 Android install and runtime smoke | [Android edition](build-release.md#android-edition) | Yes | Historical emulator installation confirmed, launch failed. Resume steps 1–2 with a supported device or accelerated AVD. | Blocked |
| 5.1 Discovery, exact/family match, metadata ranking, absent and bad saved values | [Decision table](voices.md#decision-table) | Yes | Compared both rank functions, known backup fields, tests and platform fallback paths | Verified |
| 5.2 Locale/rate persistence and inventory changes | [Persistence](voices.md#persistence) | Yes | IndexedDB and backup validator traced, restored speed and fresh-selection behavior checked with mocks | Verified |
| 5.3 Text, locale, rate, sequence, errors, stop and callback ownership | [Playback lifecycle](voices.md#playback-lifecycle) | Yes | Source walkthrough plus Chromium mocks, including local retry and stale cancellation | Verified |
| 5.4 Scoped engine matrix and historical release provenance | [Voices verification](voices.md#verification) | Yes | GitHub release notes checked against reported 1.0.0 simulated bridge and emulator results | Verified |
| 5.5 Real Android inventory/selection, rate, sequence and cancellation | [Resume Android verification](troubleshooting.md#resume-android-verification) | Yes | WebView blocker, no real callback/engine run. Execute steps 2–3 with engine and version recorded. | Blocked |
| 5.6 Real audible pronunciation in the study browser and Android | [Voices verification](voices.md#verification) | Yes | No audible acceptance evidence. Listen on the target browser and Galaxy/accelerated AVD, record the actual phrases and output. | Blocked |
| 6.1 Build and launch diagnosis | [Build and launch](troubleshooting.md#build-and-launch) | Yes | Matched diagnostics to build inputs, package metadata, historical emulator crash and local browser HTTP | Verified |
| 6.2 Empty/incorrect voices and silent playback diagnosis | [Voices and playback](troubleshooting.md#voices-and-playback) | Yes | Compared instructions with actual inventory fields, native methods and mock tests | Verified |
| 6.3 Import, restore and storage error diagnosis | [Import, restore and storage](troubleshooting.md#import-restore-and-storage) | Yes | Browser invalid input, denied storage and conflict cases passed; native picker tracked in 2.8 | Verified |
| 6.4 Open issues, last results and steps to resume | [Known gaps](troubleshooting.md#known-gaps-and-next-checks) | Yes | Baseline included with next steps for each issue, H5 | Verified |
| 6.5 Browser direct-file launch with ordinary user policy | [Browser edition](build-release.md#browser-edition) | Yes | Managed Debian Chromium blocked `file:`. Reopen the same unpacked path twice in a normal browser to verify IndexedDB. | Blocked |
| 7.1 Start here and fresh-chat exercise | [Handbook](handbook.md#start-here) · [Handoff self-check](#handoff-self-check) | Yes | Author self-check H1–H5 recorded, with supported workflows and open native scope | Verified |
| 7.2 Default-branch publication and reachable links | [Documentation index](handbook.md) · [Publication](#publication) | Yes | GitHub default branch and rendered README link checked. All eight documentation pages opened and 26 linked files matched the committed bytes. Relative targets and anchors checked. | Verified |
| 7.3 Windows PWA installation | [Assessment](pwa-assessment.md) | Yes | A proposed Windows PWA is outside the current application and release inventory. | Not applicable |

## Clean-checkout log

- Source cloned from `origin/main` at `fb394e2fcc94327609124a6840d3c01e2b86659c`. Host was Debian 13 x86_64 with Python 3.12.14, Node 24.19.0, npm 11.9.0, Chromium 154.0.8037.57 and Playwright 1.62.1. Used `npm ci --cache <writable scratch cache>` and `npm test`. Results were 72 passed, zero failed and one direct-file policy skip.
- Used `python -m http.server 8765 --bind 127.0.0.1` in the clean clone and another loopback port for the unpacked published browser ZIP. Browser automation exercised the documented sample and .txt file path against actual static files. [Handoff self-check](#handoff-self-check)
- Android SDK Platform 35 and Build Tools 35.0.0 were prepared from the official SDK packages, with Temurin JDK 21.0.13.1. Ran `keytool -genkeypair` with a disposable alias, `android/build.sh`, `apksigner verify --verbose` and `aapt2 dump badging`. The build succeeded with Java 8 target/deprecation warnings. Signature v2 and v3 and package metadata were confirmed. `/dev/kvm` and an attached Android device were unavailable for this handbook run. SDK Manager bootstrap and production signing were outside the run.
- Queried the public GitHub release, fetched both versioned download URLs, compared bytes with the tagged files, ran `unzip -t`, and verified the published APK certificate. See [artifact hashes](build-release.md#100-artifact-reference). The tagged app/build files matched this source baseline. The release description documents product behavior. Historical test results below come from the 1.0.0 delivery record and are carried forward with scope.

## Platform verification

| Scope | Verified | Pending |
| --- | --- | --- |
| Browser, clean HTTP checkout and downloaded ZIP | Parse/import, retrieval, practice answers/navigation, backup and restore, stored settings; full suite with speech mocks | Direct-file with ordinary browser policy; real provider and audible speech |
| Android, fresh build on Linux | SDK build, signing with disposable key and APK structure | Install/run this disposable build and production signed upgrade |
| Android 15 software emulator, release 1.0.0 | Published APK installation on A26-sized virtual display in prior delivery | Interactive launch, picker, TTS, speed, sequence, cancellation and audible pronunciation after WebView crashes |
| Android bridge simulation and ranking tests | Prior delivery reported the shared app's Android JS bridge simulation. Current clean checkout checked Android rank unit tests and shared Web Speech mocks. | Native TTS engine and actual audio |
| Physical Galaxy A26 | No physical-device results recorded | [Resume Android verification](troubleshooting.md#resume-android-verification) |

## Handoff self-check

The handbook author followed the README and handbook using a separate clean clone and the public artifacts. This is a self-check. No independent reviewer participated.

| Exercise | Outcome |
| --- | --- |
| H1. Explain purpose and editions | Passed. The entry section leads to an ordered pre-Anki sample session, the shared app and the two platform-specific services. |
| H2. Run browser and locate Android commands | Passed at documented scope. Browser loaded from Python HTTP and the extracted ZIP. Located and ran Android build and signature checks with a disposable key. Production signing and device smoke follow the documented prerequisites. |
| H3. Practice, import, save and restore | Passed in Chromium. The built-in 18-record sample imported. A three-record UTF-8 file was loaded via Add file and parsed. Checked an answer, navigated, marked completion, saved a JSON and restored it into the unpacked ZIP in a separate profile. Android picker acceptance remains blocked. |
| H4. Trace a pronunciation and predict a missing voice | Passed via code and tests. Start from the column control, follow the current review slice and `playSpeech` to the edition backend. If the preferred German voice is unavailable and the exact German local voice is available, select it. Without a compatible voice, send the locale without a named voice. Located the ranking unit test and missing-voice browser test. |
| H5. Find baseline, native results and resume steps | Passed. Located the tag and bytes, identified the source/release distinction, and followed the documented WebView, real-engine/listening and picker recovery paths. The public release notes omit the test details, so the handbook records the provenance and limits. |

During the self-check the handbook resolved local-origin ambiguity by providing one canonical loopback address and explaining why different hostnames and ports produce different libraries. A stale Voices anchor found by the path check was corrected and retested. The checklist records the managed-policy skip and device blockers without counting them as successful runtime checks.

## Publication

The public entry is the [root README](../README.md) and its **Bellasprak Documentation** link. The [handbook index](handbook.md) links to each section and the checklist. Verified on GitHub default branch `main` starting at handbook commit `e4978e0cf5cf0a818bd5b881e721350b2609181f`. The rendered README contained the handbook link, every documentation page opened, and 26 linked paths matched the branch contents. The delivery report records the final branch SHA after adding this verification entry.
