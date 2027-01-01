# 白い熊 読書 — changelog

Releases of [白い熊 読書](https://github.com/ShiroiKuma0/shiroikuma-doksho), newest on top, each built on a
Librera Reader release. Librera Reader's own changelog is upstream's `CHANGELOG.md`, untouched.

## 10.3.10+007 — 2027-01-01

Built on **Librera Reader 10.3.10** (upstream tag `10.3.10`), as 10.3.10+006.

### 白い熊 読書
- **“Directory” in place of “folder” in the synchronisation texts too**: “Cloud sync directory”, “Synced directory”, the note on where the settings and the reading progress are kept, and the explanation of the synchronisation. With this no English or Japanese text of the app says “folder” any more.

### Upstream Librera Reader 10.3.10
- No new upstream changes: the same base as 10.3.10+000.

## 10.3.10+006 — 2027-01-01

Built on **Librera Reader 10.3.10** (upstream tag `10.3.10`), as 10.3.10+000. Holds everything since that release (+001 to +006).

### 白い熊 読書
- **One file dialog** for saving a file, opening one and choosing a directory, in the form of 白い熊 書類管理: path line with the storages, favourites and directories used last, free space, four orders, five looks (columns, single, compact, tiles, large tiles), hidden files behind an eye, a new directory, a question before a file is replaced. Save as of a PDF, Export / Import, fonts, the diagnostics and the tag list use it.
- **Search in the dialog**, in the open directory and everything below it: by name, by tags (`title -- [code] (year) tag`, with both, either or without) or by regular expression, with filters by kind, code, year and tag counted from what was found. A tag list (an Org file, UI page) lets one word find the other.
- **The Directories tab has the same form**: list, path, search, orders and looks, hearts on the rows, covers of books in the tiles; a long press on a directory offers favourite, paste and delete; “⋮” holds favourite, paste, new text file, pictures as one book and hide read books; the eye switches between what the app can open and all files. The tab’s orders are now name, newest, largest and kind, in place of Librera’s nine.
- **Librera’s own chooser window is replaced by our dialog** wherever it was used: library, settings, fonts, downloads, synchronised books, recordings, backups, bookmarks, replacement rules, dictionaries, paper picture, music; each time it says what the file or directory is for.
- **Library directories and storages chosen in the dialog are real paths.** Those handed over through Android’s picker stay as they are; the same directory is recognised in both forms and scanned once.
- **One share dialog** in place of the system’s sheet: every target an outlined pill, moved by dragging, hidden or renamed, with a shape, glyph, app icon, picture or colour of its own, and a live preview while it is edited. **Direct targets** of the sister apps (a person, a place) stand among them. A mail with a fixed receiver shows them too when it carries a file or a text; the target never gets the address, and a file goes with its own type.
- **Access to all files is requested at the start** in a dialog of ours, once per start, instead of Android’s page at every opening. After “Not now” Android’s picker answers. A book sent by another app still opens Android’s page at once. The UI page shows the present state.
- **Folding or unfolding in Scroll mode no longer closes the reader**: a PDF and an open Save as stay; a text book is laid out anew.
- **Colour picker**: what is coloured is always in sight, with the colours chosen before, red, green, blue and opacity sliders and a code field that follow each other.
- Lines that scroll sideways are cut off at their own edge.
- UI page → Dialogs: the colours of the file dialog and of the share dialog.
- “Directory” in place of “folder” in the texts of the tab, the library and the choosers. English and Japanese.

### Upstream Librera Reader 10.3.10
- No new upstream changes: the same base as 10.3.10+000.

## 10.3.10+000 — 2026-12-30

Built on **Librera Reader 10.3.10** (upstream tag `10.3.10`), as the first build on that base.

### 白い熊 読書
- Upstream’s new Google search block in the reader’s dialogs compiles with our black-yellow menu again (the helper takes the menu class the file imports).
- Book from another app: upstream’s Save writes into the app’s own download directory, never `Download/Librera` (unchanged from 10.3.1).

### Upstream Librera Reader 10.3.10
- Sync tab: your synced books, sync status and a Sync button; synced books sorted by the latest read on any device; switch profile from the tab.
- Book opened from another app is read from a temporary copy, deleted on close; Save keeps it with the reading position.
- The Network tab is now OPDS, with a list of free catalogues; add a catalogue by its address or login page; search in OpenSearch catalogues.
- The Library shows books while it is scanning; unreadable books are hidden before storage access is allowed.
- Hyphenation uses the 2026 TeX patterns; Indic scripts and Russian «не» are hyphenated correctly.
- Drawing: widths 1, 2 and 3, solid or dotted; a tap with the free pen draws a dot.
- Two-finger zoom and vertical scrolling follow the fingers frame by frame; DjVu pages no longer freeze while rendering; smaller tiles at high zoom.
- Radio: the playing station stays above the list; music and radio remembered per book.
- Preferences: the Changelog link opens the changelog page; new option to open books on page 1; “Pause on incoming calls” removed.
- WebDAV sync rewritten.
- MuPDF 1.28.6 patches (CSS and HTML layout) and the DjVu bridge updated.

## 10.3.1+003 — 2026-12-23

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`), as 10.3.1+002.

### 白い熊 読書
- **Librera’s paper picture is gone by day too** (白い熊, 2026-12-23): the pages of Book mode have their own colours in every mode. UI page → Reading → Page: the switch **Book mode: Librera’s paper picture** (off by default) brings it back — except in our night modes, where the night paper stays its colour.
- **Librera’s sun / moon button is out of the reader’s toolbar** (白い熊, 2026-12-23), in Scroll and in Book mode. The black-yellow night mode icon stands alone there and now switches between **day and the black-yellow night mode**. UI page → Reading → Night mode: the switch **Librera’s sun / moon button in the toolbar** (off by default) puts it back; it then switches day and night, and the icon switches between the plain and the black-yellow night mode, as in 10.3.1+001.
- English and Japanese.

## 10.3.1+002 — 2026-12-23

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`), as 10.3.1+001.

### 白い熊 読書
- **Night paper is fully its colour in Book mode** (白い熊, 2026-12-23). Librera lays a paper picture — a mottled, stained sheet, on by default — over every page of Book mode at about a third of its strength; at night it turned the black ground of the page into a grey-brown one, in the black-yellow night mode as in the night duotone. While either of our night modes is on, that picture is left out: the page’s ground is the night paper colour alone (default `#000000`), for PDF, DjVu and the text formats. Day mode and Librera’s own night mode (duotone strength 0) keep it.

## 10.3.1+001 — 2026-12-23

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`), as 10.3.1+000.

### 白い熊 読書
- **Black-yellow night mode** (白い熊, 2026-12-23) — a second night mode beside the night duotone, for books whose pages are not black on white. Before a page is recoloured, its own paper and print are measured on a small render of the whole page: the grey of the paper becomes the white point, the darkest print the black point. A scan on grey paper with grey print — which the plain duotone showed as dim yellow print on an olive ground — becomes full night ink on pure night paper. Every tile of a page uses the same levels; a page without paper to measure (a full-page picture) takes those of the last page that had some. PDF (and what else MuPDF draws as pages) and DjVu.
- **Its icon in the reader’s toolbar**, a page with a moon, right after the sun / moon button, in Scroll and in Book mode; underlined while the mode is on. A tap enters the mode from day or from the plain night mode; a second tap goes back to the plain night mode; the sun / moon button keeps switching between day and night.
- UI page → Reading → Night mode: the switch **Black-yellow night mode**. The colours are the night ink and night paper of that section. English and Japanese.

## 10.3.1+000 — 2026-12-20

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`), as 10.3.0+001 — now also named after it.

### 白い熊 読書
- **The version is named after the upstream release tag the build is based on** (白い熊, 2026-12-20): `10.3.1+000` instead of `10.3.0+NNN`. The name came from upstream’s `FDroidVersionNumber`, which at tag `10.3.1` still said `10.3.0`, so 白い熊 確得 reported 10.3.1 as an update the fork already had. `shiroikuma/fork.gradle` now takes the bare release tag the `master` branch sits on, and the build counter starts again at `+000` by itself whenever that tag changes (`BUILD_BASE` in `shiroikuma/fork.properties`). The code is that of 10.3.0+001; the version code keeps rising, so it installs over it.

### Upstream Librera Reader 10.3.1
- No new upstream changes: the same base as 10.3.0+000 and 10.3.0+001.

## 10.3.0+001 — 2026-12-20

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`), as 10.3.0+000.

### 白い熊 読書
- **Library: the filter look** of the black-yellow skill (the comparison picture of 2026-12-20, 1.2 and 1.3). The search field shows the count “**found** / total” inside it, a ✕ beside the count that clears every filter, and a ⋮ that now holds the view modes (list, compact, grid, cover, by author, genre, series, keywords, language, tags, publisher, year) and “Update library” — the sync and list/grid buttons beside the field are gone. The field’s own ✕ empties the words and keeps what the search looks in.
- Under the field, a **share bar** of the library by format (EPUB green, PDF heavy blue, DjVu orange, FB2 light blue, MOBI / AZW rose, CBZ / CBR violet, the rest yellow): a tap on a segment shows only that format, a tap on the chosen one shows them all again; held, a segment says its format and how many books it has.
- The **filter row**: what is on as tokens with a ✕ (the chosen format, what the search looks in, a sort order other than newest first); while nothing is on, the pinned filters as thin chips. At the right, the fold button with the number of things that are on.
- The **fold-under** opens in place under the row: Format (with counts), Search in (title and path, author, series, genre, tags, keywords, language, year, publisher — Librera’s `@author …` prefixes as chips) and Sort by (tap the chosen order again to turn it round). One line per group or every chip in view (“All” / “Less”), “Clear”, a line of help. It stays open until folded, also after the app is closed, and scrolls away with the list. Chips are held and carried to reorder them in their line, up into the row to pin them, back down to unpin them; the drag starts with a short vibration. Held and let go, a chip says what it does.
- UI page: a new section **Filters** (green) — 20 colour roles and 16 measures of the look, with a live preview; **Reset filter order** in Maintenance. The chosen format, the order and the pins travel in the export’s “ui” category. Every new string in English and Japanese.

### Upstream Librera Reader 10.3.1
- No new upstream changes: the same base as 10.3.0+000.

## 10.3.0+000 — 2026-12-20

Built on **Librera Reader 10.3.1** (upstream tag `10.3.1`; upstream's version literal in the tree is
still `10.3.0`, so the build is named `10.3.0+NNN`) — every customization of 10.2.36 carried over.

### 白い熊 読書
- Rebased onto Librera Reader 10.3.1; upstream's new test-device list and our `doksho` flags (`IS_FDROID`, `IS_DOKSHO`, `IS_RAR`) now stand side by side in `AppsConfig`.

### Upstream Librera Reader 10.3.1
- Annotations can be edited and shared from the bookmarks and annotations list.
- Reading aloud: a new voice picker chooses the speech engine, the language and the voice inside the app; the old links to engines in the Play Store are gone.
- ODT files open again, through a new converter to EPUB that replaces the old OpenDocument library.
- Book mode: rotated, half and cropped pages are drawn sharper.
- Book mode: "Ignore touching annotations" is honoured, as in Scroll mode — taps go through drawings and notes, links still work.
- Draggable dialogs stay clear of the status bar, the navigation bar and a cutout, so their title and close button can always be tapped.
- The app starts faster on a big library: missing books are found one directory at a time, several at once.
- A book opened from a storage provider is copied off the main thread to a copy that keeps its path, so the app no longer hangs and progress is kept; a directory handed over by the system picker keeps whatever access it was granted; deleting a directory of books no longer freezes the app.
- A damaged settings, progress or bookmarks file is copied aside and read as far as it is whole, instead of being treated as empty and overwritten.
- Removing bookmarks works reliably again.
- Musician mode is no longer offered in the reading-mode menu.
- Fixes to EPUB formatting (foliate-js engine), FB2 notes, and footnotes in DOCX and RTF files.
- The fast-scroll bar of the lists keeps clear of the bars.
- Fireside Folio added to the built-in OPDS catalogues.
- The Android TV launcher entry is removed.
- Every release build runs Android's fatal lint checks; Gradle 9.9.4 and updated libraries.

## 10.2.36+000 — 2026-12-11

Built on **Librera Reader 10.2.36** (upstream tag `10.2.36`) — every customization of 10.2.31 carried
over onto the new upstream line.

### 白い熊 読書
- Rebased onto Librera Reader 10.2.36; upstream's remote-control focus and our Save as pill both run when a book finishes loading, and a pinch in Book mode keeps both upstream's multi-touch guard and our edge pull.
- Upstream's new WebDAV sync syncs our own data directory; on the server it still uses a directory named `Librera`, the same one a Librera install would use.

### Upstream Librera Reader 10.2.36
- Search in EPUB books with the HTML+JS engine finds a word that is partly in italics or bold, such as "cata*logue*".
- Recording the book read aloud can save WAV files again: choose MP3 or WAV in the recording window; MP3 stays the default. A recording can also go into one single file for the whole book.
- Drawing: widths 1, 2 and 3, each solid or dotted (5 and 8 are gone); dotted rectangles, stars, lines and arrows have solid corners; the line is as thick while you draw it as once it is on the page.
- With the free pen a tap draws a dot, saved in the PDF like any line; a tap with the other drawing tools no longer shows or hides the panels.
- Zooming with two fingers in page-by-page mode no longer shows the top and bottom panels when the fingers are lifted.
- Two-page mode draws both pages correctly again; new two-page icons.
- Sync with Nextcloud or any WebDAV server, beside Google Drive: books, reading progress, bookmarks, tags and settings; coming back to an open book syncs and turns to the newer position. Google-free builds get the Sync tab with WebDAV only.
- Android TV: the app can be driven with a remote — focus rings, dialogs that take the focus, a TV launcher entry.
- A star or tag set while the Library is scanning or refreshing is no longer undone.
- Library tabs no longer lose a refresh asked for while a list is being read.
- Importing a legacy JSON backup keeps the book tags, and a part missing from the backup no longer stops the whole import.
- Book lists and the preferences drawer are left out of Android's content capture: the drawer opens about a second faster.
- Covers no longer come out blank when an opaque bitmap is reused.

## 10.2.31+002 — 2026-12-08

Built on **Librera Reader 10.2.31** (upstream tag `10.2.31`), as 10.2.31+001 — no new upstream changes.
The app itself is unchanged; this release changes how the fork is numbered and kept.

### 白い熊 読書
- **Version code of its own.** The version code is now a plain number (`FORK_VERSION_CODE` in `shiroikuma/fork.properties`), one higher with every build and never reset — no longer Librera's code × 10000 + the build counter. This build is `78270002`, so it installs over 10.2.31+001.
- **Build counter restarts at `+000`** on every new upstream release (was `+001`).
- **Our changelog has a file of its own**, `CHANGELOG-shiroikuma.md`, one section per release with our changes and upstream's; upstream's `CHANGELOG.md` is back to upstream's text.
- Sync, commit and release follow the shared rules of all 白い熊 forks; the repository's own build and sync skills are retired.

## 10.2.31+001 — 2026-12-08

Built on **Librera Reader 10.2.31** (upstream tag `10.2.31`) — every customization of 10.2.22 carried
over onto the new upstream line.

### 白い熊 読書
- **A book sent by another app is still opened as the real file** wherever its path can be found; only a true copy is read from upstream's new temporary directory, and its edits are still saved back into the original it came from. Upstream's “Add this book to Library?” panel is not shown.
- Native libraries rebuilt with upstream's patches to MuPDF 1.28.6.

### Upstream Librera Reader 10.2.31
- Books open faster: EPUB and FB2 conversion reworked, hyphenation on several threads.
- The Library shows books while it is being built: found books appear within a second and fill in with titles and covers as they are read.
- Before storage access is allowed, the Library no longer lists books it cannot open.
- A book another app hands over as content is read from a temporary copy that is deleted on close.
- Hyphenation uses the 2026 TeX patterns for every language; Russian breaks off a leading or trailing «не»; Hindi, Bengali, Gujarati, Kannada, Malayalam, Tamil and Telugu are hyphenated.
- Page rotation is set in the reader's settings dialog, in Scroll mode too, from a list with a turned page on every row.
- The reading position is never saved beside another page's percentage, and coming back to an open book finds a position changed on another device.
- A book whose page-count cache cannot be written still opens.
- TTS recorder: a failed part no longer replaces a page's earlier recording.
- The Word replacement button is announced by its own name.

## 10.2.22+002 — 2026-11-29

Built on **Librera Reader 10.2.22** (upstream tag `10.2.22`).

### 白い熊 読書

- **App language** is the first section of 白い熊 読書 UI and the first chip of its index. Its one row opens the language picker: 日本語 and English as two pills on top that never scroll, under them a framed list with “System default” and the other languages by their own names — each with its flag, its country and its tag, the current one in the thick pill. The Language button of the Preferences page opens the same picker; both set the one setting.
- **白い熊 読書 UI follows the app's language**, not only the system's.
- **Long-press hints in the theme.** The system's tooltip, which upstream 10.2 uses on the new menu choices, is replaced by a small framed panel in the toast colours.
- **Row icons stand on the first line** of a label that wraps.
- Icons for the new Preferences buttons of 10.2 (Changelog, Page effect, Restore default catalogs).

## 10.2.22+001 — 2026-11-29

Built on **Librera Reader 10.2.22** (upstream tag `10.2.22`) — every customization of 10.1.14 carried
over onto the new upstream line.

### 白い熊 読書
- **The new menu rows wear the black-yellow look.** Upstream's reader menus now carry choices and sliders on the row itself (page layout, rotation, scrolling distance, page effect): each choice is an outlined chip, the chosen one with the thick frame, never filled; the slider takes the slider colour.
- **The book-page turn is off by default.** Upstream's new page-curl effect stays available under *Page effect*; 白い熊 読書 keeps the page on the screen and turns it by the edge pull unless you choose otherwise.
- **The Changelog link** at the bottom of Preferences opens 白い熊 読書's releases.
- Still MuPDF only, Google-free, no LibreraX notices. Native libraries rebuilt (MuPDF 1.28.6 with upstream's patched text search).

### Upstream Librera Reader 10.2.2 – 10.2.22
- Page effect in Book mode: none, a simple slide, or a book page folded over by its corner — each sideways or up and down. Faster paged mode and better zoom in it.
- Reader menus redesigned: several settings change in one menu without reopening it.
- Smoother Scroll mode: two-finger zoom and scroll follow the fingers frame by frame and zoom around the point between them; DjVu pages no longer freeze the screen while they render; high zoom stays smooth.
- PDF text can be selected and searched on a page the book opened on zoomed in.
- New option: open books on page 1 instead of where you left off.
- The library is processed in several threads, shows its progress in per cent and carries on after the app was stopped.
- Record a book read aloud to MP3, a file per page; an optional short pause after a paragraph. The “Pause on incoming calls” option is gone: reading always pauses for a call.
- The Network tab is now **OPDS**: new free catalogs, a login kept per catalog, search through OpenSearch, and a server's bare address is enough to add its catalog.
- Musician's mode: a round button goes to page 1.
- Radio: the station and the music file are remembered for each book.
- Fixes for books in ZIP archives, the opener and full screen.

## 10.1.14+002 — 2026-11-23

Built on **Librera Reader 10.1.14** (upstream tag `10.1.14`) — every customization of 10.0.19 carried
over onto the new upstream line.

### 白い熊 読書

#### The black-yellow look, applied in full
- **Every menu is a column of pills.** Librera's own popups, the long-press lists in dialogs and the 38 system popup menus: each action a full-width outlined pill with its icon, a › when it opens something, red when it deletes; switches instead of check boxes on rows that toggle; a clear divider between groups; a menu moves up before it scrolls. Lists of pure choices (numbers, languages, fonts) stay plain, with a ✓ on the chosen one.
- **Icons coloured by what a row does** — heavy green for connect and load, heavy blue for messages, light blue for people, orange for copy / share / export, rose for lock and close, red for delete — also on the buttons of Librera's Preferences page.
- **Every button is an outlined pill**, never filled: the main action of a dialog 3 dp and bold, the others thin, a deleting one red. Every switch is the outlined pill with a solid dot.
- **白い熊 読書 UI rebuilt around the surfaces.** Fourteen folding sections — Foundation, Text, Buttons & boxes, Bars, Dialogs, Switches & marks, Menus, Reading, Toasts, This page, Diagnostics, About, Maintenance, with Export / Import first — each with an icon in one of seven colours that says what kind of thing the section is, and a draggable chip of the same icon and colour in the index on top.
- **Every item has a colour of its own**, set in the section it belongs to — 63 roles in place of 17: button label, frame and main frame, dialog text, notes, frame and buttons, switch on and off, check boxes, sliders, menu label, frame and divider, each menu icon role, toasts, the reading progress line, the selection handles, and every part of the UI page itself. A role follows the colour it is derived from until it is set; ↺ on its row puts it back, and *Reset all colours* is in Maintenance.
- **Row icons follow the label's size**, on the UI page and in its headings and chips.
- **Japanese throughout.** Every text the fork adds — the UI page, Export / Import, the PDF tools, Diagnostics — is translated; the app's language setting now gives a page without English lines.

#### Since 10.0.19+010
- **Scroll mode no longer keeps closed books in memory**: every closed reader stayed alive; its controller is now released.
- **Save as** stands in the reader's top bar, between the icons and ✕.
- **Diagnostics** section: screen leaks, a heap dump on the day's first leak, crashes — each behind its own switch, with export, share, purge and keep-for-N-days.
- The UI page also opens from a long-press on the Preferences cog, both hamburgers, the reader's top-bar cog and its playlist pill.

#### Fork
- **Still MuPDF only.** Upstream 10.1 makes PDFium the default PDF engine and offers the engine choice in every build; 白い熊 読書 keeps MuPDF for everything and leaves PDFium out of the APK.
- **No “move to LibreraX” notice.**
- Native libraries rebuilt on **MuPDF 1.28.6**.

### Upstream Librera Reader 10.0.22 – 10.1.14
- Draw figures in a PDF (freehand, line, arrow, rectangle, star, line width); drawing in Book mode; a setting for saving annotations (do not save / ask / save automatically).
- Musician mode: tap zones can be dragged and resized, button size, zone style, speed bar.
- Directories chosen through the system picker can be added to the library, with icons in the browser.
- CHM and LIT books; DOC, DOCX and RTF converted by Librera's own code; TIFF through its own library.
- PDF, DjVu and TIFF covers are drawn in a separate process, so a broken file cannot hang the library.
- TTS: fixes, a wave icon while reading, mixing with other apps' sound; internet radio and `.m3u` playlists.
- MuPDF 1.28.6; fixes for text selection, split pages, RTL, hyphens, e-ink, double tap and fonts.
- Not in 白い熊 読書: the PDFium and HTML (foliate-js) engines, and with them underline / highlight in EPUB.

## 10.0.19+010 — 2026-10-31

Built on **Librera Reader 10.0.19** (upstream tag `10.0.19`).

### 白い熊 読書

#### PDF editing
- **Text boxes in Czech and every other script.** A box with letters such as ř, č, ě or ů came out empty: MuPDF falls back to a layout that drew nothing for them. Boxes now carry their own appearance in an embedded subset of the chosen font, which also travels with the box when it moves.
- **Text boxes in any font.** The same font list as form fields: Sans, Serif, Mono, your imported fonts, Android's own, or a new font file.
- **The text-box editor docks beside the box.** The page scrolls the box near the top and the editor opens right below it (above when there is no room), with the text drawn live on the page at its real size, font and colour.
- **Arrows move the box while typing.** ← ↑ ↓ → nudge it by 1 pt, repeating while held, with the preview following.
- **X / Y coordinates.** The editor shows the box's top-left corner in points from the page's top-left corner, updated as it moves; typing a value moves the box there — boxes standing in for the lines of a form without fields line up in an exact column.
- **Dragging a box shows its text**, at its real size and position, in place of a yellow square.

#### Saving
- **Edits are no longer lost on a second Back.** In a reader, any second Back (even one that only closed a panel) closed the book past the save prompt and discarded the edits. Only the main screen keeps Librera's double-Back exit.

#### Reading
- **Selection handles.** A long-press on text selects it with a handle at each end; drag either to change the extent — letter by letter, not by whole words. The handles are blue in a white and black ring, visible on white paper and in night mode, and appear in the right place from the first long-press.
- **Copied text keeps its spaces** when a selection ends inside a word, and a selection on one line no longer takes in the rest of the line.

#### UI
- **Popups in the dialog theme.** The selected-text popup and Librera's other draggable popups use the *Dialogs & menus* colours, border and corners (black ground, yellow text and border by default).
- **Popups are not cut off.** A popup whose content scrolls opens as tall as its content, up to the screen, and moves up to stay on screen.

## 10.0.19+002 — 2026-10-30

Built on **Librera Reader 10.0.19** (upstream tag `10.0.19`) — every customization of 9.6.39+009
carried over onto the new upstream line.

### 白い熊 読書
- **MuPDF only.** Upstream 10.0 adds PDFium and foliate-js as alternative engines; 白い熊 読書
  keeps MuPDF for PDFs and e-books, where the PDF tools, the night duotone and the page paging live.
  PDFium is not even packaged — the APK is 5 MB smaller for it.
- **CBR through libarchive**, upstream's new comic reader, in place of junrar.
- **Settings stay in the app's own directory.** Upstream's new syncing of the profile with a
  `Librera` directory, and its merge of `Download/Librera` into the profile, are off.
- **LibreraX stays out**: upstream's new *Export to LibreraX*, the LibreraX store badges and the
  *open it in LibreraX* offer after a failed open are hidden (the failed-open notice remains).
- The native build follows upstream's split into separate libraries (`libmupdf`, `libdjvu`,
  `libmobi`, `libantiword`, `libhqx`, `libarchive`, `liblame`).

### Upstream Librera Reader 10.0.0 – 10.0.19
Upstream's own `CHANGELOG.md` has no section for these yet; from its release notes and commits:
- Underline and highlight in EPUB and other reflowable books, kept by the app.
- SAF directories can be added to the library; the SAF directory browser shows icons; a new
  library-directories dialog.
- Read-aloud (TTS): the first request waits for the engine instead of being lost, no more
  once-a-second voice-list polling (stopping went from ~2.8 s to ~20 ms), TTS buttons at the
  bottom, a close button, faster abbreviation handling.
- A home-screen book-cover widget and book shortcuts.
- Books can be opened from a stream (`content://` without a file).
- FB2 → XHTML and HTML → EPUB converters; DOC / DOCX / ODT, footnote and image fixes; faster
  hyphenation; dictionary, bookmark-panel and password-protected-PDF fixes.
- Brightness is no longer applied in the library; the status-bar colour is saved.
- New colours and design for the directory chooser and buttons; translations for every locale.

## 9.6.39+009 — 2026-10-30

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### 白い熊 読書

#### PDF editing
- **A toolbar of PDF tools.** The reader's edit button (Scroll mode) opens a small bar over the page: fill in forms, text box, pen, eraser, undo, redo, close. A tap picks a tool (tap again to read and scroll); a long-press opens its options. Two fingers scroll and zoom with any tool. A long-press on the edit button still opens Librera's old drawing panel.
- **Fill in forms.** Fillable fields are outlined. Tap a text field to type into it; checkboxes and radio buttons toggle; drop-down and list fields show their choices. Read-only fields say so.
- **Form fields in any font.** Besides Sans, Serif and Mono, a field can be filled in any TrueType / OpenType font: your imported fonts, Android's own (`/system/fonts`), or a new one via *Import a font file…*. The font is embedded in the PDF as a subset of the characters the field uses — Japanese CID-keyed `.otf` fonts and Noto CJK collections included — and the text stays searchable and copyable. A font missing some of the characters says how many.
- **The field editor docks beside the field.** The page scrolls the field near the top and the editor opens right below it (above, when there is no room), so the field stays in view. The text is drawn over the field live — the real size at the current zoom, in the chosen font and colour, laid out exactly as it will be in the PDF (fit-to-field sizing, wrapping, centring, one-character boxes). *Field's own style* keeps the field's font, size and colour.
- **Text boxes anywhere.** Tap empty space to add a box; tap a box to edit or delete it; drag it to move it. Font (Sans, Serif, Mono), size and colour; Japanese, Chinese, Korean, Greek and Cyrillic switch to a matching font by themselves.
- **Pen.** Draw with a finger or the stylus; each stroke becomes a PDF ink annotation. Colour (swatches or any colour), thickness 0.2–12 pt with a preview, opacity, and *a finger draws too* (off: only the stylus draws, a finger scrolls).
- **Eraser.** Wipes pen strokes only where it touches the line; it can also erase text boxes and other annotations (each switchable), never form fields. The stylus's eraser end erases with any tool.
- **Undo / redo** through every edit.

#### Saving
- **Save into the original.** Closing an edited PDF asks *Save*, *Save as…* or *Don't save*, naming the original. Save writes into it — for a book another app lent as a copy, back through that app (and on to Save as if it was lent read-only). Save as keeps the original and starts in its directory. Back stays in the book; Librera's *save automatically* saves without asking. Librera saved into its own copy in Android/data.
- **Safer writing.** Changes are appended to the file (an incremental save); when that is impossible the file is written beside it and renamed over, never rewritten under the open book.
- **Books from other apps open as the real file.** The path 書類管理 (and Material Files) sends along is used first, and file managers' URIs are decoded fully — names with letters like ř or í were left encoded and fell back to a copy.

#### Reading
- **PDFs always open in Scroll mode**, where the PDF tools are — switching an open book to Paged still works for that book.
- **The reading-progress line in the accent colour** in both modes; Book mode drew it in Librera's status-bar colour.

## 9.6.39+005 — 2026-10-18

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### 白い熊 読書

#### Reading
- **Pages roll by like film.** Books now open in **Vertical** (scroll) mode instead of Librera's default **Paged** mode: the current page slides up while the next one rises from below, and a long flick rolls through several pages continuously. The switch happens once, the first time a book opens after the update; tapping the mode name in the reader's top bar still swaps between Vertical and Paged, and a switch back to Paged is kept.
- **Vertical mode stops at the page's edges.** Zoomed in, a sideways swipe pans only as far as the page's left / right edge — Librera let it run almost a screen past. Zoomed out narrower than the screen, the page stays centred. Switch *Scroll mode: stop at the page's edges* (on by default, Reading → Page).

#### UI
- **白い熊 読書 UI in the sidebar.** The fork's settings page is now the first row of the sidebar the main screen's hamburger opens, and of the Preferences page — a tap opens it.

## 9.6.39+003 — 2026-10-13

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### 白い熊 読書

#### Reading
- **Black around the page.** The area around the page is no longer Librera's light grey but a colour of its own — *Around the page* on the 白い熊 読書 UI page (Reading → Page), default `#000000` — in book mode, scroll mode and behind the page pager.
- **Book mode scrolls to the page's edges.** A vertical swipe scrolls the page; once its top or bottom edge is reached, pulling on (about 56 dp) turns to the previous / next page, which opens at its bottom / top — straight to it, without the sideways slide. On an unzoomed page a vertical swipe turns the page at once. A fling stops at the edge and never turns the page by itself.
- **Zoomed in, sideways swipes pan the page.** When the page is wider than the screen, left / right moves across it and stops at its edges instead of flipping to the next page. The page's edges never leave the screen — panning, flings and pinch-zoom are all held inside them. An unzoomed page still flips sideways as before.
- Switch *Book mode: scroll to the page's edges* (on by default). Locked pages (text formats, the lock button) and scroll mode keep Librera's own gestures.

## 9.6.39+002 — 2026-10-05

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### 白い熊 読書

#### Fixes & behaviour
- **All files access asked for on every open.** Whenever the app comes to the foreground without it, Android's *All files access* page for 白い熊 読書 opens; coming back from that page (granted or not) does not ask again until the next open.
- **Books sent from a file manager open.** Without that access a PDF in shared storage (e.g. `/sdcard/tmp`) is visible but unreadable, and opening it from another app ended in *An unexpected error occurred*. A book handed over by another app now waits for the access answer before it is resolved, and opens once access is granted.

## 9.6.39+001 — 2026-10-02

Rebased onto **Librera Reader 9.6.39** (upstream tag `9.6.39`, released 2026-09-30 as "9.6.40"). Every 白い熊 読書 feature of 9.6.25+005 carried over unchanged.

### 白い熊 読書
- Native library rebuilt on **MuPDF 1.28.5**.
- `shiroikuma/build-mupdf.sh` follows upstream's new one-release-per-MuPDF scripts (newest `Builder/all-release-<ver>.sh`; `MUPDF=<ver>` overrides).

### Upstream Librera Reader 9.6.39
- **9.6.39** (2026-09-30): MuPDF 1.28.4 → 1.28.5 (rendering and parsing fixes for PDF, EPUB, images, CBZ); small fixes.
- **Full publication date**: books keep the whole published date (not only the year), shown in the file-info sheet; *Publication date* sorting now orders by full date. Existing libraries are migrated on first start.
- **Current sort marked** in the Library, Browse and Favourites sort menus.
- **Library refresh button removed** from the library bar; rebuilding is done by *Update* in the Preferences folder panel (now with a refresh icon).
- **Pull to start sync** moved onto the Preferences page; pull-to-refresh is off while the Preferences tab is shown.
- Sardinian translation updated; release tooling (one release per MuPDF version).

## 9.6.25+005 — 2026-09-26

The first release of 白い熊 読書 — built on **Librera Reader 9.6.25** (upstream tag `9.6.25`, 2026-09-19).

### 白い熊 読書

#### Major features
- **Night mode as a yellow-on-black duotone.** Every pixel of a PDF / DjVu page is placed by its darkness between night paper (default `#000000`) and night ink (default `#FFFF00`): black print becomes full yellow, white paper full black, greys proportional — no threshold, smooth glyph edges. Works in both Vertical and Paged mode; text formats (EPUB, FB2, …) get yellow text on a black page; library covers keep their colours. **Duotone strength** 0–100 % blends it with Librera's plain inversion (0 = upstream's night mode).
- **白い熊 読書 UI** — the fork's own settings page, opened by a **long-press** on the Preferences cog, either hamburger (main screen and Library page) or the Settings tab; a tap keeps the upstream action. kxkb-style layout: bold headings underlined only as wide as their text, a thin rule between groups, deep indents per level, tight rows. Sections: Export / Import · Fork behaviour · Colours · Borders & shapes · Fonts · Reading · About; every group ends in a **live preview** and the page repaints itself as you change it.
- **App-wide black-yellow skin.** Library, settings, reader bars, all of Librera's dialogs and popup menus repainted from the page's settings: neutral text → text / secondary text, coloured text → accent (reds kept), neutral grounds and Librera's bar tint → our grounds, rounded boxes and pills → our border colour, width and corners, vector icons → accent. Book covers, page images, colour swatches, the reader's page area and web views are left alone. Master switch *白い熊 colours everywhere*; *Reset to the house defaults*.
- **Export / Import** (the family panel): SAF export directory — shown in yellow once set, red while unset, with the last export under it; one `shiroikuma-doksho_<yyyy-MM-dd_HH-mm-ss>.zip` with categories **白い熊 読書 UI** (settings + imported fonts), **Settings** (app & reading settings, web dictionaries / searches, text replacements) and **Library** (bookmarks, progress, recent, favourites, excluded, tags, playlists). Written atomically (`.part` → rename). Success: a bordered info dialog whose OK closes the dialog, the panel and the page; import ends in *Later* / *Restart now*; failures leave the panel open. The app-lock password is never exported.
- **保存復元 automation** (sister-app contract v2): `shiroikuma.doksho.action.EXPORT_STATE` / `LIST_CATEGORIES` / `CANCEL_EXPORT`, the `shiroikuma.doksho.automation` data door (describe / export / import / cancel, callers pinned by package and signing certificate), a dataSync foreground service with progress and heartbeat; *Automation export* (on), *Use authorization token?* (off) and the token row on the page.

#### UI & theming
- Colour picker: one-click swatches of the colours chosen before, a preview labelled `#AARRGGBB`, A / R / G / B sliders; live, Cancel reverts.
- Colours for screens (background, text, secondary text, accent, box border), bars & tabs (ground, ink), dialogs & menus (ground, text, border).
- Border width 0–8 dp and corner roundness 0–40 dp for boxes & buttons and for dialogs & menus.
- Fonts for interface text (font, weight 100–900, size 70–160 %) and the page's headings; each font shown in its own glyphs; import of .ttf / .otf / .ttc from anywhere (copied into the app, carried by the export).
- Launcher icon: Librera PRO's book traced as yellow line-art on black, with 読 on the left page; the same icon on the splash, notifications, file info and menus.

#### Branding & behaviour
- App id `shiroikuma.doksho`, label 白い熊 読書, installs next to every Librera.
- Every mention of Librera in all 44 translated languages reads 白い熊 読書; website, Help, rate and "What's new" point to this repository; upstream's e-mail, Telegram and PRO upsell rows removed; the licences page credits Librera Reader.
- LibreraX reading mode removed (upstream's separate closed-source app).
- All app data — profiles, settings, cache, TTS, backups, cloud copies, OPDS downloads — lives in the app's own directory; nothing is written to `/sdcard/Librera` or `Download/Librera`.

#### Packaging
- Google-free build (F-Droid stubs), but with the real RAR library, so **CBR comics open**.
- No `vmSafeMode` (upstream's F-Droid build runs with the JIT off).
- arm64-v8a only; native MuPDF 1.28.4 built from source.
- Version `9.6.25+NNN`, versionCode `7338 × 10000 + NNN`; signed with the fork's own key.

### Upstream Librera Reader 9.6.17 – 9.6.25
- **9.6.25** (2026-09-19): crash fixes; cover radius 0–5 (0 returns to the old UI style).
- **9.6.17** (2026-09-16): crash fix; LibreraX integration for opening books (removed in this fork).
