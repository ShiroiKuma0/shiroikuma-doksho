<div align="center">

<img src="shiroikuma/icon/doksho-icon-512.png" width="120" alt="白い熊 読書 icon" />

# 白い熊 読書

**A black-and-yellow PDF and e-book reader, tuned down to the last pixel.**

A fork of [Librera Reader](https://github.com/foobnix/LibreraReader) with **major additions**: PDF
editing — forms filled in any font, text boxes, pen and eraser, saved into the original file — a
yellow-on-black night mode for PDFs, one file dialog with a search by names and tags, a share dialog
of its own, one settings page for the whole look of the app, an app-wide black-yellow skin, category Export / Import, and headless backup automation — on a Google-free build.

Installs **side-by-side** with Librera, Librera PRO and Librera F-Droid (app id `shiroikuma.doksho`).

**📥 Latest release: [`10.3.10+007`](https://github.com/ShiroiKuma0/shiroikuma-doksho/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-doksho/releases)

</div>

---

## ✍️ Write on the PDF itself

The reader's edit button opens a small toolbar over the page: **fill in forms**, **text boxes**,
**pen** and **eraser**, with undo and redo. A long-press on a tool opens its options: colour,
thickness and opacity for the pen, size and what it erases for the eraser, font, size and colour
for text. Text boxes and form fields take **any TrueType or OpenType font** — your own, Android's, or the three
every viewer has. The font goes into the PDF cut down to just the characters used, Japanese
included. While you type, the text is drawn over the field at its real size and zoom, so you see
exactly how it sits among the print. A text box's editor docks beside it with arrows that nudge
it point by point and its X / Y in points, so the lines of a form without fields line up in a
column. Everything is real PDF content: form values, annotations and
ink, readable in any viewer.

---

## 💾 Saved where the file lives

Closing an edited book asks **Save**, **Save as…** or **Don't save**. Save writes into the original
file, even one handed over by another app; Save as keeps the original and opens in its directory.
Saving appends the changes to the file instead of rewriting it under the open book. Books sent
from 書類管理 or any file manager open as the real file, not as a hidden copy.

---

## 🌙 Night mode that turns print into yellow on black

The reader's night mode is a duotone: every pixel of a PDF or DjVu page is placed by its darkness
between night paper and night ink — black print becomes full yellow, white paper full black, and
every grey a smooth step between. A black-and-white book reads as pure yellow on black; a strength
slider lets colour pictures keep some of their own hues.

The **black-yellow night mode** goes one step further for scans that are not black on white: it
measures each page's own paper and print first, so grey paper becomes pure black and grey print
full yellow. One icon in the reader's toolbar — a page with a moon — switches between day and it.

---

## 🎞️ Pages that roll by like film

PDFs open in Vertical (scroll) mode: the page slides up while the next one rises from below, and a
long flick rolls through page after page without stopping. Black around and between the pages instead
of Librera's light grey. Zoomed in, a sideways swipe pans only as far as the page's own edges. Prefer
Paged? There, up / down scrolls to the page's edge and pulling on turns the page, and a zoomed page
pans sideways instead of flipping.

---

## 🔎 A library you narrow at a glance

The Library tab counts as you type — “**3** / 412” inside the search field — and a thin bar under it
shows the whole library by format, EPUB green, PDF blue, DjVu orange: tap a segment and only that
format remains. What is on stands in one row as tokens with a ✕; the fold button opens the filters in
place under it — format with counts, what the search looks in (author, series, genre, tags, …) and the
sort order — while the list stays usable beneath. Hold a chip and carry it to reorder it, or up into
the row to keep it at hand.

---

## 🗂️ One file dialog, and it finds things

Saving, opening, choosing a directory and browsing in the Directories tab all look the same: a path
line that leads to every storage and favourite, four orders, five looks from a compact list to large
tiles with book covers. The search goes through everything below the open directory as you type — by
name, by regular expression, or by the tags in a file name like
`Title (Author) -- [code] (year) tag.pdf` — and narrows by kind, code, year and tag.

---

## 📤 A share dialog you arrange yourself

Sharing opens a dialog of our own instead of Android's sheet: each target is a pill you can drag into
place, hide, rename and give a colour, a glyph or a picture. People and places inside the sister apps
can stand there as direct targets, one tap away.

---

## 🎛️ 白い熊 読書 UI — one page for the whole look

Long-press the Preferences cog or either hamburger and the fork's own settings page opens: folding
sections with a draggable index of chips on top, each with its own coloured icon. Every item of the
app has a colour of its own there — 63 roles, from a button's frame to a menu's divider — next to
border widths and corner roundness down to zero, and interface and heading fonts, including your own
imported .ttf / .otf, each shown in its own glyphs. The first section is **App language**: 日本語 and
English on top, every other language with its flag below. The whole page is in Japanese when the
app is.

---

## 🖤 The whole app in black and yellow

Library, settings, reader bars, all of Librera's dialogs and popup menus are repainted from that
page: pure black grounds, yellow text and borders by default. Every button is an outlined pill,
never filled; every switch an outline with a solid dot; every menu a column of pills whose icons
are coloured by what the row does — green to load, orange to share, red to delete. Even the
long-press hints wear the theme. Book covers, page images and meaningful colours are left exactly
as they are.

---

## 📦 Export / Import and 保存復元 automation

One `.zip` carries the UI page, the reading settings and the whole library (bookmarks, progress,
recent, favourites, tags, playlists) — pick the categories, restore just those. Sister apps
(白い熊 応用管理 · 白い熊 自由作業盤) can run the same backup headlessly.

---

## 🔒 Google-free, and nothing on your shared storage

No Google services, ads or analytics, and no LibreraX tie-ins; one engine, MuPDF, for every
PDF and e-book (upstream's PDFium and foliate-js engines are left out); CBR comics still open. Settings, profiles, caches and
backups live in the app's own directory — nothing is written to `/sdcard/Librera` or
`Download/Librera`. It asks for *All files access* once at each start until it has
it, so any book on the phone — including ones handed over by a file manager — opens. Full speed (no `vmSafeMode`), arm64.

---

## Built on Librera Reader

A fork of [Librera Reader](https://github.com/foobnix/LibreraReader) by Ivan Ivanenko (app id
`shiroikuma.doksho`, so it coexists with the official builds). Every reading feature — PDF, EPUB,
MOBI/AZW, DjVu, FB2, CBZ/CBR, DOC/DOCX, RTF, OPDS, dictionaries, text-to-speech — is Librera's;
this fork adds to them. Current base: Librera Reader **10.3.10**. The code remains under the GNU GPL v3.0.

## Building

```bash
git clone -b custom https://github.com/ShiroiKuma0/shiroikuma-doksho.git && cd shiroikuma-doksho
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ANDROID_HOME=$HOME/android-sdk
shiroikuma/build-mupdf.sh            # native libraries (MuPDF & co.), arm64-v8a (needs the Android NDK)
./gradlew assembleDokshoRelease      # signing: your own keystore.properties
```
