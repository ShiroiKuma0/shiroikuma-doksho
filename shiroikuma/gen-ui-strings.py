#!/usr/bin/env python3
"""Writes app/src/doksho/res/values{,-ja}/strings_doksho_ui.xml from one table: (key, English, Japanese).
Japanese None = not prose to translate (a name, a glyph sample). Run from the repository root."""
from xml.sax.saxutils import escape

S = [
 ("#", "the page", None),
 ("doksho_ui_link", "白い熊 読書 UI", None),
 ("doksho_ui_app_settings", "App settings", "アプリの設定"),
 ("doksho_ui_app_settings_sum", "The Preferences tab of the main screen.", "メイン画面の「設定」タブを開きます。"),

 ("#", "top-level sections", None),
 ("doksho_ui_sec_language", "App language", "アプリの言語"),
 ("doksho_ui_sec_eximport", "Export / Import", "エクスポート / インポート"),
 ("doksho_ui_sec_foundation", "Foundation", "基本"),
 ("doksho_ui_sec_text", "Text", "文字"),
 ("doksho_ui_sec_buttons", "Buttons & boxes", "ボタンと枠"),
 ("doksho_ui_sec_bars", "Bars", "バー"),
 ("doksho_ui_sec_dialogs", "Dialogs", "ダイアログ"),
 ("doksho_ui_sec_switches", "Switches & marks", "スイッチと選択の印"),
 ("doksho_ui_sec_menus", "Menus", "メニュー"),
 ("doksho_ui_sec_reading", "Reading", "読書"),
 ("doksho_ui_sec_toasts", "Toasts", "短い通知"),
 ("doksho_ui_sec_page", "This page", "このページ"),
 ("doksho_ui_sec_about", "About", "このアプリについて"),
 ("doksho_ui_sec_maint", "Maintenance", "初期化"),

 ("#", "App language", None),
 ("doksho_ui_lang_row", "Language: %1$s", "言語: %1$s"),
 ("doksho_ui_lang_sum", "For this app only. It changes at once; the system's language stays as it is.", "このアプリだけの設定です。すぐに切り替わり、システムの言語は変わりません。"),
 ("doksho_ui_lang_system", "System default", "システムの既定"),

 ("#", "sub-headings", None),
 ("doksho_ui_sub_fields", "Text fields", "入力欄"),
 ("doksho_ui_sub_boxes", "Boxes", "枠"),
 ("doksho_ui_sub_ui_text", "Interface text", "画面の文字"),
 ("doksho_ui_sub_headings", "Page headings", "ページの見出し"),
 ("doksho_ui_sub_dlg_buttons", "Dialog buttons", "ダイアログのボタン"),
 ("doksho_ui_sub_dlg_shape", "Frame and corners", "枠線と角"),
 ("doksho_ui_sub_marks", "Check boxes, radio buttons and sliders", "チェックボックス・ラジオボタン・スライダー"),
 ("doksho_ui_sub_menu_icons", "Icons, by what the row does", "アイコン（項目のはたらき別）"),
 ("doksho_ui_sub_sec_icons", "Section icons of this page", "このページの区分アイコン"),

 ("#", "foundation", None),
 ("doksho_ui_skin", "白い熊 colours everywhere", "白い熊の配色をアプリ全体に使う"),
 ("doksho_ui_skin_desc", "Paint the whole app — library, settings, reader bars, dialogs, menus — in the colours, borders and fonts set on this page. Off: Librera's own look.",
  "ライブラリ、設定、読書画面のバー、ダイアログ、メニューなど、アプリ全体をこのページで決めた色・枠線・フォントで描きます。オフにすると Librera 本来の見た目になります。"),
 ("doksho_ui_c_bg", "Background", "背景"),
 ("doksho_ui_c_text", "Text", "文字"),
 ("doksho_ui_c_text2", "Dim gold (notes, explanations)", "暗い金色（注記・説明）"),
 ("doksho_ui_c_accent", "Accent", "強調色"),
 ("doksho_ui_c_warn", "Warning", "警告"),

 ("#", "text", None),
 ("doksho_ui_c_link", "Links and marks", "リンクと印"),
 ("doksho_ui_c_icon", "Icons", "アイコン"),
 ("doksho_ui_c_field_text", "Typed text", "入力した文字"),
 ("doksho_ui_c_field_hint", "Hint", "入力の手がかり"),
 ("doksho_ui_c_field_line", "Underline", "下線"),

 ("#", "buttons & boxes", None),
 ("doksho_ui_c_btn_text", "Button label", "ボタンの文字"),
 ("doksho_ui_c_btn_frame", "Button frame", "ボタンの枠"),
 ("doksho_ui_c_btn_main", "Main button frame", "主ボタンの枠"),
 ("doksho_ui_c_btn_delete", "Button that deletes", "削除するボタン"),
 ("doksho_ui_c_box_border", "Box frame", "枠の線"),
 ("doksho_ui_border_w", "Border width", "枠線の太さ"),
 ("doksho_ui_radius", "Corner roundness", "角の丸み"),

 ("#", "bars", None),
 ("doksho_ui_c_bar_bg", "Bar background", "バーの背景"),
 ("doksho_ui_c_bar_fg", "Bar text", "バーの文字"),
 ("doksho_ui_c_bar_icon", "Bar icons", "バーのアイコン"),
 ("doksho_ui_c_progress", "Reading progress line", "読書の進捗の線"),

 ("#", "dialogs", None),
 ("doksho_ui_c_dlg_bg", "Dialog background", "ダイアログの背景"),
 ("doksho_ui_c_dlg_text", "Dialog text", "ダイアログの文字"),
 ("doksho_ui_c_dlg_text2", "Dialog notes", "ダイアログの注記"),
 ("doksho_ui_c_dlg_border", "Dialog frame", "ダイアログの枠"),
 ("doksho_ui_c_dlg_icon", "Dialog icons", "ダイアログのアイコン"),
 ("doksho_ui_c_dlg_btn_text", "Button label", "ボタンの文字"),
 ("doksho_ui_c_dlg_btn_frame", "Button frame", "ボタンの枠"),
 ("doksho_ui_c_dlg_btn_main", "Main button frame", "主ボタンの枠"),

 ("#", "switches & marks", None),
 ("doksho_ui_c_switch_on", "Switch on", "スイッチ（オン）"),
 ("doksho_ui_c_switch_off", "Switch off", "スイッチ（オフ）"),
 ("doksho_ui_c_check", "Check boxes and radio buttons", "チェックボックスとラジオボタン"),
 ("doksho_ui_c_slider", "Sliders and progress bars", "スライダーと進捗バー"),

 ("#", "menus", None),
 ("doksho_ui_c_menu_text", "Row label", "項目の文字"),
 ("doksho_ui_c_menu_frame", "Row frame", "項目の枠"),
 ("doksho_ui_c_menu_divider", "Group divider", "グループの区切り線"),
 ("doksho_ui_c_role_view", "Icon: view, open, settings", "アイコン：表示・開く・設定"),
 ("doksho_ui_c_role_connect", "Icon: connect, load, synchronise", "アイコン：接続・読み込み・同期"),
 ("doksho_ui_c_role_message", "Icon: message, mark", "アイコン：メッセージ・印"),
 ("doksho_ui_c_role_contact", "Icon: person, profile", "アイコン：人・プロファイル"),
 ("doksho_ui_c_role_share", "Icon: copy, share, export", "アイコン：コピー・共有・エクスポート"),
 ("doksho_ui_c_role_block", "Icon: block, lock, close", "アイコン：ブロック・ロック・閉じる"),
 ("doksho_ui_c_role_delete", "Icon: delete, remove", "アイコン：削除・取り除く"),

 ("#", "toasts", None),
 ("doksho_ui_c_toast_bg", "Toast background", "通知の背景"),
 ("doksho_ui_c_toast_text", "Toast text", "通知の文字"),
 ("doksho_ui_c_toast_frame", "Toast frame", "通知の枠"),
 ("doksho_ui_toast_sample", "Show a sample", "見本を表示"),
 ("doksho_ui_toast_note", "The short notes this fork shows itself. Librera's own are drawn by the system.",
  "このフォーク自身が出す短い通知の色です。Librera 本来の通知はシステムが描きます。"),
 ("doksho_ui_toast_text", "This is how a toast looks.", "通知はこのように表示されます。"),

 ("#", "this page", None),
 ("doksho_ui_c_page_title", "Page title", "ページの題名"),
 ("doksho_ui_c_page_heading", "Headings", "見出し"),
 ("doksho_ui_c_page_label", "Row labels", "項目名"),
 ("doksho_ui_c_page_note", "Explanations", "説明"),
 ("doksho_ui_c_page_rule", "Left rule", "左の縦線"),
 ("doksho_ui_c_page_divider", "Section divider", "区分の区切り線"),
 ("doksho_ui_c_chip_frame", "Index chip frame", "索引チップの枠"),
 ("doksho_ui_c_chip_text", "Index chip label", "索引チップの文字"),
 ("doksho_ui_c_sec_base", "The base: the app and its settings", "土台：アプリとその設定"),
 ("doksho_ui_c_sec_controls", "Controls: what you operate", "操作するもの"),
 ("doksho_ui_c_sec_words", "Words, written and read", "言葉：書くもの・読むもの"),
 ("doksho_ui_c_sec_frame", "The frame and its boxes", "枠組みとその区画"),
 ("doksho_ui_c_sec_reach", "The app reaches out: asks, offers, hands over", "アプリからの働きかけ：尋ねる・示す・渡す"),
 ("doksho_ui_c_sec_warning", "Warning: resets, wipes, diagnostics", "警告：初期化・消去・診断"),
 ("doksho_ui_c_sec_flash", "A brief flash", "一瞬の知らせ"),
 ("doksho_ui_role_reset", "Back to the default", "既定の色に戻す"),

 ("#", "fonts", None),
 ("doksho_ui_font_family", "Font", "フォント"),
 ("doksho_ui_font_weight", "Weight", "太さ"),
 ("doksho_ui_font_size", "Size", "サイズ"),
 ("doksho_ui_font_head_size", "Size", "サイズ"),
 ("doksho_ui_head_sample", "Colours · 見出し", None),
 ("doksho_font_system", "System default", "システムの既定"),
 ("doksho_font_sample", "AaIiMmOoQqWw 012 白い熊読書 áÁčČďĎ", None),
 ("doksho_font_import", "Import font…", "フォントをインポート…"),
 ("doksho_font_import_row", "Import a font…", "フォントをインポート…"),
 ("doksho_font_import_desc", "A .ttf / .otf / .ttc from anywhere — copied into the app, then offered in every font picker.",
  "どこにある .ttf / .otf / .ttc でも取り込めます。アプリ内にコピーされ、すべてのフォント選択に並びます。"),
 ("doksho_font_imported", "Imported: %1$s", "インポートしました：%1$s"),
 ("doksho_font_import_fail_title", "Font import failed", "フォントをインポートできませんでした"),

 ("#", "previews", None),
 ("doksho_ui_preview", "Preview", "プレビュー"),
 ("doksho_ui_pv_title", "吾輩は猫である", None),
 ("doksho_ui_pv_secondary", "夏目漱石 · EPUB · 42 %", None),
 ("doksho_ui_pv_link", "Open book", "本を開く"),
 ("doksho_ui_pv_bar", "Library", "ライブラリ"),
 ("doksho_ui_pv_box", "A box", "枠"),
 ("doksho_ui_pv_pill", "A button", "ボタン"),
 ("doksho_ui_pv_dialog_title", "A dialog", "ダイアログ"),
 ("doksho_ui_pv_dialog_body", "Its text, its border, its corners.", "文字、枠線、角の見本です。"),

 ("#", "reading", None),
 ("doksho_ui_sub_page", "Page", "ページ"),
 ("doksho_ui_c_page_surround", "Around the page", "ページのまわり"),
 ("doksho_ui_c_sel_handle", "Selection handles", "選択範囲のつまみ"),
 ("doksho_ui_edge_paging", "Book mode: scroll to the page's edges", "ブックモード：ページの端までスクロール"),
 ("doksho_ui_edge_paging_desc", "The page never leaves the screen. Zoomed in, a sideways swipe pans the page instead of flipping; up / down scrolls it, and pulling on past its top or bottom edge turns to the previous / next page.",
  "ページが画面の外へ出ることはありません。拡大中は、横へのスワイプでページをめくらずに横へ動かし、上下のスワイプでスクロールします。上端や下端をさらに引くと、前のページ・次のページへ移ります。"),
 ("doksho_ui_scroll_edges", "Scroll mode: stop at the page's edges", "スクロールモード：ページの端で止める"),
 ("doksho_ui_scroll_edges_desc", "The pages roll by as one continuous film. Zoomed in, a sideways swipe pans only as far as the page's left / right edge; zoomed out, the page stays centred.",
  "ページがひと続きのフィルムのように流れます。拡大中は、横へのスワイプはページの左右の端までしか動きません。縮小中は、ページは中央に留まります。"),
 ("doksho_ui_sub_night", "Night mode", "夜間モード"),
 ("doksho_ui_c_night_text", "Night ink (what black print becomes)", "夜のインク（黒い文字の色）"),
 ("doksho_ui_c_night_bg", "Night paper (what white paper becomes)", "夜の紙（白い紙の色）"),
 ("doksho_ui_night_strength", "Duotone strength", "二色化の強さ"),
 ("doksho_ui_night_off", "off — Librera's own", "オフ（Librera 本来の表示）"),
 ("doksho_ui_night_sample", "吾輩は猫である Aa 123", None),

 ("#", "maintenance", None),
 ("doksho_ui_reset_order", "Reset section order", "区分の並び順を元に戻す"),
 ("doksho_ui_reset_order_desc", "Put the sections of this page back in their first order. A long-press on a chip above drags it to a new place.",
  "このページの区分を最初の順番に戻します。上のチップを長押しすると、好きな位置へ動かせます。"),
 ("doksho_ui_reset_colours", "Reset all colours", "すべての色を元に戻す"),
 ("doksho_ui_reset_colours_desc", "Every colour on this page back to its default. Borders, corners and fonts stay.",
  "このページのすべての色を既定に戻します。枠線、角、フォントはそのままです。"),
 ("doksho_ui_reset_colours_confirm", "Every colour set on this page goes back to its black-yellow default. Remembered colours are kept.",
  "このページで決めた色がすべて、黒と黄の既定に戻ります。記憶した色は残ります。"),
 ("doksho_ui_reset_colours_action", "Reset colours", "色を元に戻す"),
 ("doksho_ui_reset", "Reset to the house defaults", "すべてを既定に戻す"),
 ("doksho_ui_reset_desc", "Black ground, yellow ink and borders — every setting on this page.",
  "黒い背景に黄色の文字と枠線。このページのすべての設定を既定に戻します。"),
 ("doksho_ui_reset_confirm", "Every colour, border, corner and font on this page goes back to the black-yellow defaults. Imported fonts and remembered colours are kept.",
  "このページの色、枠線、角、フォントがすべて、黒と黄の既定に戻ります。インポートしたフォントと記憶した色は残ります。"),
 ("doksho_ui_reset_action", "Reset", "元に戻す"),

 ("#", "Export / Import", None),
 ("doksho_eim_entry", "Export / Import…", "エクスポート / インポート…"),
 ("doksho_eim_entry_desc", "Back up this page, the reading settings and the library to one .zip, and restore them.",
  "このページ、読書の設定、ライブラリを 1 つの .zip にバックアップし、そこから復元します。"),
 ("doksho_eim_dir", "Export directory", "エクスポート先のディレクトリ"),
 ("doksho_eim_dir_unset", "not set", "未設定"),
 ("doksho_eim_title", "Export / Import", "エクスポート / インポート"),
 ("doksho_eim_desc", "Tick what to carry, then export it as a single .zip — or import one and restore just those parts.",
  "含めるものに印を付けて、1 つの .zip としてエクスポートします。または .zip をインポートして、印を付けた部分だけを復元します。"),
 ("doksho_eim_dir_caption", "Export directory (tap to choose)", "エクスポート先のディレクトリ（タップして選択）"),
 ("doksho_eim_dir_unset_long", "Not set — tap to choose a directory", "未設定です。タップしてディレクトリを選んでください"),
 ("doksho_eim_warn_nodir", "No export directory set.", "エクスポート先のディレクトリが設定されていません。"),
 ("doksho_eim_warn_none", "No export in this directory yet.", "このディレクトリにはまだエクスポートがありません。"),
 ("doksho_eim_last_checking", "Last export: …", "前回のエクスポート：…"),
 ("doksho_eim_last_line", "Last export: %1$s", "前回のエクスポート：%1$s"),
 ("doksho_eim_select_all", "全選択", None),
 ("doksho_eim_cat_ui", "白い熊 読書 UI (colours · borders · fonts, with the imported fonts)", "白い熊 読書 UI（色・枠線・フォント、インポートしたフォントを含む）"),
 ("doksho_eim_cat_settings", "Settings (app · reading · dictionaries · text replacements)", "設定（アプリ・読書・辞書・文字の置き換え）"),
 ("doksho_eim_cat_library", "Library (bookmarks · progress · recent · favourites · tags · playlists)", "ライブラリ（ブックマーク・進捗・最近開いたファイル・お気に入り・タグ・プレイリスト）"),
 ("doksho_eim_export", "Export", "エクスポート"),
 ("doksho_eim_import", "Import", "インポート"),
 ("doksho_eim_cancel", "Cancel", "キャンセル"),
 ("doksho_eim_ok", "OK", "OK"),
 ("doksho_eim_none_selected", "No categories selected.", "何も選ばれていません。"),
 ("doksho_eim_export_done_title", "Export finished", "エクスポートが完了しました"),
 ("doksho_eim_export_done_body", "Written to:\\n%1$s\\n\\n%2$s · %3$d categories", "書き出し先：\\n%1$s\\n\\n%2$s · %3$d 項目"),
 ("doksho_eim_export_fail_title", "Export failed", "エクスポートできませんでした"),
 ("doksho_eim_export_fail", "Export failed: %1$s", "エクスポートできませんでした：%1$s"),
 ("doksho_eim_import_done_title", "Import finished", "インポートが完了しました"),
 ("doksho_eim_import_fail_title", "Import failed", "インポートできませんでした"),
 ("doksho_eim_import_fail", "Import failed: %1$s", "インポートできませんでした：%1$s"),
 ("doksho_eim_import_none", "Not a 白い熊 読書 backup.", "白い熊 読書のバックアップではありません。"),
 ("doksho_eim_import_nothing", "Nothing to restore.", "復元するものがありません。"),
 ("doksho_eim_ui_result", "%1$d settings, %2$d fonts", "設定 %1$d 件、フォント %2$d 個"),
 ("doksho_eim_files_result", "%1$d files, %2$d preferences", "ファイル %1$d 個、設定 %2$d 件"),
 ("doksho_eim_restart_hint", "Restart the app to apply everything restored.", "復元した内容をすべて反映するには、アプリを再起動してください。"),
 ("doksho_eim_restart_later", "Later", "後で"),
 ("doksho_eim_restart_now", "Restart now", "今すぐ再起動"),

 ("#", "保存復元 automation (sister-app contract v2)", None),
 ("doksho_auto_switch", "Automation export", "自動エクスポート"),
 ("doksho_auto_switch_desc", "Let sister apps (白い熊 応用管理 · 白い熊 自由作業盤) run this export headlessly and back the data up. On by default.",
  "姉妹アプリ（白い熊 応用管理 · 白い熊 自由作業盤）が、画面を開かずにこのエクスポートを実行してデータをバックアップできるようにします。既定でオンです。"),
 ("doksho_auto_require_token", "Use authorization token?", "認証トークンを使いますか？"),
 ("doksho_auto_require_token_desc", "Off: any sister app may drive the automation. On: a caller must also present the token below. Either way the data door checks the caller’s package name and signature.",
  "オフ：どの姉妹アプリからでも自動操作できます。オン：呼び出す側は下のトークンも示す必要があります。どちらの場合も、呼び出し元のパッケージ名と署名を確認します。"),
 ("doksho_auto_token", "Automation token", "自動操作のトークン"),
 ("doksho_auto_token_desc", "Tap to copy the full token · paste it into 自由作業盤「保存復元の設定」", "タップするとトークン全体をコピーします。自由作業盤の「保存復元の設定」に貼り付けてください。"),
 ("doksho_auto_token_copied", "Token copied to the clipboard.", "トークンをクリップボードにコピーしました。"),
 ("doksho_auto_regenerate", "Regenerate", "作り直す"),
 ("doksho_auto_token_regen_title", "Regenerate the token?", "トークンを作り直しますか？"),
 ("doksho_auto_token_regen_msg", "The old token stops working at once. Every copy already pasted into 白い熊 自由作業盤 must be updated.",
  "古いトークンはすぐに使えなくなります。白い熊 自由作業盤に貼り付けてあるものは、すべて更新が必要です。"),
 ("doksho_auto_token_regenerated", "New token generated — update the pasted copies.", "新しいトークンを作りました。貼り付けてあるものを更新してください。"),
 ("doksho_auto_notif_channel", "Automation data", "自動操作のデータ"),
 ("doksho_auto_notif_export", "Writing the backup…", "バックアップを書き出しています…"),
 ("doksho_auto_notif_import", "Restoring the backup…", "バックアップから復元しています…"),
 ("doksho_auto_notif_spooling", "Reading the backup…", "バックアップを読み込んでいます…"),
]

def esc(t):
    return escape(t).replace("'", "\\'")

def write(path, ja):
    out = ['<?xml version="1.0" encoding="utf-8"?>']
    if ja:
        out.append("<!-- shiroikuma-doksho: Japanese of the fork's own strings. Generated by shiroikuma/gen-ui-strings.py. -->")
        out.append('<resources xmlns:tools="http://schemas.android.com/tools" tools:ignore="MissingTranslation,ExtraTranslation">')
    else:
        out.append("<!-- shiroikuma-doksho: the 白い熊 読書 UI page, its Export / Import panel and the 保存復元 automation.")
        out.append("     English here, Japanese in values-ja; a string marked untranslatable is a name or a glyph sample. -->")
        out.append('<resources xmlns:tools="http://schemas.android.com/tools" tools:ignore="MissingTranslation">')
    for key, en, j in S:
        if key == "#":
            out.append("")
            out.append("    <!-- %s -->" % en)
        elif ja:
            if j is not None:
                out.append('    <string name="%s">%s</string>' % (key, esc(j)))
        else:
            out.append('    <string name="%s"%s>%s</string>' % (key, '' if j is not None else ' translatable="false"', esc(en)))
    out.append("</resources>")
    open(path, "w", encoding="utf-8").write("\n".join(out) + "\n")

write("app/src/doksho/res/values/strings_doksho_ui.xml", False)
write("app/src/doksho/res/values-ja/strings_doksho_ui.xml", True)
keys = [k for k, _, _ in S if k != "#"]
assert len(keys) == len(set(keys)), "duplicate key"
print(len(keys), "strings,", sum(1 for k, _, j in S if k != "#" and j is not None), "translated")
