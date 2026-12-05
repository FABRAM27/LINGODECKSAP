# Bellasprak

Bellasprak prepares vocabulary for Anki through small, predictable, ordered groups,
visual recognition, and pronunciation. Ordered practice remains the default;
optional shuffled review rounds add variety without changing stored vocabulary.
Anki remains responsible for long-term retention and spaced repetition.

**[Bellasprak Documentation](docs/handbook.md)** — user guide, architecture, Preferred Voices, build and release, and verification.

## Install on Android

[Download Bellasprak.apk](https://github.com/FABRAM27/LINGODECKSAP/raw/refs/tags/v1.0.0-android/distribution/Bellasprak.apk).
Open the downloaded file on your Galaxy A26 and allow installation from the app
that opened it if Android prompts. Bellasprak supports Android 8.0 and later.
Keep Android System WebView updated through Google Play.

Use **Settings → Appearance → Display scale** for 85%, 100%, 110%, or 125%.
**Settings → Voices** shows the available voices for the preview language and
the automatic choice. Android uses the device’s active text-to-speech engine.
Install language data in Android’s text-to-speech settings for offline playback.
When a preferred network voice fails, Bellasprak tries a local voice.

Decks are stored on each device or browser profile. To move a library between
editions, use **Settings → Back up library** and then **Restore backup** in the
other edition. Android opens the system file picker for imports, saving backups,
and restoring them.

## Open in a browser

[Download the browser edition](https://github.com/FABRAM27/LINGODECKSAP/raw/refs/tags/v1.0.0-android/distribution/Bellasprak-browser.zip)
and extract it, or download the repository.

Open `lingodeck.html` in a modern browser.
Keep the `assets/` folder beside that HTML file; it is no longer a single-file
application. The app needs no installation, build step, account, or backend.
Browser voices and online speech engines may need an internet connection.

For a consistent local web address, an optional development server is:

```sh
python -m http.server 8765
```

Then open `http://localhost:8765/lingodeck.html` in your browser. Keep using the
same address and browser profile to access the same saved library.

The app was previously called LingoDeck. Its launch filename (`lingodeck.html`)
and internal browser-storage ID are intentionally unchanged so existing links and
saved libraries keep working. Existing JSON backups remain compatible; new
downloads use the `bellasprak-library-…` name. `PROJECT_CONTEXT.md` retains the
original development conversations and historical product name.

## Repository structure

```text
lingodeck.html              Page markup; existing launch URL is preserved
assets/
  css/app.css              Styles, layout, responsive rules, base color tokens
  icons/favicon.svg        Existing application icon
  js/config.js             Languages, themes, Useful Keys, icons, sample vocabulary
  js/content.js            Native import parser, HTML safety, answer normalization
  js/library.js            Backup validation, IndexedDB, revisions, serialized saves
  js/android.js            Android bridge adapter, inactive in browsers
  js/speech.js             Voice selection, playback queue, cancellation, fallback
  js/app.js                Private UI state, rendering, events, practice, integration
android/                   APK wrapper, manifest, and build script
docs/
  architecture.md          Module boundaries and compatibility rules
  pwa-assessment.md        Optional free-hosted Windows PWA assessment (not implemented)
tests/
  modules.test.cjs          Fast parser, backup, voice-selection, and asset checks
  browser.test.cjs          Browser regressions, persistence, audio, and responsive UX
  helpers/static-server.cjs Real-file HTTP server used only by the tests
PROJECT_CONTEXT.md         Original development history, kept unchanged
package.json               Optional development/test commands; no runtime packages
```

The JavaScript files load in order using classic deferred scripts. This
keeps direct local opening possible without a module server, network-fetched
configuration, framework, or bundler. See [Architecture](docs/architecture.md)
before changing module boundaries or storage behavior.

## Import and practice

- Paste the existing native export or use **Add file**, then **Parse data**.
  The import format is unchanged: `|` separates metadata, `↑` separates fields,
  `↓` separates records, and `::` defines deck hierarchy. Multiline text-file
  exports are also supported.
- Imports add to the browser's library. Importing an existing deck asks before
  updating it; other decks and completion markers are retained.
- Choose a deck or parent deck and click **Retrieve data**. Record order is kept.
- Source's **Retain table headers** and **Retain column languages** are independent,
  opt-in options. When enabled, each reuses the current setup on every deck load,
  including decks with saved settings, aligned from the right. A wider deck gets
  extra columns on the left named **Field 1**, **Field 2**, and so on, with English
  for extra retained-language columns. A narrower deck keeps only the rightmost
  headers/languages. This changes metadata, not vocabulary fields or their order.
  Options and the current retained setup persist across visits and backups.
- Settings → **Entries per practice group** accepts a directly typed positive
  whole number. Press Enter or leave the field to apply. The default is **5**,
  including older saved libraries and backups without this preference. Empty,
  zero, negative, decimal, or unrepresentable values show inline feedback and do
  not replace the previous valid setting.
  The setting applies across decks, ranges, navigation, group progress, and column
  audio. A smaller final group shows only the remaining entries; a size larger
  than the deck shows all its entries. Changing size opens the new group containing
  the previous group's first entry without reordering vocabulary. Saved positions
  in other decks are recalculated too. The size is retained across visits and in
  library backups; overlapping rows keep their current temporary attempts and
  reveal state when regrouped.
- **Fields** selects the languages included in Practice. Each included column
  has an **eye / eye-off** button in its header, with a tooltip describing the
  action. These controls do not change field inclusion or erase typed answers.
  A column control clears temporary
  row/global reveal overrides so its visibility applies consistently to the group.
- Settings → **Enable Answers column** is off by default, including older libraries
  without this preference. Off removes the entire column, not just its contents.
  Enable it to restore optional typed practice and its existing show/hide button.
  Turning it off and back on preserves current attempts and the deck's collapse
  preference. Useful Keys remains unavailable while the Answers column is off.
- When enabled, the **Your answer** header has the same visibility control. Collapsing it only
  hides the input presentation; values, validation results, and field selection
  stay intact. The header remains available to expand it again. This preference
  is saved per deck and kept when changing groups or using Repeat group.
- Typing is optional. Enter checks a typed answer and advances to the next
  editable row. Settings can restrict checking to one included field; the default
  continues to accept any included field.
- Each item's icon-only **eye / eye-off** control is directly beside its number,
  with View/Hide tooltips and accessible labels. It reveals
  or hides only that row's reference content, using the same visibility state as
  before; revealing still clears/disables that row's answer. There is no separate
  Reference-controls column. Column visibility and **Reveal all** continue to
  provide broader overrides. **Reveal all**
  exposes all included references; **Hide all** hides them. **Reset** clears
  answers and hides references.
- Settings → **Enable Repeat group** adds a Repeat group button. It clears typed
  answers and individual row reveals while keeping the group, order, included
  fields, column visibility, and global reveal state. It is off by default and
  never changes languages or advances automatically.
- **Mark completed** records an intentional review date. Later, **Reviewed today**
  updates that date. Opening a deck does not change it. Completion stays until
  **Undo completion**, explicit deck deletion, or replacement from a backup.
  Marking a parent does not mark its children. Source's **Completed decks** filter
  and blue completion labels identify reviewed decks.

## Review rounds, looping, and Focus mode

- **Shuffle** creates one temporary, whole-deck permutation and opens its first
  group. Every selected entry appears exactly once in the list, including separate
  entries with identical text. Click it again whenever you want a fresh round.
  Source rows, imported records, hierarchy, identities, and field contents never
  move or change. Group size still controls only how many entries are displayed.
- **Review loop → No loop** is the default: Next stops at the final group, even
  after a manual shuffle. **Loop** keeps Next available there and restarts the
  same sequence when clicked. **Loop and shuffle** immediately starts a shuffled
  round, then creates another only when Next is clicked at its end. A green
  restart icon, tooltip, and accessible description identify that action.
  Nothing advances automatically or waits for typed answers or completion marks.
- Switching to No loop or Loop keeps the current order and position. Previous,
  ranges, group-size changes, and Repeat group never reshuffle. Resizing retains
  the group containing the previous group's first entry in the current sequence.
- Review order and loop choice are session-only. Peeking at Source does not reset
  them, but **Retrieve data** (or reload) returns to ordered practice and No loop.
  Shuffled positions do not overwrite the saved ordered checkpoint; backups
  contain original records, not a randomized deck. Review row numbers and ranges
  represent positions in the current round.
- The thin **header progress bar** shows navigation position: empty at the first
  group and full at the last, moving backward and resetting with each round.
  An empty or single-group deck stays at zero, with accessible text explaining
  that no deck is loaded or all entries are already displayed. This is not a
  mastery/completion indicator. The existing in-card group indicator is unchanged.
- **Focus mode**, off by default, hides the Practice heading block and the
  local-file reminder, collapsing their space. The toggle remains in the practice
  controls to exit. It does not re-render answers, reset the round, stop audio,
  invoke browser fullscreen, or alter Source. Actual storage errors stay visible.
  The layout preference is saved with the library and included in backups.

On/off controls use a consistent slider appearance while retaining their native
checkbox state, clickable labels, Tab/Space support, and Fields-selection behavior.
Dropdowns, action buttons, and eye/eye-off controls retain their existing roles.

## Audio and Useful Keys

The play icon in each language column's header reads that column's **current
practice group** from top to bottom, even when its text is hidden. Empty cells
are skipped. The control changes to Stop while playing and highlights the active
column; click again to stop. Starting another pronunciation or column cancels
the previous one. Group/deck navigation, leaving Practice, changing reference
visibility, and opening settings stop playback. Collapsing the Answer column
does not interrupt audio. A remote-voice failure retries locally and uses that
fallback for the rest of the current sequence.

One Settings panel controls universal playback speed and voice previews. The
existing locale matching, natural/enhanced voice ranking, and remote-to-local
retry behavior are preserved. Available voices are listed in automatic selection
order, preferred first. Actual availability and pronunciation depend on the
browser, operating system, installed voices, and connection; a natural voice
cannot be supplied when the browser does not expose one.

**Useful keys** is an optional letter palette. Choose a language and click an
extra letter to insert it at the last active answer's cursor or replace its
selection. Uppercase variants are available. Korean and Japanese are disabled;
use their system input methods. The panel never changes system keyboard settings.

## Appearance

Settings → **Appearance** preserves Default, Ocean, Forest, Lavender, and Warm
Neutral, and adds five gradient palettes:

- **Arctic Ice:** icy blue, soft cyan, and aqua.
- **Golden Sunset:** muted rose, peach, and pale gold.
- **Lavender Dream:** lavender, periwinkle, and powder blue.
- **Mint Serenity:** sage, mint, teal, and ivory.
- **Midnight Aurora:** dark navy, teal, and subdued violet, with matching dark
  surfaces and native form controls.

Swatches preview each palette, including gradients for the new options; a
checkmark identifies the active choice. Gradients enhance the page background;
content surfaces remain calm and readable.
Changes apply immediately throughout the app and are saved with your library.
Default preserves the original blue-and-midnight identity. Existing libraries
and older backups default to this palette and expanded answer inputs.

The palette group supports Tab, arrow keys, Home/End, and Enter/Space. Themes use
centralized semantic color tokens, visible focus indicators, and text/checkmark
feedback alongside color. Reduced-motion preferences disable decorative motion.

## Keyboard shortcuts

Shortcuts can be disabled in Settings. Group and action shortcuts operate outside
inputs, editable text, select controls, open dialogs, and the open deck menu.
They ignore composition, held-key repeats, Ctrl, Command, Alt, and AltGr. Normal
Space, arrow navigation, browser shortcuts, and native control activation remain
available.

| Key | Action in Practice |
| --- | --- |
| B / N | Previous / next group; `{` / `}` also work (actual typed characters) |
| ↑ / ↓ | Previous / next editable answer in this group; focus the first if none is active |
| 1–9 | Show/hide the corresponding included column |
| V | Reveal/hide all references |
| R | Replay the last pronunciation if its reference is still visible |
| F | Fields |
| K | Useful Keys |
| P | Repeat group, when enabled |
| ? | Settings and shortcut help; also works in Source |

Enter inside an answer field checks it. Browser modifiers and IME composition
are ignored there too. Group shortcuts and navigation buttons focus the first
visible, enabled answer input in the new group, ready for typing. If Answers is
disabled, collapsed, or has no editable input, navigation leaves focus alone.
Up/Down skip hidden, disabled, and read-only answers without wrapping or changing
groups. They only move focus, preserve typed text and results, and prevent page
scrolling when handled. Dropdowns, dialogs, other text fields, and unrelated
controls retain their normal arrow behavior; Shift+arrow retains text selection.
Square brackets no longer navigate groups.

## Saved data and backups

IndexedDB stores decks, hierarchy, per-deck field settings and visibility, the
last deck/group/view, appearance and playback preferences, and completion dates.
Typed attempts are temporary; this is not a score history or a scheduling system.

Use Settings → **Back up library** to download a JSON backup. **Restore backup**
validates that file and asks before replacing a nonempty library. **Delete selected
deck** asks before deleting that deck and its subdecks.

Browser data does not live beside the HTML. Copying the repository does not copy
your library. Direct `file:` storage behavior varies by browser and file location;
clearing browser data or changing profiles/addresses can remove access to saved
decks. Keep JSON backups for portability.

Storage failures show a persistent notice rather than claiming changes were
saved. If two tabs edit the library, a stale tab stops saving instead of silently
overwriting the newer library. Reload or export that tab's work before continuing.

## Build the APK

Install JDK 17 or newer, `zip`, Android SDK Platform 35, and Build Tools 35.0.0.
Set `ANDROID_HOME`, `BELLASPRAK_KEYSTORE`, `BELLASPRAK_KEY_ALIAS`, and
`BELLASPRAK_STORE_PASSWORD`, then run `android/build.sh`. The signed APK is
written to `android/build/Bellasprak.apk`. Reuse the signing key and increase
`versionCode` in the manifest when publishing an update.

## Development checks

The application has no runtime dependencies. Development tests use Node.js 20+
and the existing Playwright browser-test dependency, now pinned in
`package-lock.json`. To set up a development checkout (not required to use the app):

```sh
npm ci
npx playwright install chromium
npm test
```

`npm run test:unit` runs checks that need no browser. `npm run test:browser` runs
the interactive regression suite. With Node.js and Playwright already available,
you can also run the tests directly:

```sh
node --test --test-concurrency=1 tests/modules.test.cjs tests/browser.test.cjs
```

Set `CHROMIUM_PATH` if Chromium is neither installed at `/usr/bin/chromium` nor
available through Playwright's bundled-browser location. Speech tests use mock
voice inventories and simulated engine failures; listening checks should also be
performed in the browser and device used for studying.
The direct-file test reports a skip when a managed browser policy blocks `file:`
navigation; that restriction does not count as a successful direct-file check.

## Optional browser installation on Windows

PWA installation has **not** been implemented or deployed. The recommendation is
an optional, free GitHub Pages version of this same app, with a web manifest and
a small offline cache worker added only after approval. No paid hosting,
subscriptions, accounts, paid speech APIs, or personal-data backend are proposed.

Imported decks, preferences, and completion data would stay in the installing
browser profile's IndexedDB. Installing would not copy them to GitHub or sync
between Edge and Chrome. Existing online voices may still send spoken text to
their speech provider and require connectivity. The downloadable folder would
remain available alongside the optional hosted version.

See the [Windows PWA feasibility assessment](docs/pwa-assessment.md) for
installation, free hosting, offline speech limits, data migration, update safety,
and the required Edge/Chrome-on-Windows validation before release.
