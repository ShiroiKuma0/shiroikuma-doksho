# CLAUDE.md — shiroikuma-doksho

**白い熊 読書** — 白い熊's fork of [Librera Reader](https://github.com/foobnix/LibreraReader) (GPL-3.0),
the MuPDF-based Android reader (PDF, EPUB, MOBI/AZW, DjVu, FB2, CBZ/CBR, DOC/DOCX, RTF, TXT, OPDS).
Package **`shiroikuma.doksho`**, installable side-by-side with Librera, Librera PRO and Librera F-Droid.

Why this fork exists: to make Librera the PDF reader and writer 白い熊 wants on the Huawei Mate XT —
first **search you can step through** (next / previous hit with a counter, not only a page grid with
highlights) and **writing on the PDF with a stylus** (real ink annotations saved into the file). Both
start from what upstream already has: `PageSearcher` reports every hit, `DrawView` + MuPDF's
`addInkAnnotationInternal` write ink.

## Sync, commit, release

Sync, commit and release are the global skills “up”, “c”, “p” with the sheet
`~/.claude/skills/up/repos/shiroikuma-doksho.md` (build, version, checks, conflict points).

## Branch & remote model (same as the sister forks)

| Branch | Role | Update mode |
| --- | --- | --- |
| `master` | Mirrors upstream's latest **release tag** (`10.2.31`, …). No fork work here. | reset to each new tag |
| `custom` | All our work, rebased onto `master`; the GitHub default branch. | rebased each sync |

- `origin` = `git@github.com:ShiroiKuma0/shiroikuma-doksho.git` (ssh, push here).
- `upstream` = `https://github.com/foobnix/LibreraReader.git` (https, **fetch only** — push URL `DISABLED`).
- Upstream tags every release with the bare version (`10.2.31` — no `v`). We base on the
  **latest tag**, never on bleeding `upstream/master` (upstream pushes several commits a day).
- **Never rename the code namespaces** (`com.foobnix.pdf.info`, `com.foobnix.*`, `org.ebookdroid.*`).
  Only the installed `applicationId` differs. Renaming would make every rebase a mass-conflict.

## Identity

| What | Value | Where |
| --- | --- | --- |
| applicationId | `shiroikuma.doksho` | `shiroikuma/fork.gradle` → flavour `doksho` |
| App label | `白い熊 読書` | `shiroikuma/fork.gradle` → `manifestPlaceholders.appName` |
| Our settings page | **`白い熊 読書 UI`** — every configurable item of the fork; opened by a **long-press on the Settings tab** of the main screen | `shiroikuma/doksho/DokshoUiActivity.java` (see *The UI page* below) |
| Flavour | `doksho` — Google-free (upstream's `app/src/noGms/java` stubs), MuPDF only (no PDFium / foliate-js engine choice — `Engines.IS_ENGINE_CHOICE` is false for us and `AppState.getPdfEngine()` / `getEpubEngine()` answer MuPDF whatever is stored — upstream 10.1 made PDFium the default and offers the choice in every MuPDF flavour; confirmed by 白い熊 2026-10-30 and again 2026-11-23; PDFium itself, `pdfiumandroid` and `pdfiumandroid-core`, is dropped from the runtime classpath in `fork.gradle`, so its `.so` files never ship), CBR through libarchive, `vmSafeMode=false`, arm64-v8a only | `shiroikuma/fork.gradle` |
| `LibreraBuildConfig.FLAVOR` | `"doksho"` → `AppsConfig.IS_FDROID` true (Google-free paths), `AppsConfig.IS_RAR` true | `app/src/doksho/java/com/foobnix/LibreraBuildConfig.java`, `AppsConfig.java` |
| Launcher icon | Librera PRO's book traced as yellow line-art on black, 読 in place of Librera's "L" swash (confirmed by 白い熊 2026-09-25) | source `shiroikuma/icon/doksho-icon.svg` ← `trace-icon.py`; resources ← `gen-icons.py` into `app/src/doksho/res` |
| App data | the app's own directory (`/sdcard/Android/data/shiroikuma.doksho/files`), **never** `/sdcard/Librera` or `Download/Librera` (白い熊 2026-09-25); default profile `白い熊 読書` | `AppProfile.DATA_DIR` / `DATA_NAME`, `AppSP.getRootDir` |
| Keystore | `~/.android-keystores/shiroikuma-doksho.jks`, alias `doksho` | `keystore.properties` (gitignored) |

## Build (summary — details in the sheet)

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ANDROID_HOME=/home/shiroikuma/android-sdk
shiroikuma/build-mupdf.sh             # native lib → app/src/main/jniLibs/arm64-v8a (once per MuPDF / JNI change)
./gradlew buildFork < /dev/null       # signed APK → ~/tmp/shiroikuma-doksho_<version>_arm64-v8a.apk, raises the counter and version code
```

- **Version:** `versionName = "<upstream release tag on master>+<BUILD_NUMBER padded to 3>"` — the bare
  `X.Y.Z` tag the fork is built on (`git describe --tags --exact-match --exclude '*+*' master`), **not**
  upstream's `FDroidVersionNumber` literal, which can lag its tag (at `10.3.1` it said `10.3.0`, and
  白い熊 確得 saw a false update; 白い熊 2026-12-20). `versionCode` is the plain `FORK_VERSION_CODE`. Both
  live in **`shiroikuma/fork.properties`** and are raised by every `buildFork`; the counter starts again
  at `+000` by itself when the tag differs from `BUILD_BASE` (the tag of the last build), the code is
  never reset.
- APK: `~/tmp/shiroikuma-doksho_<versionName>_arm64-v8a.apk`.

## The fork layer — where our changes live

Keep it a **small, legible layer** so rebases stay cheap:

- `shiroikuma/` — everything that is only ours: `fork.gradle` (flavour, signing, version, `buildFork`),
  `fork.properties` (counter), `build-mupdf.sh` (native build: adds `shiroikuma/jni/*.c` to the MuPDF
  module and HarfBuzz's `hb-subset*.cc` to its harfbuzz module).
- `app/src/doksho/` — the flavour source set: `LibreraBuildConfig` only. The Google-API stubs are
  upstream's shared `app/src/noGms/java`, added to the `doksho` source set by `fork.gradle`.
- `app/src/main/java/shiroikuma/doksho/Doksho.java` — our name and GitHub URLs (site, Help, releases, issues).
- **De-branding without touching upstream's resources** — flavour resources win over `main` by name:
  - `shiroikuma/debrand.py` generates `app/src/doksho/res/values*/strings_doksho.xml` (every string
    naming Librera, in all locales, with `白い熊 読書`; LibreraX kept) and
    `app/src/doksho/assets/licenses.html` (our header on top, crediting Librera Reader). **Re-run it
    after every upstream sync** and commit the output.
    The same script says “directory” for “folder” in the strings of its table `DIRECTORIES` (en + ja).
  - `shiroikuma/icon/gen-icons.py` writes the icon overrides: `mipmap-anydpi-v26/icon_pdf_pro.xml`
    (launcher, splash, TTS notification layouts, file info, popups all use it),
    `mipmap-xxhdpi/icon_pdf_pro.png`, `drawable-xxhdpi/icon_pro_square.png`,
    `drawable/ic_notification_librera.xml`, the foreground / monochrome vectors.
  - `app/src/doksho/res/values/config_doksho.xml` — `my_site`, `wiki_url`, `my_email` (empty), `app_name_pro`.
- Upstream files we patch (keep this list current):
  - `app/build.gradle` — one line: `apply from: "$rootDir/shiroikuma/fork.gradle"`, before `android {`.
  - `AppsConfig.java` — `doksho` joins `IS_FDROID`; `IS_DOKSHO`; `IS_RAR`.
  - `ExtUtils.java`, `org/ebookdroid/BookType.java` — CBR gated on `IS_RAR`; LibreraX mode hidden (`ExtUtils`).
  - `model/AppProfile.java` (`DATA_DIR`, `DATA_NAME`, `initDataDir`), `model/AppSP.java` (root dir,
    default profile, no Demo fallback), `LibreraApp.java` (`initDataDir`), `pdf/info/model/BookCSS.java`
    (cache / TTS / backup / cloud / OPDS-download paths), `pdf/info/Clouds.java` (cloud folder names),
    `pdf/info/ExportConverter.java`, `ui2/fragment/BrowseFragment2.java` (shortcut names) — app data.
  - `ui2/fragment/PrefFragment2.java` — About: our GitHub as site and Help, releases as "What's new",
    e-mail and PRO rows hidden, LibreraX reading mode dropped; `pdf/info/Urls.java` — rate → our GitHub;
    `pdf/info/widget/ShareDialog.java` — LibreraX entry hidden; `pdf/info/view/confline/ConfLineView.java`
    — null options skipped. Also in `PrefFragment2`: "Export to LibreraX" and the LibreraX store
    block hidden; `librerax/LibreraX.java` — `showCannotOpen` keeps the notice without the LibreraX offer.
  - `model/LibreraSafSync.java` — `isActive` / `mergeDownloadLibrera` off: the profile never syncs
    with a Librera directory nor merges `Download/Librera` (Librera's own settings) into ours.
  - `LibreraApp.java` (`DokshoStorage.register`), `OpenerActivity.java`, `MainTabs2.onAccessGranted` — All files
    access (`shiroikuma/doksho/DokshoStorage.java`; black-yellow skill, “All files access is requested at the start”,
    白い熊 2026-12-31): once per start by hand, where it is missing, a dialog of ours over the first free screen
    (“Grant” → Android's page, “Not now” → Android's picker as the fallback until the next start). A book sent by
    another app gets no dialog: the opener goes to Android's page itself and waits for the answer before it resolves
    the book — without the access a PDF in shared storage is visible but unreadable and the opener gave up (白い熊
    2026-10-05). UI page → Dialogs → File dialog has the row with the present state.
  - Sharing: every `startActivity(Intent.createChooser(…))` is `shiroikuma.doksho.DokshoShare.start(…)` —
    `android/utils/Apps.java`, `pdf/info/DialogSpeedRead.java`, `pdf/info/ExtUtils.java` (five),
    `pdf/info/view/DragingDialogs.java` (three), `ui2/fragment/PrefFragment2.java`. After a sync,
    `grep -rn createChooser app/src/main/java/com app/src/main/java/org` must print nothing.
  - Folding: `org/ebookdroid/ui/viewer/VerticalViewActivity.java` — one line in `onConfigurationChanged`
    (`DokshoFold.reopened`).
  - PDF tools (`shiroikuma/doksho/annot`): `pdf/info/wrapper/DocumentWrapperUI.java`,
    `sys/VerticalModeController.java`, `org/ebookdroid/core/DecodeServiceBase.java`,
    `org/ebookdroid/droids/mupdf/codec/MuPdfDocument.java`; `pdf/info/ExtUtils.java` (`filmPdf`);
    `pdf/info/view/ProgressDraw.java` (accent colour).
  - Saving edits into the original: `OpenerActivity.java` (`DokshoOrigin.realFile` before Librera's
    copy fallback, `DokshoOrigin.opened` as the book opens), `sys/VerticalModeController.java`
    (`onCloseActivityAdnShowInterstial` → `annot.SaveOnClose.ask`), `ui2/AdsFragmentActivity.java`
    (only the main screen arms the double Back — in a reader a second Back skipped the save prompt).
  - Text selection with handles, letter by letter (`shiroikuma/doksho/SelectionHandle.java`):
    `org/ebookdroid/core/AbstractViewController.java` (`selectionEnds`, `clip`),
    `org/ebookdroid/droids/mupdf/codec/TextWord.java` (letter boxes, `part`), `MuPdfPage.java`
    (`normalizeChars`), `sys/AdvGuestureDetector.java` (handles shown on long-press, no 36 dp offset),
    `pdf/info/wrapper/DocumentWrapperUI.java` (handles placed beside the selection).
  - `pdf/info/view/DragingPopup.java` — `DokshoPopupFit.fit` sizes scrolling popups to their content
    and keeps them on screen; `DokshoSkin` themes the popup card as a dialog.
  - Screen leaks in Scroll mode (every closed reader stayed in memory): `org/ebookdroid/ui/viewer/VerticalViewActivity.java`
    (`onDestroy` runs the controller's `onDestroy` / `afterDestroy`, which nothing called),
    `org/ebookdroid/core/AbstractViewController.java` (`onDestroy` releases the gesture detector),
    `com/foobnix/sys/AdvGuestureDetector.java` (`release` — off the event bus),
    `pdf/info/wrapper/DocumentWrapperUI.java` (`onDestroy` — off the event bus; `onLoadBookFinish`
    installs `annot.SaveAsPill`, the top bar's Save as between the icons and ✕).
  - Diagnostics (`shiroikuma/doksho/DokshoDiag.java`, UI page → Diagnostics: screen leaks, a heap dump
    on the day's first leak, crashes; files in `files/diag`): `LibreraApp.java` (`DokshoDiag.init`,
    `installCrashHandler` wrapping upstream's handler).
  - MuPDF only: `pdf/info/Engines.java` (`IS_ENGINE_CHOICE` false for `doksho`), `model/AppState.java`
    (`getPdfEngine` / `getEpubEngine` answer MuPDF when there is no choice).
  - Black-yellow menus: `pdf/info/view/MyPopupMenu.java` (`DokshoMenus.decorate` / `fitOffset` /
    `afterShow`), and **one import line** in each file that used `android.widget.PopupMenu` —
    `import shiroikuma.doksho.menu.PopupMenu;` in `pdf/info/PdfEngineMenu.java`, `EpubEngineMenu.java`,
    `AnnotationsSaveMenu.java`, `pdf/info/view/HypenPanelHelper.java`, `DragingDialogs.java`,
    `pdf/info/wrapper/PopupHelper.java`, `pdf/search/menu/MenuBuilderM.java`,
    `ui2/fragment/BookmarksFragment2.java`, `PrefFragment2.java`, `OpdsFragment2.java`. After a sync,
    `grep -rl '^import android.widget.PopupMenu;' app/src/main/java/com app/src/main/java/org` must
    print nothing: a new upstream file is switched the same way.
  - `ui2/fragment/PrefFragment2.java` — `showUpdateNotice` returns for `IS_DOKSHO` (no “move to LibreraX”).
  - `ui2/fragment/PrefFragment2.java` — `WWW_CHANGELOG` (the Changelog row, upstream 10.2) → our releases.
  - `ui2/fragment/PrefFragment2.java` — the Language button (`appLang`) opens `DokshoLanguage.show` for
    `IS_DOKSHO`: one picker, one stored value (`AppState.appLang`).
  - `model/AppState.java` — `isBookPageCurl` defaults to off for `doksho` (白い熊 2026-11-29): upstream's
    page-curl effect stays available under *Page effect*, edge paging is the default.
  - `pdf/info/view/MyPopupMenu.java` — upstream 10.2's rows with choices / a slider on them go through
    `DokshoMenus.decorateChoices` / `decorateSeek` / `seekTint` (outlined chips, thick frame on the chosen
    one); a label row is decorated as a title.
  - `ui2/fragment/SearchFragment2.java` — the filter look of the Library tab (`shiroikuma/doksho/filter/`,
    black-yellow skill “Filters”, 白い熊 2026-12-20): four one-line hooks to `LibraryFilters` — `install`
    (end of `onCreateView`), `restyle` (end of `onTintChanged`), `narrow` (in `prepareLibrary`, after
    `removeUnreadable`: format counts and the chosen format), `shown` (end of `populateDataInUI`).
  - `README.md` — ours (upstream edits theirs every release: on a rebase conflict keep ours).
  - `.gitignore` — our block at the end.

## The UI page, the skin, Export / Import, automation

All in `app/src/main/java/shiroikuma/doksho/` (fork-only files):

- **`DokshoUi`** — every setting of the page with its default (one prefs file, `doksho_ui`); the
  defaults are pure `#000000` grounds and `#FFFF00` ink / borders. `stamp()` bumps on every change.
- **`DokshoUiActivity`** — the page, built in code in the **kxkb UI page format**: 36 / 54 / 72 / 90 dp
  indents (heading / sub-heading / row / sub-row), headings bold and underlined only as wide as their
  text, a 1 px rule and 10 dp between top-level groups, tight 4–5 dp rows; anything you press without a switch or swatch is an outlined pill (`actionRow` — 3 dp
  frame and bold for the main action of its block, 1.25 dp otherwise, › when it opens another screen, the
  explanation beneath it). Under the title an **App
  settings** row opens Librera's Preferences tab (from the main screen it switches there; from a reader a
  main screen opens over the book, so Back returns to it). Sections: **Export / Import**
  (first — the panel row, whose summary shows the directory in yellow or "not set" in red and the last
  export; then the three automation rows), **Fork behaviour** (master skin switch, reset), **Colours**
  (Screens · Bars & tabs · Dialogs & menus), **Borders & shapes** (Boxes & buttons · Dialogs & menus:
  width 0–8 dp, corners 0–40 dp), **Fonts** (Interface text · Page headings: font, weight 100–900,
  size), **About**. Every group ends in a live **Preview**; the page repaints itself in the new values.
- **`DokshoLanguage`** — **App language**, the first section and the first chip of the page (black-yellow
  skill, the dialog of 2026-11-27): 日本語 and English pinned as two pills, a framed scrolling box with
  “System default” and the rest by their own names, flag / country / tag on every row. It stores Librera's
  own `AppState.appLang`; the list (`LANGS`: code, country, flag) is written once there — all of Librera's
  languages are above four fifths, one row per language (`iw` is `he`), both Chinese scripts. Flags:
  `shiroikuma/gen-flags.py` → `app/src/doksho/res/drawable-nodpi/doksho_flag_*.png` (Noto Color Emoji),
  referenced by resource id. `DokshoLanguage.wrap` gives our own activities the chosen language.
- **Long-press hints** — `DokshoSkin.tooltip` (Android 11+) moves a view's platform tooltip text to
  `DokshoViews.tip`, a panel in the toast roles; a view with a long-press action of its own shows none.
- **`ColorPickerDialog`** — the house picker in `share/Panel`: at the top, always in sight, what is coloured
  (`show`: a plate with `#AARRGGBB`; `choose`: what the caller draws, the share pill), then one-click swatches of
  the colours chosen before (newest first, topped up with the house colours), R/G/B sliders and the code field, all
  following each other. `show` has A too and is live, Cancel reverts; `choose` changes nothing before OK. **`FontPickerDialog`** + **`DokshoFonts`** — every font drawn in its own
  glyphs; import copies a .ttf/.otf/.ttc into `files/fonts` (travels in the export).
- **`DokshoSkin`** + **`SkinDrawable`** — the app-wide skin. Librera paints in code, so a theme cannot
  reach it: every window is walked after each layout pass and repainted by role (neutral ink → text /
  secondary, coloured ink → accent, neutral grounds and Librera's tint fills → our grounds, rounded
  boxes/pills → our border and corners, vector icons → accent; bitmaps, saturated colours, the reader's
  `documentView`/`pager2`, `org.ebookdroid.*` and `NO_SKIN`-tagged views are left alone). Activities
  are reached through lifecycle callbacks (`LibreraApp` hook); **dialogs and popups through their window
  background**: the flavour overrides `bg_dialog_round_dark/light` and `bg_popup_round` with
  `<drawable class="shiroikuma.doksho.SkinDrawable$…">`, which draws our dialog colours live and hands
  its window to the walker — no upstream dialog call site is edited. `applyToLibrera()` also sets
  Librera's own knobs (OLED theme, bar tint, UI text colour) whenever its state loads (`AppProfile.init`
  hook). Keep rules: `shiroikuma/proguard-doksho.pro`.
- **`DokshoNight`** — the reader's night mode as a duotone: each page pixel placed by its darkness
  between night paper (default `#000000`) and night ink (default `#FFFF00`), so a black-and-white
  book becomes entirely yellow on black; a strength slider blends it with Librera's plain inversion
  (0 = upstream's night mode). Hooks: `MagicHelper` (`isNeedMagic`, `udpateColorsMagic`,
  `getTextColor`/`getBgColor`), `MuPdfPage.render` (render un-inverted, then recolour),
  `RawBitmap.invert` (no second inversion), `ImageExtractor.proccessOtherPage` (covers exempt via
  `coverBegin/End`). Page section: Reading → Night mode.
  `MagicHelper.isNeedBookBackgroundImage` answers false (`DokshoNight.plainPaper`) unless
  `DokshoUi.PAPER_PICTURE` (Reading → Page, off by default; 白い熊 2026-12-23) asks for Librera's paper
  picture — and still while either night mode of ours is on: it greyed the night paper in Book mode.
  **Black-yellow night mode** (`DokshoUi.NIGHT_BY`, 白い熊 2026-12-23): the duotone at full strength with
  each page's own levels first — `DokshoNight.measure` finds the paper (the tallest narrow peak of the
  brightness histogram → white point) and the darkest print (black point) on a 256 px render of the
  whole page, cached per book and page; a page without paper takes the book's last good levels. Hooks:
  `MuPdfPage.render` (`dokshoLevels`), `DjvuPage.renderBitmap`. Its toolbar icon (`DokshoNightButton`,
  `doksho_night_by.xml`) is added in code right after the sun / moon button: `DocumentWrapperUI`
  (`brightness`), `HorizontalViewActivity` (`dayNightButton`) — one line each, upstream's layouts untouched. It hides the sun / moon button unless
  `DokshoUi.NIGHT_SUN_BUTTON` keeps it (off by default, 白い熊 2026-12-23): alone, the icon switches day ↔
  black-yellow; beside the sun / moon button, plain night ↔ black-yellow.
- **`DokshoPaging`** — book mode as 白い熊 reads a PDF: the page never leaves the screen (pans
  clamped to its edges, flings too); zoomed wider than the screen, a sideways swipe pans instead of
  flipping (`CustomViewPager.onInterceptTouchEvent` yields); a vertical pull past the top / bottom edge
  turns the page without the slide, opening at the new page's top / bottom. Unlocked pages in the
  horizontal pager only; switch `EDGE_PAGING`. The colour around the page (`C_PAGE_SURROUND`, default
  black) replaces Librera's light-grey foreground in `PageImaveView.onDraw`, `EventDraw.process`
  (scroll mode) and the pager background (`HorizontalViewActivity`). Page section: Reading → Page.
  Scroll mode (the film roll 白い熊 wants): `VScrollController.getScrollLimits` holds sideways panning
  to the page's edges (`scrollLimitsX`, switch `SCROLL_EDGES`); `ExtUtils.showDocumentWithoutDialog`
  calls `filmOnce()` — books switch from Book to Scroll mode once (`FILM_DEFAULT_DONE`), a later
  switch back is respected; `filmPdf()` beside it opens every **PDF** in Scroll mode (where the PDF
  tools are) unless the open is the reader's own mode switch — the same file reopened from inside a
  reader activity. The UI page link is also the first row of the Preferences page / sidebar
  (`PrefFragment2` → `DokshoUiActivity.addLink`).
- **`DokshoFileDialog`** + **`files/*`** — the ONE file dialog for every save / open / choose-directory of the
  fork (black-yellow skill, “File dialog — one for every disk operation”, 白い熊 2026-12-31), ported from
  白い熊 書類管理 (`filelist/SkSaveDialog.kt` and its neighbours; a change of the form is made there first).
  `DokshoFileDialog` is the front every caller uses (`open` / `save` / `directory` / `pickTagList`, with the
  line under the title as a string id); `FileDialog` the shell (insets, menus and panels inside the frame,
  what steps aside when room is short); `ListView` the five looks, thin lines and grip; `SearchView` field,
  pills, info, tag panel; `SearchFilters` the model for the house `FilterHead` (`setFieldShown(false)`: the
  dialog has its own field); `SearchSession` walks the tree once off the main thread and filters in memory;
  `TagNames` the rules of names, tags and queries — plain Java, **ported from `SkTagNames.kt`, never changed
  here alone**; `TagStore` what is remembered (order, looks, hidden ones in `doksho_ui` as `fd_*`, exported;
  directories used last and the tag list's path in `doksho_file_dialog`, not exported); `Places`, `Thumbs`.
  `SystemPicker` is Android's own picker for when the All files access is missing. Colours: roles `C_FD_*`
  (UI page → Dialogs → File dialog). Strings: `strings_doksho_files.xml`, en + ja. The library's
  directories and the Directories tab's storages: see `DokshoPlaces`.
- **`DokshoBrowse`** — the Directories tab in the form of the file dialog (白い熊, 2027-01-01): `FileDialog` in
  `Mode.BROWSE` (no head, frame or foot; hearts on the rows, covers of books in the tiles, a directory's menu by a
  long press, a ⋮ menu; `FileDialog.Browser` is what the tab does) laid over upstream's list, which comes forward only
  without the access and for a provider's address without a path. Hooks: `BrowseFragment2` (`onCreateView`, `populate`,
  `displayAnyPath`, `isBackPressed`, `notifyFragment`, `onDestroyView`; `deleteFolderPopup` public),
  `AppData.getFavoritePaths`. Each page keeps clear of the bars itself (`keepClear`), not through `UIFragment`'s
  floating header.
- **Librera's chooser** (`pdf/info/widget/ChooserDialogFragment.java`) asks through our file dialog with the access:
  its four starters give a fragment that is never shown, and `setOnSelectListener` opens the dialog. Every caller names
  what it is for and the endings it takes with `.purpose(…)`; after a sync,
  `grep -rn -A4 "ChooserDialogFragment.c" app/src/main/java/com` must show one at each.
- **`DokshoShare`** + **`share/*`** — the ONE share dialog in place of the system's sheet (black-yellow skill,
  “Share dialog” and “The editor of a share pill”, 白い熊 2026-12-31), ported from 白い熊 記事 (`sk/SkShare*.java`,
  `SkShareEditor.kt`). `DokshoShare.start(context, intent, title)` takes what upstream gave to `createChooser`;
  `SharePanel` the dialog (pills, order, hidden apps, menus, sending), `ScrollMarks` the fades, grip and floating
  count, `ShareEditor` the editor of a pill, `AppPicker` the installed apps
  and `SharePicture` the PNG of 96 × 96 px made of an app's icon or a picture (both kept with the pill), `SharePill` its look and the 25 glyphs (**their keys are the same in
  every app and never change**), `ShareStore` what is kept (`share_*` in `doksho_ui`, exported), `ShareTargets`
  the contract for direct targets, `PickDestination` the activity that asks the other app, `Panel` / `PillMenu`
  the frame and menus. Colours: roles `C_SH_*` (UI page → Dialogs → Share dialog). Strings:
  `strings_doksho_share.xml`, en + ja. `DictsHelper`'s `ACTION_SEND` is a dictionary look-up, not a share.
- **`DokshoPlaces`** — the library's directories and the storages of the Directories tab chosen in our file dialog (白い熊,
  2026-12-31): new ones are real paths, kept in `BookCSS.dokshoPlaces` (JSON) beside upstream's `pathSAF`, whose SAF
  addresses and grants stay untouched. Upstream itself turns a SAF address of the library into its path when the settings
  are read with the All files access (`withSafFoldersAsPaths`, widening one inside Download to Download); a path on our
  list is exempt from that. The same directory is recognised in both forms (`isSame`) and scanned once (`isCovered`).
  Android's picker remains: without the access, for giving a lost grant again (`askToRegrantLibraryStorage`), and in
  `LibreraSafSync.startPick`, which is reached only without the access. Hooks: `MainTabs2` (`startAddLibraryStorage`,
  `onLibraryDirectoryAdded`), `BrowseFragment2` (menu, *Add storage*), `BookCSS` (field, `load1`), `AppProfile.resetSettings`,
  `PrefDialogs.addSearchPath`, `SearchAllBooksWorker`, `CheckDeletedBooksWorker`.
- **`SideScroll`** — every line of ours that scrolls sideways (never a bare `HorizontalScrollView`): clipped at its
  own edge.
- **`DokshoFold`** — folding and unfolding in Scroll mode: the flavour manifest gives `VerticalViewActivity` the
  missing `configChanges` (upstream names only the turn), so that Android no longer closes the reader with an open
  Save as; a PDF is laid out in place, a text book is recreated as before. Book mode is as upstream.
- **`ExportImportPanel`** + **`backup/ShiroikumaExport`** — the family Export / Import (ported from
  termux-api): export directory chosen with the file dialog (a file Uri; device-local `doksho_eximport`), ZIP
  `shiroikuma-doksho_<yyyy-MM-dd_HH-mm-ss>.zip` written as `.part` and renamed, categories **ui**
  (page prefs + imported fonts), **settings** (`app-State/CSS/WebDict/WebSearch/TextReplacement.json`
  + `AppTemp` prefs minus device keys), **library** (bookmarks, progress, recent, favourites, exclude,
  tags, playlists). The app-lock password is never exported. Export flushes Librera's state and its
  write queue first; import merges with `commit()`, writes files atomically, then `AppProfile.clear()`
  so the running app cannot save its stale memory over the restore. Dialog chain as the sister apps:
  success info → OK / Later closes info + panel + page; failures leave the panel open.
- **`automation/*`** — the 保存復元 contract v2 (from `~/git/shiroikuma-jiyusagyoban/sister-app-contract-backup-automation-hand-off.md`),
  ported from termux-api's Java set: `StateExportReceiver` (`shiroikuma.doksho.action.EXPORT_STATE` /
  `LIST_CATEGORIES` / `CANCEL_EXPORT`, `goAsync` — the export is seconds), `AutomationProvider`
  (`shiroikuma.doksho.automation`: describe / export / import / cancel, callers pinned by package +
  certificate), `AutomationDataService` (dataSync FGS), `AutomationAuth` (prefs `shiroikuma_automation`,
  never exported), `AutomationProgress`, `AutomationJobs`, `AutomationForeground`.
- **`annot/*`** — the PDF tools (Scroll mode, PDFs only): `DokshoPdf` (natives in
  `shiroikuma/jni/doksho_annot.c`, compiled into libmupdf by `build-mupdf.sh`: form fields, FreeText
  boxes, ink, eraser, MuPDF's undo journal, incremental / rename-over save), `AnnotSession` (screen ↔
  page geometry; edits on the decoder thread under `TempHolder.lock`, then the pages re-open),
  `AnnotLayer` (the overlay over `drawView`), `AnnotTools` (the toolbar — tap a tool, long-press for
  its options popup — and the dialogs). Settings `ANNOT_*` / `PEN_*` / `ERASER_*` / `TEXT_*` /
  `FORM_*` in `DokshoUi`. Form fields can be filled in any TrueType / OpenType file (`FormFonts`:
  the three built-ins, imported fonts in the app's fonts directory, `/system/fonts`): MuPDF draws the
  field, then `setWidgetValueFont` replaces the text part of its appearance with ours, in a Type0 font
  embedded as a subset cut by HarfBuzz (`hb-subset`, compiled in by `build-mupdf.sh` — MuPDF's own
  subsetter fails on CID-keyed CFF; for those the codes are CIDs read from the CFF charset). The
  editor (`FormEditor`) docks beside the field, the text is drawn over it live at its real size
  (`FieldPreview`, the same layout as the native `dk_layout`). Closing with edits: `SaveOnClose`
  (Save into the original — for a copy another app sent, written back through its URI; Save as in
  `DokshoFileDialog`, starting in the original's directory). Hooks: `DocumentWrapperUI` (`editTop2` tap opens the bar, long-press keeps
  upstream's panel), `VerticalModeController.getActivityController`, `DecodeServiceBase`
  (`runEdit`, `editPage`, `reopenPages`), `MuPdfDocument.saveAnnotations` → `DokshoPdf.save`.
- **The black-yellow theme** (global `black-yellow-theme` skill, applied in full at 10.1.14+002):
  - **`DokshoUi`** is the one role table: 63 colour roles, each a `Setting`; an item role
    (`C_BTN_FRAME`, `C_MENU_TEXT`, `C_PAGE_NOTE`, …) carries a derived default (`of(parent)` / `mix`)
    and follows it until set — `isSet`, `unset`, `defaultOf`, `resetColours`. The two primaries and the
    colours that carry meaning are written once, at the top of that file. A new widget gets a new role
    there and a row on the page in the section of its item (`roles(...)` + `ROLE_TITLES`).
  - **`DokshoTheme`** — the shapes: `pill`, `outlinedSwitch` (the dot centred with a layer inset,
    never an `InsetDrawable`), menu icon roles `Role`, the seven section colours `Sec`,
    `labelIconSize` (1.25 × the label, floor 18 dp) and `tinted`.
  - **`DokshoSkin`** maps what the walker meets onto item roles: buttons (pills; red when the label
    deletes), dialog buttons, links, icons, text fields, check boxes / radio buttons (selection marks),
    sliders; **`DokshoRowIcons`** gives the buttons of Librera's Preferences page their icon and role
    colour from a table keyed by view id (an id upstream removes fails the compile — drop its line).
  - **`DokshoMenus`** styles `MyPopupMenu` rows and AlertDialog action lists (icon, role and › from a
    table keyed by Librera's label strings); **`menu/PopupMenu`** is the drop-in for the platform
    popup: a menu with an icon is a column of pills, one without is a pure choice list with a ✓.
  - **The UI page** (`DokshoUiActivity`): `SECS` is the section registry — key, title, icon, section
    colour — read by both the heading and its chip (`DokshoSectionIndex`); in the default order no two
    neighbours share a colour. Sections follow the surfaces: App language (first), Export / Import, Foundation, Text,
    Buttons & boxes, Bars, Dialogs, Switches & marks, Menus, Reading, Toasts, This page, Diagnostics,
    About, Maintenance (*Reset section order*, *Reset all colours*, reset everything). Row icons are the
    label's start drawable (`labelIcon`); ↺ on a colour row resets that role.
  - **Japanese**: every fork string is translated. `shiroikuma/gen-ui-strings.py` writes
    `values/` and `values-ja/strings_doksho_ui.xml` from one table (edit the table, re-run);
    `strings_doksho_annot.xml` and `strings_doksho_diag.xml` have hand-written `values-ja` twins;
    `debrand.py` fills the reworded strings upstream's `values-ja` lacks (`JA_FILL`). Before a build is
    done the key sets must match (untranslatable names and glyph samples excepted).
  - By decisions carried over from the sister apps: check boxes and radio buttons stay selection marks,
    glyph-only buttons stay glyphs, pen / text colours of annotations are data. Upstream's screens keep
    the walker (白い熊, 2026-11-23) — not the resources-loader “mixed way”.
- **Progress line** — `ProgressDraw.updateColor` paints in `C_PROGRESS` while the skin is on (Book
  mode drew it in Librera's status-bar colour, which the skin never reached).
- Manifest: `app/src/doksho/AndroidManifest.xml` (merged; upstream's untouched). Strings:
  `app/src/doksho/res/values/strings_doksho_ui.xml`.

Upstream files touched by this layer: `LibreraApp.java` (skin register), `model/AppProfile.java`
(`applyToLibrera` before `TintUtil.init`), `pdf/SlidingTabLayout.java` + `ui2/MainTabs2.java` (long-press on the Settings tab — MainTabs2 re-binds every tab's long-press to the drawer after the bar is built, so the Settings tab is exempted there too; the SlidingTabLayout hook covers the bar rebuilding itself). The page also opens on a long-press of the Preferences cog (`onProfileEdit`, `ui2/fragment/PrefFragment2.java`) of both hamburgers (`imageMenu1` in `ui2/MainTabs2.java`, `menu2` in `ui2/fragment/SearchFragment2.java`) , of the reader's top-bar cog (`prefTop`, `pdf/info/wrapper/DocumentWrapperUI.java`) and of its bottom ≡ playlist pill (`playListParent`, `pdf/info/view/DialogsPlaylist.java`); a tap keeps upstream's action.

## Changelog

Ours is `CHANGELOG-shiroikuma.md`; upstream's `CHANGELOG.md` is never touched.

## Working rules (override harness defaults where noted)

- **No `Co-Authored-By: Claude` / "Generated with Claude" trailer** in commits or PR bodies — end the
  message at the last line of the body. (Global rule, `~/.claude/CLAUDE.md`.)
- **Build when a change is finished** (global `/after-build` standing authorization). Never
  `adb install` / `adb uninstall`; 白い熊 installs from `/sdcard/tmp/`. `adb` always unsandboxed.
- Git, `gh`, Gradle and keystore commands run with the sandbox disabled (writes under `~/git`, `~/.ssh`).
- Never delete or overwrite a built APK (global rule). `buildFork` refuses to overwrite one.
- Device: Huawei Mate XT tri-fold — see the global `mate-xt-folded-screen` skill for its geometry quirks.
