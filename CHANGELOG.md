<!-- This file carries BOTH histories: 白い熊 読書's releases first, newest on top, then Librera
     Reader's own changelog below, untouched. -->

# 白い熊 読書 — changelog

Releases of [白い熊 読書](https://github.com/ShiroiKuma0/shiroikuma-doksho), each built on a Librera
Reader release. Librera Reader's own changelog follows unchanged below.

## 白い熊 読書 10.2.31+001 — 2026-12-08

Built on **Librera Reader 10.2.31** (upstream tag `10.2.31`) — every customization of 10.2.22 carried
over onto the new upstream line.

### Fork
- **A book sent by another app is still opened as the real file** wherever its path can be found; only a true copy is read from upstream's new temporary directory, and its edits are still saved back into the original it came from. Upstream's “Add this book to Library?” panel is not shown.
- Native libraries rebuilt with upstream's patches to MuPDF 1.28.6.

### Upstream 10.2.31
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

## 白い熊 読書 10.2.22+002 — 2026-11-29

Built on **Librera Reader 10.2.22** (upstream tag `10.2.22`).

- **App language** is the first section of 白い熊 読書 UI and the first chip of its index. Its one row opens the language picker: 日本語 and English as two pills on top that never scroll, under them a framed list with “System default” and the other languages by their own names — each with its flag, its country and its tag, the current one in the thick pill. The Language button of the Preferences page opens the same picker; both set the one setting.
- **白い熊 読書 UI follows the app's language**, not only the system's.
- **Long-press hints in the theme.** The system's tooltip, which upstream 10.2 uses on the new menu choices, is replaced by a small framed panel in the toast colours.
- **Row icons stand on the first line** of a label that wraps.
- Icons for the new Preferences buttons of 10.2 (Changelog, Page effect, Restore default catalogs).

## 白い熊 読書 10.2.22+001 — 2026-11-29

Built on **Librera Reader 10.2.22** (upstream tag `10.2.22`) — every customization of 10.1.14 carried
over onto the new upstream line.

### Fork
- **The new menu rows wear the black-yellow look.** Upstream's reader menus now carry choices and sliders on the row itself (page layout, rotation, scrolling distance, page effect): each choice is an outlined chip, the chosen one with the thick frame, never filled; the slider takes the slider colour.
- **The book-page turn is off by default.** Upstream's new page-curl effect stays available under *Page effect*; 白い熊 読書 keeps the page on the screen and turns it by the edge pull unless you choose otherwise.
- **The Changelog link** at the bottom of Preferences opens 白い熊 読書's releases.
- Still MuPDF only, Google-free, no LibreraX notices. Native libraries rebuilt (MuPDF 1.28.6 with upstream's patched text search).

### Upstream 10.2.2 – 10.2.22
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

## 白い熊 読書 10.1.14+002 — 2026-11-23

Built on **Librera Reader 10.1.14** (upstream tag `10.1.14`) — every customization of 10.0.19 carried
over onto the new upstream line.

### The black-yellow look, applied in full
- **Every menu is a column of pills.** Librera's own popups, the long-press lists in dialogs and the 38 system popup menus: each action a full-width outlined pill with its icon, a › when it opens something, red when it deletes; switches instead of check boxes on rows that toggle; a clear divider between groups; a menu moves up before it scrolls. Lists of pure choices (numbers, languages, fonts) stay plain, with a ✓ on the chosen one.
- **Icons coloured by what a row does** — heavy green for connect and load, heavy blue for messages, light blue for people, orange for copy / share / export, rose for lock and close, red for delete — also on the buttons of Librera's Preferences page.
- **Every button is an outlined pill**, never filled: the main action of a dialog 3 dp and bold, the others thin, a deleting one red. Every switch is the outlined pill with a solid dot.
- **白い熊 読書 UI rebuilt around the surfaces.** Fourteen folding sections — Foundation, Text, Buttons & boxes, Bars, Dialogs, Switches & marks, Menus, Reading, Toasts, This page, Diagnostics, About, Maintenance, with Export / Import first — each with an icon in one of seven colours that says what kind of thing the section is, and a draggable chip of the same icon and colour in the index on top.
- **Every item has a colour of its own**, set in the section it belongs to — 63 roles in place of 17: button label, frame and main frame, dialog text, notes, frame and buttons, switch on and off, check boxes, sliders, menu label, frame and divider, each menu icon role, toasts, the reading progress line, the selection handles, and every part of the UI page itself. A role follows the colour it is derived from until it is set; ↺ on its row puts it back, and *Reset all colours* is in Maintenance.
- **Row icons follow the label's size**, on the UI page and in its headings and chips.
- **Japanese throughout.** Every text the fork adds — the UI page, Export / Import, the PDF tools, Diagnostics — is translated; the app's language setting now gives a page without English lines.

### Since 10.0.19+010
- **Scroll mode no longer keeps closed books in memory**: every closed reader stayed alive; its controller is now released.
- **Save as** stands in the reader's top bar, between the icons and ✕.
- **Diagnostics** section: screen leaks, a heap dump on the day's first leak, crashes — each behind its own switch, with export, share, purge and keep-for-N-days.
- The UI page also opens from a long-press on the Preferences cog, both hamburgers, the reader's top-bar cog and its playlist pill.

### Fork
- **Still MuPDF only.** Upstream 10.1 makes PDFium the default PDF engine and offers the engine choice in every build; 白い熊 読書 keeps MuPDF for everything and leaves PDFium out of the APK.
- **No “move to LibreraX” notice.**
- Native libraries rebuilt on **MuPDF 1.28.6**.

### Upstream 10.0.22 – 10.1.14
- Draw figures in a PDF (freehand, line, arrow, rectangle, star, line width); drawing in Book mode; a setting for saving annotations (do not save / ask / save automatically).
- Musician mode: tap zones can be dragged and resized, button size, zone style, speed bar.
- Directories chosen through the system picker can be added to the library, with icons in the browser.
- CHM and LIT books; DOC, DOCX and RTF converted by Librera's own code; TIFF through its own library.
- PDF, DjVu and TIFF covers are drawn in a separate process, so a broken file cannot hang the library.
- TTS: fixes, a wave icon while reading, mixing with other apps' sound; internet radio and `.m3u` playlists.
- MuPDF 1.28.6; fixes for text selection, split pages, RTL, hyphens, e-ink, double tap and fonts.
- Not in 白い熊 読書: the PDFium and HTML (foliate-js) engines, and with them underline / highlight in EPUB.

## 白い熊 読書 10.0.19+010 — 2026-10-31

Built on **Librera Reader 10.0.19** (upstream tag `10.0.19`).

### PDF editing
- **Text boxes in Czech and every other script.** A box with letters such as ř, č, ě or ů came out empty: MuPDF falls back to a layout that drew nothing for them. Boxes now carry their own appearance in an embedded subset of the chosen font, which also travels with the box when it moves.
- **Text boxes in any font.** The same font list as form fields: Sans, Serif, Mono, your imported fonts, Android's own, or a new font file.
- **The text-box editor docks beside the box.** The page scrolls the box near the top and the editor opens right below it (above when there is no room), with the text drawn live on the page at its real size, font and colour.
- **Arrows move the box while typing.** ← ↑ ↓ → nudge it by 1 pt, repeating while held, with the preview following.
- **X / Y coordinates.** The editor shows the box's top-left corner in points from the page's top-left corner, updated as it moves; typing a value moves the box there — boxes standing in for the lines of a form without fields line up in an exact column.
- **Dragging a box shows its text**, at its real size and position, in place of a yellow square.

### Saving
- **Edits are no longer lost on a second Back.** In a reader, any second Back (even one that only closed a panel) closed the book past the save prompt and discarded the edits. Only the main screen keeps Librera's double-Back exit.

### Reading
- **Selection handles.** A long-press on text selects it with a handle at each end; drag either to change the extent — letter by letter, not by whole words. The handles are blue in a white and black ring, visible on white paper and in night mode, and appear in the right place from the first long-press.
- **Copied text keeps its spaces** when a selection ends inside a word, and a selection on one line no longer takes in the rest of the line.

### UI
- **Popups in the dialog theme.** The selected-text popup and Librera's other draggable popups use the *Dialogs & menus* colours, border and corners (black ground, yellow text and border by default).
- **Popups are not cut off.** A popup whose content scrolls opens as tall as its content, up to the screen, and moves up to stay on screen.

## 白い熊 読書 10.0.19+002 — 2026-10-30

Built on **Librera Reader 10.0.19** (upstream tag `10.0.19`) — every customization of 9.6.39+009
carried over onto the new upstream line.

### Fork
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

### Upstream 10.0.0 – 10.0.19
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

## 白い熊 読書 9.6.39+009 — 2026-10-30

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### PDF editing
- **A toolbar of PDF tools.** The reader's edit button (Scroll mode) opens a small bar over the page: fill in forms, text box, pen, eraser, undo, redo, close. A tap picks a tool (tap again to read and scroll); a long-press opens its options. Two fingers scroll and zoom with any tool. A long-press on the edit button still opens Librera's old drawing panel.
- **Fill in forms.** Fillable fields are outlined. Tap a text field to type into it; checkboxes and radio buttons toggle; drop-down and list fields show their choices. Read-only fields say so.
- **Form fields in any font.** Besides Sans, Serif and Mono, a field can be filled in any TrueType / OpenType font: your imported fonts, Android's own (`/system/fonts`), or a new one via *Import a font file…*. The font is embedded in the PDF as a subset of the characters the field uses — Japanese CID-keyed `.otf` fonts and Noto CJK collections included — and the text stays searchable and copyable. A font missing some of the characters says how many.
- **The field editor docks beside the field.** The page scrolls the field near the top and the editor opens right below it (above, when there is no room), so the field stays in view. The text is drawn over the field live — the real size at the current zoom, in the chosen font and colour, laid out exactly as it will be in the PDF (fit-to-field sizing, wrapping, centring, one-character boxes). *Field's own style* keeps the field's font, size and colour.
- **Text boxes anywhere.** Tap empty space to add a box; tap a box to edit or delete it; drag it to move it. Font (Sans, Serif, Mono), size and colour; Japanese, Chinese, Korean, Greek and Cyrillic switch to a matching font by themselves.
- **Pen.** Draw with a finger or the stylus; each stroke becomes a PDF ink annotation. Colour (swatches or any colour), thickness 0.2–12 pt with a preview, opacity, and *a finger draws too* (off: only the stylus draws, a finger scrolls).
- **Eraser.** Wipes pen strokes only where it touches the line; it can also erase text boxes and other annotations (each switchable), never form fields. The stylus's eraser end erases with any tool.
- **Undo / redo** through every edit.

### Saving
- **Save into the original.** Closing an edited PDF asks *Save*, *Save as…* or *Don't save*, naming the original. Save writes into it — for a book another app lent as a copy, back through that app (and on to Save as if it was lent read-only). Save as keeps the original and starts in its directory. Back stays in the book; Librera's *save automatically* saves without asking. Librera saved into its own copy in Android/data.
- **Safer writing.** Changes are appended to the file (an incremental save); when that is impossible the file is written beside it and renamed over, never rewritten under the open book.
- **Books from other apps open as the real file.** The path 書類管理 (and Material Files) sends along is used first, and file managers' URIs are decoded fully — names with letters like ř or í were left encoded and fell back to a copy.

### Reading
- **PDFs always open in Scroll mode**, where the PDF tools are — switching an open book to Paged still works for that book.
- **The reading-progress line in the accent colour** in both modes; Book mode drew it in Librera's status-bar colour.

## 白い熊 読書 9.6.39+005 — 2026-10-18

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### Reading
- **Pages roll by like film.** Books now open in **Vertical** (scroll) mode instead of Librera's default **Paged** mode: the current page slides up while the next one rises from below, and a long flick rolls through several pages continuously. The switch happens once, the first time a book opens after the update; tapping the mode name in the reader's top bar still swaps between Vertical and Paged, and a switch back to Paged is kept.
- **Vertical mode stops at the page's edges.** Zoomed in, a sideways swipe pans only as far as the page's left / right edge — Librera let it run almost a screen past. Zoomed out narrower than the screen, the page stays centred. Switch *Scroll mode: stop at the page's edges* (on by default, Reading → Page).

### UI
- **白い熊 読書 UI in the sidebar.** The fork's settings page is now the first row of the sidebar the main screen's hamburger opens, and of the Preferences page — a tap opens it.

## 白い熊 読書 9.6.39+003 — 2026-10-13

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### Reading
- **Black around the page.** The area around the page is no longer Librera's light grey but a colour of its own — *Around the page* on the 白い熊 読書 UI page (Reading → Page), default `#000000` — in book mode, scroll mode and behind the page pager.
- **Book mode scrolls to the page's edges.** A vertical swipe scrolls the page; once its top or bottom edge is reached, pulling on (about 56 dp) turns to the previous / next page, which opens at its bottom / top — straight to it, without the sideways slide. On an unzoomed page a vertical swipe turns the page at once. A fling stops at the edge and never turns the page by itself.
- **Zoomed in, sideways swipes pan the page.** When the page is wider than the screen, left / right moves across it and stops at its edges instead of flipping to the next page. The page's edges never leave the screen — panning, flings and pinch-zoom are all held inside them. An unzoomed page still flips sideways as before.
- Switch *Book mode: scroll to the page's edges* (on by default). Locked pages (text formats, the lock button) and scroll mode keep Librera's own gestures.

## 白い熊 読書 9.6.39+002 — 2026-10-05

Built on **Librera Reader 9.6.39** (upstream tag `9.6.39`).

### Fixes & behaviour
- **All files access asked for on every open.** Whenever the app comes to the foreground without it, Android's *All files access* page for 白い熊 読書 opens; coming back from that page (granted or not) does not ask again until the next open.
- **Books sent from a file manager open.** Without that access a PDF in shared storage (e.g. `/sdcard/tmp`) is visible but unreadable, and opening it from another app ended in *An unexpected error occurred*. A book handed over by another app now waits for the access answer before it is resolved, and opens once access is granted.

## 白い熊 読書 9.6.39+001 — 2026-10-02

Rebased onto **Librera Reader 9.6.39** (upstream tag `9.6.39`, released 2026-09-30 as "9.6.40"). Every 白い熊 読書 feature of 9.6.25+005 carried over unchanged.

### Fork
- Native library rebuilt on **MuPDF 1.28.5**.
- `shiroikuma/build-mupdf.sh` follows upstream's new one-release-per-MuPDF scripts (newest `Builder/all-release-<ver>.sh`; `MUPDF=<ver>` overrides).

### Upstream in this base (not in upstream's CHANGELOG.md yet)
- **9.6.39** (2026-09-30): MuPDF 1.28.4 → 1.28.5 (rendering and parsing fixes for PDF, EPUB, images, CBZ); small fixes.
- **Full publication date**: books keep the whole published date (not only the year), shown in the file-info sheet; *Publication date* sorting now orders by full date. Existing libraries are migrated on first start.
- **Current sort marked** in the Library, Browse and Favourites sort menus.
- **Library refresh button removed** from the library bar; rebuilding is done by *Update* in the Preferences folder panel (now with a refresh icon).
- **Pull to start sync** moved onto the Preferences page; pull-to-refresh is off while the Preferences tab is shown.
- Sardinian translation updated; release tooling (one release per MuPDF version).

## 白い熊 読書 9.6.25+005 — 2026-09-26

The first release of 白い熊 読書 — built on **Librera Reader 9.6.25** (upstream tag `9.6.25`, 2026-09-19).

### Major features
- **Night mode as a yellow-on-black duotone.** Every pixel of a PDF / DjVu page is placed by its darkness between night paper (default `#000000`) and night ink (default `#FFFF00`): black print becomes full yellow, white paper full black, greys proportional — no threshold, smooth glyph edges. Works in both Vertical and Paged mode; text formats (EPUB, FB2, …) get yellow text on a black page; library covers keep their colours. **Duotone strength** 0–100 % blends it with Librera's plain inversion (0 = upstream's night mode).
- **白い熊 読書 UI** — the fork's own settings page, opened by a **long-press** on the Preferences cog, either hamburger (main screen and Library page) or the Settings tab; a tap keeps the upstream action. kxkb-style layout: bold headings underlined only as wide as their text, a thin rule between groups, deep indents per level, tight rows. Sections: Export / Import · Fork behaviour · Colours · Borders & shapes · Fonts · Reading · About; every group ends in a **live preview** and the page repaints itself as you change it.
- **App-wide black-yellow skin.** Library, settings, reader bars, all of Librera's dialogs and popup menus repainted from the page's settings: neutral text → text / secondary text, coloured text → accent (reds kept), neutral grounds and Librera's bar tint → our grounds, rounded boxes and pills → our border colour, width and corners, vector icons → accent. Book covers, page images, colour swatches, the reader's page area and web views are left alone. Master switch *白い熊 colours everywhere*; *Reset to the house defaults*.
- **Export / Import** (the family panel): SAF export directory — shown in yellow once set, red while unset, with the last export under it; one `shiroikuma-doksho_<yyyy-MM-dd_HH-mm-ss>.zip` with categories **白い熊 読書 UI** (settings + imported fonts), **Settings** (app & reading settings, web dictionaries / searches, text replacements) and **Library** (bookmarks, progress, recent, favourites, excluded, tags, playlists). Written atomically (`.part` → rename). Success: a bordered info dialog whose OK closes the dialog, the panel and the page; import ends in *Later* / *Restart now*; failures leave the panel open. The app-lock password is never exported.
- **保存復元 automation** (sister-app contract v2): `shiroikuma.doksho.action.EXPORT_STATE` / `LIST_CATEGORIES` / `CANCEL_EXPORT`, the `shiroikuma.doksho.automation` data door (describe / export / import / cancel, callers pinned by package and signing certificate), a dataSync foreground service with progress and heartbeat; *Automation export* (on), *Use authorization token?* (off) and the token row on the page.

### UI & theming
- Colour picker: one-click swatches of the colours chosen before, a preview labelled `#AARRGGBB`, A / R / G / B sliders; live, Cancel reverts.
- Colours for screens (background, text, secondary text, accent, box border), bars & tabs (ground, ink), dialogs & menus (ground, text, border).
- Border width 0–8 dp and corner roundness 0–40 dp for boxes & buttons and for dialogs & menus.
- Fonts for interface text (font, weight 100–900, size 70–160 %) and the page's headings; each font shown in its own glyphs; import of .ttf / .otf / .ttc from anywhere (copied into the app, carried by the export).
- Launcher icon: Librera PRO's book traced as yellow line-art on black, with 読 on the left page; the same icon on the splash, notifications, file info and menus.

### Branding & behaviour
- App id `shiroikuma.doksho`, label 白い熊 読書, installs next to every Librera.
- Every mention of Librera in all 44 translated languages reads 白い熊 読書; website, Help, rate and "What's new" point to this repository; upstream's e-mail, Telegram and PRO upsell rows removed; the licences page credits Librera Reader.
- LibreraX reading mode removed (upstream's separate closed-source app).
- All app data — profiles, settings, cache, TTS, backups, cloud copies, OPDS downloads — lives in the app's own directory; nothing is written to `/sdcard/Librera` or `Download/Librera`.

### Packaging
- Google-free build (F-Droid stubs), but with the real RAR library, so **CBR comics open**.
- No `vmSafeMode` (upstream's F-Droid build runs with the JIT off).
- arm64-v8a only; native MuPDF 1.28.4 built from source.
- Version `9.6.25+NNN`, versionCode `7338 × 10000 + NNN`; signed with the fork's own key.

### Upstream in this base (not in upstream's CHANGELOG.md yet)
- **9.6.25** (2026-09-19): crash fixes; cover radius 0–5 (0 returns to the old UI style).
- **9.6.17** (2026-09-16): crash fix; LibreraX integration for opening books (removed in this fork).

---

# Changelog

All notable changes to Librera Reader.

Release builds: https://github.com/foobnix/LibreraReader/releases · [Unreleased APK Direct Download](http://beta.librera.mobi)

* Search in EPUB books with the HTML+JS engine finds a word that is partly in italics or bold, such as "cata*logue*"
* Recording the book read aloud can save WAV files again: choose MP3 or WAV in the recording window; MP3 stays the default
* Drawing: widths 1, 2 and 3, each solid or dotted (5 and 8 are gone); dotted rectangles, stars, lines and arrows have solid corners; the line is as thick while you draw it as once it is on the page
* With the free pen a tap draws a dot, saved in the PDF like any line; a tap with the other drawing tools no longer shows or hides the panels
* Zooming with two fingers in page-by-page mode no longer shows the top and bottom panels when the fingers are lifted
* The Library shows books while it is being built: found books appear within a second and fill in with titles and covers as they are read, instead of an empty screen until the scan ends
* Before you allow access to storage, the Library no longer lists books it cannot open, such as ones left from a backup restored after reinstalling
* Hyphenation uses the 2026 TeX patterns for every language; already opened books are hyphenated again with them
* Russian breaks off a leading or trailing «не» (Не-сколь-ким, впол-не), so justified lines no longer stretch two words across the whole line
* Hindi, Bengali, Gujarati, Kannada, Malayalam, Tamil and Telugu are hyphenated: vowel signs and conjuncts no longer split the words
* A book opened from another app (browser, mail, file manager) is read from a temporary copy that is deleted on close; the Save button under the top panel keeps it in Download/Librera and the Library, with the reading position. Books already in the Library open as themselves
* New Sync tab: your synced books, sync status and a Sync button
* Synced books are sorted by the latest read on any device
* Switch profile from the Sync tab
* The Sync tab icon spins while syncing
* Reading position syncs more exactly between devices
* Contents open the right page for every section
* New catalog: optional user name and password, kept for that server and asked with at once
* Search in catalogs that describe it in an OpenSearch file (Ebooks libres et gratuits, textos.info...); searches with several words work on Calibre-Web
* A tapped catalog cover opens the picture itself instead of a blank book; download buttons are round
* A book in a catalog with no picture, or one that does not load, shows a green book with its format (EPUB)
* A catalog with no picture of its own shows the first letter of its name; Restore default in the catalog settings brings back the built-in catalogs and keeps your own
* The Network tab is now called OPDS, with a new list of free catalogs (Project Gutenberg, Unglue.it, Gallica, Ebooks libres et gratuits, Bibliothèque numérique romande, textos.info); those in your language come first
* Adding a catalog: the address of a server's page is enough, its login page too, or just "192.168.1.5:8083"; the app finds the OPDS catalog on it (Calibre-Web and others) and asks for the login
* Downloaded books keep their names when the catalog puts titles on several lines, and a failed download no longer saves the error page as the book
* Musician's mode: a round button beside the mode's name goes to page 1; it can be hidden in the mode's settings
* Smoother vertical scrolling: two-finger zoom and scroll follow the fingers frame by frame and zoom around the point between them; DjVu pages no longer freeze the screen while they render, and high zoom stays smooth with smaller page tiles
* Radio: the station playing, or the one chosen for the book, stays above the station list; tap it to pause or play
* The music file and the radio station are remembered separately for each book; MP3 opens in the folder of the book's music file
* Play and pause of the radio work when tapped quickly one after the other
* Removed the "Pause on incoming calls" option: reading always pauses for a call, unless it mixes with other apps' sound
* Changelog link at the bottom of the preferences, opens this page in the browser
* New option in Preferences › Advanced Settings: open books on page 1 instead of where you left off (also in Preferences › General, and for books opened in LibreraX)
* PDF search highlights the found word itself: with the PDFium engine the box was one word off on pages with math symbols
* PDF text can be selected and searched on a page the book opened on zoomed in
* Record the book read aloud to an MP3 file
* Pages with only a picture (an EPUB cover) are no longer drawn blank in the HTML engine
* In day mode the page colour is used for the whole page, also where the book sets its own background
* Internet radio: play M3U playlists, with a built-in list of recommended stations
* Music and radio buttons in the TTS panel, with seek buttons for streams
* Panels and buttons adjusted for landscape
* CHM and LIT books open, converted to EPUB
* MuPDF engine upgraded to 1.28.6
* Self test of the reading engines on your own books
* Fixed hyphenation, fonts and the e-ink theme
* Show or hide the Musician's mode button
* Fixed double tap and paged mode
* Draw shapes on PDF pages
* An animated sound icon shows while TTS is reading
* Fixed splitting pages and right-to-left reading
* Interface updates and fixes
* Page count shown for EPUB and other reflowable books (estimated, marked ≈)
* Draw on PDF pages in paged mode
* TIFF images and books open without MuPDF
* Fixed the TTS buttons, text selection and the library sort order
* TTS highlights the text being read with the HTML engine
* JS build: reads without MuPDF, with the HTML engine and PDFium
* Fixed Google Drive sync, SVG images and FB2 images
* Fonts included by default
* Comic books (CBZ, CBR) open from the archive without unpacking it first
* Home screen widget and shortcut for a book
* TTS buttons at the bottom of the reader
* Send a book with its bookmarks and progress to LibreraX; a book that crashed can be opened in LibreraX
* Fixed hyphenation, the dictionary and bookmark panels
* Reflowable books now render in a WebView with foliate-js, and PDFs with PDFium
* Icons are shown in the SAF folder browser
* SAF folders can be added to the library
* Underline and highlight in EPUB
* Open a book in LibreraX, our new modern reader for Android and iOS
* MuPDF engine upgraded to 1.28.5
* Pull to refresh in the library can be turned off
* Full published date shown and used for sorting
* The library shows its current sort
* MuPDF engine upgraded to 1.28.4
* Bookmarks are sent to LibreraX
* Cover corner radius option
* Open a book with LibreraX
* Faster footnotes (2.4x)
* BBCode formatting is off by default
* New design: floating rounded tabs, round buttons, rounded dialogs and menus, new theme colours.
* Redesigned settings, book info and TTS dialogs.
* Library button and one-tap Vertical/Paged switch in the reader.
* BBCode formatting in books.
* Bookmarks and reading position stay on the right page after font changes and sync.
* Favourites use a heart.
* Librera now appears as a media app in Android Auto
* Browse recent books in the car, with covers, titles and authors
* Selecting a book resumes it at its saved position
* Playback controls work from the car, the lock screen and Bluetooth
* TTS uses Android's standard media notification, with cover art, a progress bar and lock screen controls
* Fixed no TTS speech when the system default engine points at an uninstalled package
* Fixed the TTS notification disappearing, or staying stuck on "please wait", after a long time in the background
* Fixed audio focus not being released on pause, which left other apps muted
* Fixed a crash when requesting the notification permission from the TTS controls
* Upgraded the MuPDF engine to 1.28.3 (Librera patches ported from 1.23.7)
* Text selection now works while "crop white space" is enabled, in both book and scroll modes
* Reading direction (RTL) can now be set in scroll mode, not only in book mode
* Annotating is allowed while crop is enabled
* Fixed reflow when toggling "crop white space"
* Book mode: the clock/battery ticker stops when the status bar is hidden
* New "Show progress slider" setting to toggle the seek bar row
* Improved jump history and "Back" arrow visibility when using the slider
* More consistent brightness values when adjusting by scroll
* Fixes for formatted .txt files
* Google Drive sync is much faster: smaller listing requests, parallel downloads and a change check that skips work when nothing changed
* Deleting a book now syncs to Google Drive: it no longer comes back from another device
* Fixed Google Drive downloads failing into folders that did not exist locally
* Fixed a Google Drive sync that could stop early on files without a size
* Temporary download files are no longer uploaded to Drive
* Fixed text replacement for multiple words
* Updated the UI for changing text and background colors
* Added an alert for permanent file deletion
* Clicking on File Information metadata now navigates to the library
* Added the "iw" translation and fixed other translations
* Fixed the grid view widget
* Fixed the eye reset timer
* All-storage access is optional
* Apps can use the system file manager to open individual files
* Fixed choose profile
* Fixed contrast and brightness
* Advanced option to enable contrast and brightness for all reading modes
* Fixed Chinese language
* Fixed search in many PDF and EPUB books
* Improvements
* Fixes
* Fixes
* Librera for macOS, supports PDF, EPUB, FB2, CBZ, CBR (beta.librera.mobi for downloads)
