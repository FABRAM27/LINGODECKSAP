# Bellasprak architecture

## Goals and deliberate constraints

Bellasprak remains a static HTML/CSS/JavaScript application. It familiarizes
learners with ordered groups of vocabulary before Anki; it is not a scheduler,
randomized test system, cloud library, or paid service. This reorganization changes
code ownership and loading, not the visual design or learning workflow.

The browser edition runs directly from the source files. Open `lingodeck.html` with `assets/`
beside it, or serve the repository with `python -m http.server 8765` and visit
`http://localhost:8765/lingodeck.html`. File-based storage depends on the browser;
a stable HTTP origin is more predictable. Copy the whole folder, not just HTML.

## Module boundaries

| File | Responsibility | Dependencies |
| --- | --- | --- |
| `lingodeck.html` | Static, accessible page and dialog markup | Relative stylesheet, icon, ordered scripts |
| `assets/css/app.css` | Existing layout, semantic tokens, component states, responsive and reduced-motion rules | No external styles or fonts |
| `assets/js/config.js` | Languages, ten theme definitions, Useful Keys, SVG controls, built-in sample | None |
| `assets/js/content.js` | Native import parsing, text normalization, safe HTML rendering, answer matching normalization | DOM only for HTML utilities |
| `assets/js/library.js` | Default library, version-1 validation, IndexedDB connection, save queue, revision/conflict protection | Configuration, browser IndexedDB; warning callback |
| `assets/js/android.js` | Native Android voice and backup adapter | Android WebView bridge, when present |
| `assets/js/speech.js` | Voice inventory and ranking, previews, ordered playback, stop/cancel, remote-to-local retry | Configuration, content utilities; injected UI/state and preference getter |
| `assets/js/app.js` | Composition, private application/library state, deck/practice rendering, events, settings, keyboard shortcuts, optional browser-agent callbacks | All preceding modules |

Scripts are classic `defer` scripts in the order shown above. They share one
`window.Bellasprak` namespace containing configuration and module APIs, not a
global copy of personal library data. Module internals use closures. Native ES
modules and `fetch()`-loaded local configuration are deliberately avoided because
they would impose additional restrictions on direct `file:` use.

The UI controller creates one library store and one speech controller. It supplies
the speech controller with the current group and a **live preference getter**:
restoring a backup replaces the library object, so retaining the old preference
object would play at the wrong speed. Shared practice/audio state remains private
to these controllers. There is one playback owner/token, not separate competing
row/column audio engines.

## Android

The APK packages the browser files and serves them offline from a fixed,
app-private WebView origin. IndexedDB uses that origin across launches and
upgrades. The Android document picker supplies import and restore files and
writes backup JSON. The shared speech controller uses Android’s active TTS
engine through the native adapter, with the same queue and cancellation used
by browser speech. Android reports each voice’s locale, quality, installation
status, and network requirement.

## Compatibility contracts

- Keep `lingodeck.html` as the launch filename. The public product name is
  Bellasprak; changing the entry URL or moving a local file can change access to
  browser-managed data.
- Keep database **`lingodeck-library`**, version **1**, object store **`library`**,
  key **`current`**. Existing data and JSON backups do not require reimport or a
  schema migration on the same origin/profile.
- Preserve the library's `version`, `records`, `deckSettings`, `completed`,
  `preferences`, `session`, and stored `revision` behavior. Validation restores
  supported defaults for older preferences; do not discard user content.
- Saves are serialized and check the existing revision inside a read/write
  transaction. A stale tab must not overwrite another tab's newer library.
  Storage failures must remain visible, with backup available.
- Preserve the native `|` metadata, `↑` field, `↓` record, and `::` hierarchy
  delimiters, metadata headers, multiline-file normalization, field padding,
  record order, and HTML sanitization. Do not replace this with an incompatible
  Anki/export format during cleanup.
- **Fields** inclusion and column visibility are separate. Row and global reveal
  overrides keep their current behavior. Answer-column collapse is visual only;
  revealing a row retains the existing answer-clearing/disabling behavior.
- `preferences.answersEnabled` defaults to false. Off omits answer header/cells
  from the DOM; it does not erase per-deck `answerCollapsed`, validation settings,
  or record-keyed attempts. Enabling restores the existing collapse control.
  Useful Keys and answer-field focus are gated by both enablement and visibility.
- Source's independent `retainHeaders` and `retainLanguages` preferences default
  off. With retention enabled, `retainedHeaders`/`retainedLanguages` store exactly
  the current column list, not older discarded columns. On every deck retrieval,
  align metadata with `sourceIndex = targetIndex + sourceWidth - targetWidth`,
  overriding the selected metadata even for configured decks. Extra left columns
  use sequential generic headers and English. Fields inclusion/visibility and
  record contents/order stay unchanged. Without retention, normal per-deck
  settings and defaults continue to apply. These are version-1 backup additions,
  not a database migration.
- Keep exact-locale/family matching, natural/enhanced voice ranking, asynchronous
  voice discovery, current speed, and local retry. Available voices depend on
  the speech engine, installed language data, and network access.
- Groups remain user-controlled and ordered by default. Typed attempts are temporary;
  completion dates, last deck/group/view, settings, and imported content persist.
- `preferences.practiceGroupSize` is a global positive safe integer, defaulting to
  5 when missing or invalid. Settings accepts directly typed digits, committing
  on Enter or change/blur; invalid drafts never update the preference. All ranges,
  row slices, navigation, progress, and speech sequences use `state.chunkSize`.
  Restore it from the validated preference before restoring deck/session chunks.
  When resizing, convert each saved chunk with `floor(oldChunk * oldSize / newSize)`
  and open the corresponding group for the current deck. Keep field inclusion,
  visibility, completion, and record-keyed temporary attempts intact. This adds a
  backwards-compatible preference, not a database-version migration.
- `state.activeRows` always retains the selected deck's original record order for
  Source. Practice slices a separate `state.reviewRows` array. Fisher–Yates swaps
  references in a copy of the complete `activeRows` list; it never edits records,
  samples, deduplicates, shuffles groups, or draws the next entry independently.
  `getCurrentChunk()` is the existing speech controller's unchanged data input.
- Review order, shuffled status, and `reviewLoop` are temporary controller state.
  Ordinary navigation, settings, focus, and size changes cannot call the shuffle
  operation. Only Shuffle, selecting Loop and shuffle, and Next at the end of
  that mode start shuffled rounds. No loop and Loop changes preserve state.
  Retrieving/reloading initializes an ordered list and No loop. While shuffled,
  persistence uses `orderedChunkIndex` rather than a shuffled group ordinal;
  resizing recalculates both checkpoints independently. No shuffled list enters
  IndexedDB or a JSON backup.
- Header progress is `groupIndex / (groupCount - 1)` for multi-group rounds, and
  zero for empty/single-group cases, with descriptive accessible text. The old
  in-card indicator keeps its existing convention. Restart cues have an icon,
  label, and description in addition to theme-aware success colors.
- `preferences.focusMode` defaults false and only applies a Practice-scoped body
  class, preserving live nodes and audio. Local-file reminders are tagged
  `data-kind="local-file"`; critical warnings are not hidden. Source removes the
  active focus class. CSS slider styling leaves native checkbox semantics and
  handlers intact, including Fields, and falls back to native high-contrast UI.
- `assets/js/speech.js` is deliberately unchanged by review controls. Its baseline
  SHA-256 is guarded in the unit suite; browser tests verify shuffled displayed
  order flows through the existing playback, settings, and cancellation path.

Browser storage is origin/profile scoped, not stored in `assets/` or beside HTML.
Changing protocol, hostname, port, browser, profile, or computer does not migrate
data. Use Settings backups before moving between the downloaded and hosted app.

## Testing and maintenance

`package.json` and its lockfile describe **development-only** testing. Playwright
was already the browser suite's dependency; it is not shipped into the app.
`npm ci`, `npx playwright install chromium`, and `npm test` reproduce the suite.
The unit suite also runs directly with `node --test tests/modules.test.cjs`.

The browser server serves the actual source files with their proper MIME types.
Tests cover the normal entry and a nested hosting prefix, a seeded legacy
IndexedDB library/revision, old/new backups, imports, fields, ordered practice,
themes, keyboard safety, touch targets, storage failure, stale tabs, and speech
engine mocks. The direct-file test is explicitly skipped if a managed Chromium
policy forbids that navigation; it is not reported as a pass.

Headless speech tests establish selection, sequence, cancellation, and fallback
logic, not naturalness of audible pronunciation. Listen in the real studying
browser/device after any future speech change. There is no assertion here that
Windows Edge/Chrome installation has been tested on this Linux execution host.

For future changes, edit the owning module, preserve the contracts above, run the
full suite, and inspect the affected UI on a narrow and a desktop viewport.
Do not add a framework, bundler, runtime dependency, storage migration, or
service worker merely to organize files. Historical `PROJECT_CONTEXT.md` remains
unchanged; current decisions belong in maintained documentation.
