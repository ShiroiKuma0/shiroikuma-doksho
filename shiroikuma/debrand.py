#!/usr/bin/env python3
"""Generate the 白い熊 読書 de-branding overrides for the `doksho` flavour.

1. Strings.
Every <string> in app/src/main/res/values*/strings*.xml whose value names Librera is re-emitted,
with the name replaced, into app/src/doksho/res/<same values dir>/strings_doksho.xml. Flavour
resources win over `main`, so upstream's 48 locale files stay untouched and a rebase never
conflicts on them. Re-run after every upstream sync (the upstream-new-version skill does); the
output is committed.

Kept as is: LibreraX (upstream's separate app — its mode is hidden in our build anyway), string
*names*, and words that merely contain the letters (Italian "libreria").

2. The licences page. app/src/main/assets/licenses.html opens with Librera's own header and
link; app/src/doksho/assets/licenses.html is the same page with our header on top, crediting
Librera Reader as the upstream (GPL-3.0) — the library list below stays upstream's, current.

Usage: python3 shiroikuma/debrand.py
"""
import glob
import os
import re
import shutil

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MAIN = os.path.join(ROOT, "app/src/main/res")
OUT = os.path.join(ROOT, "app/src/doksho/res")
NAME = "白い熊 読書"
OUT_FILE = "strings_doksho.xml"

# Our Japanese for reworded strings upstream has not translated (see main()).
JA_FILL = {
    "pro_pdf_description_ads_free": "広告なしの 白い熊 読書",
    "close_book_and_application": "白い熊 読書 を終了",
}

# A directory is a directory (白い熊, 2027-01-01): the tab, the library's directories, the choosers and what
# belongs to them, English and Japanese; since the same day the synchronisation too.
# key: (English, Japanese), None where upstream's wording is right already. These win over the de-branding below.
DIRECTORIES = {
    "folders": ("Directories", "ディレクトリ"),
    "folder": ("Directory", "ディレクトリ"),
    "scan_device_for_new_books": ("Directories to Scan", None),
    "library_folders": ("Library Directories", "ライブラリのディレクトリ"),
    "add_folder": ("Add directory", "ディレクトリを追加"),
    "add_resource": (None, "ストレージを追加"),
    "display_all_file_types_in_folders": (None, "すべての種類のファイルを表示する"),
    "search_in_the_subfolders": ("Include subdirectories", "サブディレクトリを含める"),
    "folder_with_fonts": (None, "フォントのディレクトリ"),
    "folder_for_downloaded_books": (None, "ダウンロードした本のディレクトリ"),
    "backup_folder": (None, "バックアップのディレクトリ"),
    "audio_books_folder": (None, "音声ファイルのディレクトリ"),
    "add_all_books_with_permission": (
        "Please allow the app to scan your Download directory to automatically add books to your library.",
        "本を自動的にライブラリに追加するため、ダウンロードのディレクトリを読み取ることを許可してください。"),
    "allow_access_to_see_files": (
        "Allow access to all files to see the books in this directory. Without it, only its directories are shown.",
        "このディレクトリの本を表示するには、すべてのファイルへのアクセスを許可してください。許可がないと、ディレクトリだけが表示されます。"),
    "regrant_folder_title": ("Allow access to the directory again", "ディレクトリへのアクセスを再度許可"),
    "regrant_folder_msg": (
        "The app can no longer read %1$s: Android forgets the directories you handed over when the app is "
        "reinstalled. Choose the directory again on the next screen.",
        "アプリは %1$s を読み取れなくなりました。アプリを再インストールすると、Android はディレクトリへのアクセス権を"
        "削除します。次の画面でもう一度ディレクトリを選択してください。"),
    "cd_return_to_the_parent_folder": ("Back to the root directory", "親ディレクトリに戻る"),
    "favorite_folders_and_books": ("Favorite Books and Directories", "お気に入りの本とディレクトリ"),
    "open_folder_as_a_book": (None, "画像を一冊の本として開く"),
    "delete_the_directory_all_the_files_in_the_directory_": (
        "Delete the directory with everything in it?", "ディレクトリを中身ごと削除しますか？"),
    "ignore_folder_scan_if_nomedia_file_exists": (
        "Ignore directories with .nomedia files", ".nomedia ファイルのあるディレクトリを無視する"),
    "record_files_count": ("Recordings in this directory: %1$d", "このディレクトリの録音: %1$d"),
    "create_folder": ("New Directory", "ディレクトリを作成"),
    "go_to_the_folder": ("Go to Directory", "ディレクトリに移動"),
    "folder_selected": ("Directory selected", "選択したディレクトリ"),
    "сreate_a_folder_with_the_name_of_the_book": (
        "Create a directory with the name of the book", "本の名前でディレクトリを作成する"),
    "folder_preview": ("Directory preview", "ディレクトリのプレビュー"),
    "current_folder": ("Current Directory", "現在のディレクトリ"),
    "search_error_msg1": (
        "Search was not complete. Please select a different directory or try again.",
        "検索が完了しませんでした。別のディレクトリを選択するか、もう一度お試しください。"),
    "remove_library_folder": (
        "Remove this directory from the library? The files in it will not be deleted.",
        "このディレクトリをライブラリから外しますか？中のファイルは削除されません。"),
    "cloud_sync_folder": ("Cloud sync directory", "クラウド同期のディレクトリ"),
    "synchronized_folder": ("Synced directory", "同期ディレクトリ"),
    "save_settings_in_librera_folder": (
        f"Keep settings and reading progress in the {NAME} directory.",
        f"設定と読書の進捗を {NAME} のディレクトリに保存します。"),
    "msg_sync": (
        f"Synchronize the [{NAME}] directory with other devices via Google Drive or third-party apps.",
        f"Google ドライブまたはサードパーティ製アプリを使って、[{NAME}] ディレクトリを他のデバイスと同期します。"),
}

STRING = re.compile(r'(<string\b[^>]*>)(.*?)(</string>)', re.S)
# "Librera" as a word (not "LibreraX"), plus the Arabic transliteration one locale uses.
BRAND = re.compile(r'Librera(?!X)|ليبريرا')


def main():
    for old in glob.glob(os.path.join(OUT, "values*", OUT_FILE)):
        os.remove(old)
    total = files = 0
    for src in sorted(glob.glob(os.path.join(MAIN, "values*", "strings*.xml"))):
        text = open(src, encoding="utf-8").read()
        lang = {"values": 0, "values-ja": 1}.get(os.path.basename(os.path.dirname(src)))
        out = []
        for m in STRING.finditer(text):
            head, value, tail = m.groups()
            if 'name="librerax' in head or not BRAND.search(value):
                continue
            key = re.search(r'name="([^"]+)"', head).group(1)
            if lang is not None and key in DIRECTORIES and DIRECTORIES[key][lang]:
                continue  # written from the table
            out.append(f"    {head}{BRAND.sub(NAME, value)}{tail}")
        if not out:
            continue
        values_dir = os.path.basename(os.path.dirname(src))
        dest_dir = os.path.join(OUT, values_dir)
        os.makedirs(dest_dir, exist_ok=True)
        dest = os.path.join(dest_dir, OUT_FILE)
        mode = "a" if os.path.exists(dest) else "w"
        with open(dest, mode, encoding="utf-8") as f:
            if mode == "w":
                f.write('<?xml version="1.0" encoding="utf-8"?>\n'
                        '<!-- Generated by shiroikuma/debrand.py from app/src/main/res — '
                        'do not edit. -->\n<resources>\n')
            f.write("\n".join(out) + "\n")
        total += len(out)
        files += 1
    # Japanese for the strings we reword that upstream's values-ja does not carry: without these the
    # Japanese locale would fall back to our English wording. Only keys still missing are added.
    ja = os.path.join(OUT, "values-ja", OUT_FILE)
    default = os.path.join(OUT, "values", OUT_FILE)
    if os.path.exists(ja) and os.path.exists(default):
        have = open(ja, encoding="utf-8").read()
        ours = open(default, encoding="utf-8").read()
        with open(ja, "a", encoding="utf-8") as f:
            for key, value in JA_FILL.items():
                if f'name="{key}"' in ours and f'name="{key}"' not in have:
                    f.write(f'    <string name="{key}">{value}</string>\n')
                    total += 1
    for i, values_dir in enumerate(("values", "values-ja")):
        theirs = open(os.path.join(MAIN, "values", "strings.xml"), encoding="utf-8").read()
        with open(os.path.join(OUT, values_dir, OUT_FILE), "a", encoding="utf-8") as f:
            for key, words in DIRECTORIES.items():
                if f'name="{key}"' not in theirs:
                    raise SystemExit(f"{key}: upstream has no such string any more — update DIRECTORIES")
                if words[i]:
                    f.write(f'    <string name="{key}">{words[i]}</string>\n')
                    total += 1
    for dest in glob.glob(os.path.join(OUT, "values*", OUT_FILE)):
        with open(dest, "a", encoding="utf-8") as f:
            f.write("</resources>\n")
    print(f">>> {total} strings in {files} source files → {OUT}/values*/{OUT_FILE}")


LICENSES_HEAD = re.compile(r'<h3>Librera Reader</h3>\s*<a href="https://librera\.mobi">https://librera\.mobi</a><br/>')
LICENSES_OURS = (
    '<h3>白い熊 読書</h3>\n'
    '<a href="https://github.com/ShiroiKuma0/shiroikuma-doksho">'
    'https://github.com/ShiroiKuma0/shiroikuma-doksho</a><br/>\n'
    'Based on <a href="https://github.com/foobnix/LibreraReader">Librera Reader</a> '
    '© Ivan Ivanenko, GPL-3.0.<br/>')


def licenses():
    src = os.path.join(ROOT, "app/src/main/assets/licenses.html")
    text = open(src, encoding="utf-8").read()
    new, n = LICENSES_HEAD.subn(LICENSES_OURS, text)
    if n != 1:
        raise SystemExit("licenses.html: upstream's header changed — update LICENSES_HEAD")
    dest = os.path.join(ROOT, "app/src/doksho/assets/licenses.html")
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    open(dest, "w", encoding="utf-8").write(new)
    print(f">>> {dest}")


if __name__ == "__main__":
    main()
    licenses()
