# Bellasprak Documentation

## Start here

Bellasprak helps multilingual vocabulary learners get familiar with an Anki study set. Import a text export, retrieve a deck, then work through small ordered groups. Reveal references, listen to a column or word, and optionally type an answer. Mark an intentional review and use Anki for long-term retention and spaced repetition. The browser edition runs from static files. The Android edition packages those same files and uses Android for speech and document selection.

This handbook inspects source commit `fb394e2fcc94327609124a6840d3c01e2b86659c` on `main` and release `v1.0.0-android` at `8f7f089f915955e70ccb0c8928828611b45c569d`. The release contains the same application and build files at this baseline. The source commit additionally updates test synchronization. The signed APK installed on an Android 15 emulator sized for the Galaxy A26. WebView renderer crashes prevented end-to-end Android runtime verification. See the [release artifacts](../README.md#install-on-android), [Voices verification](voices.md#verification), and [verification checklist](verification.md).

1. Clone the repository and run `python -m http.server 8765 --bind 127.0.0.1` from its root. Open `http://127.0.0.1:8765/lingodeck.html`. Use a fresh browser profile for the [sample exercise](usage.md#sample-session).
2. Start with [the code map and flow traces](architecture.md#flow-traces-and-first-tests) when debugging. `lingodeck.html` loads the shared JavaScript. `app.js` owns interaction, `library.js` owns persistence, and `speech.js` owns voice selection and playback. `MainActivity.java` hosts the Android WebView and connects it to platform services.
3. Follow [build, test, and release](build-release.md) for exact setup, signing, and installation commands. Read [Preferred Voices](voices.md) before changing ranking or playback and [troubleshooting](troubleshooting.md) for open verification work.

## Purpose and decisions

| Decision | Evidence and rationale |
| --- | --- |
| Source prepares the study set, Practice familiarizes the learner, and Anki handles long-term review | The original brief separates data preparation from chunked practice, references, TTS, and optional answer mechanics. Current product guidance explicitly assigns long-term retention to Anki. Small groups and ordered defaults let learners revisit a known slice and keep deck structure intact. [Original brief](../PROJECT_CONTEXT.md#build-anki-parser-and-study-spa) · [Product summary](../README.md#bellasprak) |
| Review variety is optional and temporary | Shuffle creates a complete review round. The ordered checkpoint and source records are kept so a temporary study choice does not reorder an imported deck or change where a learner resumes. Looping requires a Next action, so the learner controls pace. [Review decisions](../README.md#review-rounds-looping-and-focus-mode) · [Compatibility contracts](architecture.md#compatibility-contracts) |
| Keep visual and listening practice available without typing | Answers default off. Fields, reveal actions, and audio let the learner review by recognition or listening. Progress measures navigation through the current round. Completion is an explicit review date. [Practice guide](usage.md#practice) · [Product behavior](../README.md#import-and-practice) |
| Prioritize locale and higher-quality speech | The historical user explicitly asked to preserve natural voices. For a learner using a column to model unfamiliar words, region-sensitive pronunciation and predictable selection make repeated listening easier to compare. Engines differ, so the app exposes its automatic choice and retries a failed selected network voice locally. The learning benefit is a product rationale, with no measured outcome in this repository. [Historical voice discussion](../PROJECT_CONTEXT.md) (search for “using the natural voices”) · [Selection rules](voices.md#discovery-and-selection) |
| Keep the browser runnable as a downloadable folder | The original app was a single local HTML file. The split into classic deferred modules keeps the entry URL and storage identifier and avoids a bundler or module-server requirement. The proposed Windows PWA is an assessment. [Browser compatibility](architecture.md#compatibility-contracts) · [Windows PWA assessment](pwa-assessment.md) |
| Share the study workflow with the Galaxy A26 Android edition | Release 1.0.0 packages the same browser assets. Android supplies native TTS, a document picker, and an app-local origin for IndexedDB. The browser edition keeps its launch path and download. Display scale is saved in the shared library format. The checked-in implementation establishes these behaviors. Detailed trade-off notes for alternative native architectures and the chosen minimum SDK are absent. [Android boundary](architecture.md#android) · [Build and release](build-release.md) |
| Keep libraries local and portable through JSON | A fixed storage identifier preserves existing browser libraries. The origin/profile separates copies, so export and restore provide a deliberate transfer path. [Saved data](usage.md#library-backup-and-restore) · [Store implementation](../assets/js/library.js) |

The repository history starts with LingoDeck and the original Anki parser brief. The Bellasprak rename retained `lingodeck.html` and the IndexedDB name. Module extraction followed, then configurable groups, optional Answers and Source retention, review rounds and Focus mode, keyboard navigation refinements, and Android packaging. Treat the current source and tests as the behavior baseline when historical proposals in the transcript differ. See [architecture](architecture.md) and [open questions](troubleshooting.md#known-gaps-and-next-checks).

## Handbook map

| Need | Reference |
| --- | --- |
| Use every screen, session action, and file format | [User workflow and data](usage.md) |
| Find the owning module, state and first regression test | [Architecture and code map](architecture.md) |
| Predict voice selection and trace a pronunciation | [Preferred Voices](voices.md) |
| Run, build, sign, test, or publish | [Build, test, and release](build-release.md) |
| Diagnose failures and resume pending work | [Troubleshooting and known gaps](troubleshooting.md) |
| Review evidence, coverage, and the fresh-chat exercise | [Verification checklist](verification.md) |
