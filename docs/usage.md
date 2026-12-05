# User workflow and data

[Documentation home](handbook.md) · [Troubleshooting](troubleshooting.md)

The controls below are shared by the browser and APK. Browser downloads and file inputs use the browser. Android routes those actions through its system document picker and uses its active TTS engine. The [runtime verification record](verification.md#platform-verification) distinguishes source behavior from tested platform behavior.

## Sample session

Use a new browser profile or an unused local origin. In Source, the **Raw Anki data** field initially contains the built-in 18-record sample. **Parse data** imports it into the current library. **Retrieve data** loads the selected sample deck, then **Practice** opens its current group. Use a row eye to reveal references. Use **Next** or the range selector to reach another group when one exists. **Mark completed** is optional and records the selected deck's review date.

To try a file import, save the following UTF-8 text as `handbook-demo.txt`. Use **Source → Add file → Parse data**. Select **Handbook** in the deck tree and **Retrieve data** to include its child deck. Go to Practice, open Settings, set **Entries per practice group** to 2 and enable **Answers**. Close Settings, type `bird` in the first answer, and press Enter. The answer is checked and focus advances. Select **Next** to reach the third entry. The second source column defaults to German in a fresh library.

```text
#separator:pipe
#html:true
#notetype column:1
#deck column:2
Basic|Handbook::Animals|bird↑Vogel
Basic|Handbook::Animals|dog↑Hund
Basic|Handbook::Animals|cat↑Katze
```

Open **Settings → Back up library** and save the JSON. To verify a round trip safely, open a second fresh profile or a different test origin. Choose **Settings → Restore backup**, select the JSON, and check the sample and Animals decks, last ordered group, and settings. For an Android round trip, use only throwaway study data and complete the [device verification steps](troubleshooting.md#resume-android-verification).

## Source and decks

| Action | Result and persistence |
| --- | --- |
| Paste text or use **Add file**, then **Parse data** (Enter also works in the source input) | A file loads into the input before parsing. Successful parsing saves the records and selects the first incoming deck for retrieval. The text input itself is initialized with the sample on reload. Malformed rows can be skipped, so compare the toast counts with the export. The **Update saved decks?** dialog lets you cancel or replace only matching incoming deck paths after parsing. Other decks, field configuration and completion markers are retained. |
| Open the deck picker, expand branches, choose a deck or parent, then **Retrieve data** | The parent includes records whose paths begin with that path followed by `::`. Source shows read-only vocabulary in stored order. The status and counters show loaded records, decks and fields. **All decks / Completed decks** changes the displayed library tree. |
| Edit a Source header or choose its speech language | Per-deck metadata feeds Practice and pronunciation. New columns default to English, with German in the second column. Enable **Retain table headers** or **Retain column languages** independently to reuse the current names or languages from the right edge of each retrieved deck. Wider decks get generic headers and English for extra left columns under the corresponding retention option. The settings and current retained metadata are included in the backup. |
| **Delete selected deck** | Confirmation removes the selected path and its subtree, including matching deck settings and completion markers. Recovery uses a previous library backup. |

### Supported import text

The first two pipe-delimited values are note type and deck path. If the remainder contains `↑`, split fields on `↑` and keep pipes in the remainder as field text. Otherwise the remaining pipes delimit fields. Records use `↓` or newlines. Recognized metadata includes `#separator:pipe`, `#html:true/false`, `#notetype column:N` and `#deck column:N`. These headers are stripped and the first two column positions are fixed. `::` expresses a hierarchy. The file chooser expects `.txt` or `text/plain`. File normalization tolerates a leading BOM, CRLF, empty lines and header lines in the supported form. Missing note type defaults to Basic. Missing deck paths and rows with too few pipe parts are skipped. Short valid rows are padded to align columns. The parser has no general CSV quoting or delimiter escaping layer, Anki package reader, or media importer.

Fields may contain supported formatting tags. Rendering removes unsupported markup and permits only `lang` and `dir` on allowed elements. Audio and typed-answer matching use stripped text. Answer comparison normalizes Unicode, case, quotes and whitespace, keeping accents significant. See [parser and sanitization](../assets/js/content.js) and [file failure checks](troubleshooting.md#import-restore-and-storage).

## Practice

| Action | Result and persistence |
| --- | --- |
| Range dropdown, Previous and Next | Work through the selected deck in groups. The header bar represents group position and can move backward. The in-card indicator shows the current group. Empty and single-group rounds have no header-bar progress. The ordered checkpoint and active deck/view persist. |
| Settings → **Entries per practice group** | Enter a positive safe whole number and commit with Enter or by leaving the field. Default 5. Invalid inputs keep the previous value. Resizing anchors the previous group's first entry and recalculates saved checkpoints in other decks. |
| **Fields** dialog, checkboxes, Apply or close | Choose at least one included column. In a Practice header use the eye to show or hide the included column, and Play to read the current group including hidden references. Inclusion and visibility are saved per deck. |
| Row eye, **Reveal all / Hide all**, **Reset** | A row eye reveals or hides its own references. Revealing clears and disables that row's answer. Global controls apply to all included references and Reset clears answers and hides references. Row/global overrides and attempts are temporary. Use an individual Play button on a visible reference for one pronunciation. |
| Settings → **Enable Answers column** and **Check typed answers against** | Answers default off. Enable optional typing and choose any included field or a specific field for checking. Enter checks and moves to the next editable row. The Answer header eye collapses or expands inputs without clearing attempts. Enablement is global. Target field and collapse are saved per deck. |
| Settings → **Enable Repeat group**, then **Repeat group** | Clears current attempts and individual reveal overrides while preserving group position, order, fields, column visibility and global reveal. The setting persists and the action is temporary. |
| **Shuffle**, **Review loop**, **Focus mode** | Shuffle generates one complete round using every entry, including separate identical entries. **No loop** ends at the last group. **Loop** restarts the same sequence when Next is clicked. **Loop and shuffle** starts a shuffled round and creates another at the end when Next is clicked. Retrieve or reload returns to ordered practice and No loop. Focus mode hides the Practice heading and local-file reminder, preserves the live practice and audio, and persists. |
| **Mark completed / Reviewed today / Undo completion** | Writes, updates or removes the selected deck's review date. A parent's review marker does not mark children. Source shows completion labels and a Completed decks filter. |
| **Useful keys**, language, **Uppercase** | With editable Answers available, use the letter palette to insert at the last focused answer's cursor or replace its selection. Palette toggle and language persist. Uppercase selection is a UI control. For Japanese and Korean use the system input method. |
| Settings → **Enable keyboard shortcuts** | Enabled by default. Use B/N or braces for group navigation, Up/Down between editable answers, 1–9 for included columns, V for references, R for replay when the reference is visible, F for Fields, K for Useful Keys, P for Repeat and ? for Settings. Context and modifier guards preserve ordinary text editing, dialogs and IME. [Full shortcut reference](../README.md#keyboard-shortcuts) |

If Practice is empty, retrieve a deck in Source. When an expected field is absent, check **Fields** first, then the column and row eye states. If Answers are unavailable, check the global enablement, current Answer collapse and reference reveal before troubleshooting keyboard input.

## Appearance and Voices

In **Settings → Appearance**, select a palette by its swatch or keyboard. The ten palettes include Default and five gradients. **Display scale** applies immediately at 85%, 100%, 110%, or 125%. Theme and scale persist globally in the library and round-trip in backups. Use 100% and Default to return to the baseline. Practice tables can scroll horizontally on narrow screens. [Palette reference](../README.md#appearance)

In **Settings → Voices**, choose a preview locale, expand **Available voices · preferred first**, and click **Listen** or **Stop**. The preview locale starts at English (US) after a reload. **Playback speed** is global and saved. For practice, assign each Source column the intended language, then use its row or header speaker. The list is an automatic ranking, and the actual fallback may be a different voice. [Preferred Voices](voices.md) · [Diagnose silent or incorrect speech](troubleshooting.md#voices-and-playback)

## Library backup and restore

Settings closes with its close button, Escape or a backdrop click. Android Back closes an open app dialog before leaving the activity. **Back up library** exports UTF-8 version-1 JSON named `bellasprak-library-YYYY-MM-DD.json` using the UTC date. The browser triggers a download. Android prompts for a destination using the document picker. **Restore backup** reads JSON, checks compatibility, and asks before replacing a nonempty library. Cancel the confirmation to keep the current library. Export a backup first if you want to retain it.

The library stores records and order, per-deck field names/languages/inclusion/visibility, answer target and collapse, ordered checkpoints, review dates, global preferences and the last deck/view. Backups use version 1, with `records`, `deckSettings`, `completed`, `preferences` and `session`. Records need a nonempty deck and a nonempty array of string fields. The validator rebuilds record IDs and normalizes known settings. Older version-1 backups get defaults for missing preferences. Typed attempts, temporary shuffle order, loop choice, preview locale and voice inventory are absent from the backup. [Schema and defaults](../assets/js/library.js) · [Compatibility contracts](architecture.md#compatibility-contracts)

Browser storage depends on the origin and browser profile. Android stores at a private WebView origin inside the app. Use JSON to transfer between editions or from another origin/profile. If a storage warning appears, back up the live session before closing it. A success toast following an import or restore alone cannot establish durable storage when a storage warning is present. [Recovery steps](troubleshooting.md#import-restore-and-storage)
