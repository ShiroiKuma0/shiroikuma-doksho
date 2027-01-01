package shiroikuma.doksho;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.format.DateFormat;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;

import com.foobnix.model.AppProfile;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.wrapper.UITab;
import com.foobnix.ui2.MainTabs2;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import shiroikuma.doksho.automation.AutomationAuth;
import shiroikuma.doksho.backup.ShiroikumaExport;

/**
 * 白い熊 読書 UI — the fork's settings page: every configurable item of the fork, grouped, black-
 * yellow, in the kxkb UI page's visual format (36 / 54 / 72 / 90 dp indents, 20 sp bold headings
 * underlined as wide as their text, a 1 px rule between top-level groups, tight rows). Opened by a
 * long-press on the Settings tab of the main screen.
 *
 * <p>Built in code, from {@link DokshoUi}; every change applies at once and the page repaints in
 * the new colours, so the page itself is the first preview. Each group also ends in its own live
 * preview.
 *
 * <p>The first section is Export / Import (the Kōjiki flow, via {@link ExportImportPanel}) with the
 * three 保存復元 automation rows of the sister-app contract.
 */
public class DokshoUiActivity extends Activity implements ExportImportPanel.Host {


    private static final int IND_HEAD = 36;
    private static final int IND_SUB = 54;
    private static final int IND_L1 = 72;
    private static final int IND_L2 = 90;

    private ScrollView scroll;
    /** Where the row builders add: the page itself, or the body of the section being built. */
    private LinearLayout page;
    /** The page itself (the scroll view's child). */
    private LinearLayout host;
    /** The summary line of the row built last, for rows whose summary is filled in later. */
    private TextView lastSummary;
    /** The icon of the section being built: rows that name none show it. */
    private int sectionIcon = R.drawable.glyphicons_137_cogwheel;
    private final Map<String, View> sectionHeads = new HashMap<>();
    private final Map<String, View> sectionBodies = new HashMap<>();
    private final Map<String, TextView> sectionChevrons = new HashMap<>();

    /** A top-level section: its key, heading, icon, and which of the seven section colours it takes. */
    private static final class Sec {
        final String key;
        final int title;
        final int icon;
        final DokshoTheme.Sec kind;

        Sec(String key, int title, int icon, DokshoTheme.Sec kind) {
            this.key = key;
            this.title = title;
            this.icon = icon;
            this.kind = kind;
        }
    }

    /**
     * The top-level sections in their default order — each folds, each has a chip in the index. Heading and
     * chip read icon and colour from here, so they cannot drift apart; in this order no two neighbours share
     * a colour, and rose is used once.
     */
    private static final Sec[] SECS = {
            new Sec("language", R.string.doksho_ui_sec_language, R.drawable.glyphicons_417_globe, DokshoTheme.Sec.WORDS),
            new Sec("eximport", R.string.doksho_ui_sec_eximport, R.drawable.glyphicons_487_exchange, DokshoTheme.Sec.REACH),
            new Sec("foundation", R.string.doksho_ui_sec_foundation, R.drawable.glyphicons_92_contrast, DokshoTheme.Sec.BASE),
            new Sec("text", R.string.doksho_ui_sec_text, R.drawable.glyphicons_101_text, DokshoTheme.Sec.WORDS),
            new Sec("buttons", R.string.doksho_ui_sec_buttons, R.drawable.glyphicons_298_circle_empty, DokshoTheme.Sec.CONTROLS),
            new Sec("bars", R.string.doksho_ui_sec_bars, R.drawable.glyphicons_696_header, DokshoTheme.Sec.FRAME),
            new Sec("dialogs", R.string.doksho_ui_sec_dialogs, R.drawable.glyphicons_151_square_edit, DokshoTheme.Sec.REACH),
            new Sec("switches", R.string.doksho_ui_sec_switches, R.drawable.glyphicons_194_circle_empty_check, DokshoTheme.Sec.CONTROLS),
            new Sec("menus", R.string.doksho_ui_sec_menus, R.drawable.glyphicons_600_menu, DokshoTheme.Sec.REACH),
            new Sec("filters", R.string.doksho_ui_sec_filters, R.drawable.doksho_fl_filter, DokshoTheme.Sec.CONTROLS),
            new Sec("reading", R.string.doksho_ui_sec_reading, R.drawable.glyphicons_589_book_open, DokshoTheme.Sec.BASE),
            new Sec("toasts", R.string.doksho_ui_sec_toasts, R.drawable.glyphicons_636_circle_info, DokshoTheme.Sec.FLASH),
            new Sec("page", R.string.doksho_ui_sec_page, R.drawable.glyphicons_137_cogwheel, DokshoTheme.Sec.BASE),
            new Sec("diag", R.string.doksho_ui_sec_diag, R.drawable.glyphicons_25_eye, DokshoTheme.Sec.WARNING),
            new Sec("about", R.string.doksho_ui_sec_about, R.drawable.glyphicons_417_globe, DokshoTheme.Sec.BASE),
            new Sec("maint", R.string.doksho_ui_sec_maint, R.drawable.glyphicons_82_refresh, DokshoTheme.Sec.WARNING),
    };
    private static final String[] SECTIONS = new String[SECS.length];

    /** A colour role's label on this page. */
    private static final Map<String, Integer> ROLE_TITLES = new HashMap<>();
    /** What a role paints, under its label, where the label alone does not say it. */
    private static final Map<String, Integer> ROLE_NOTES = new HashMap<>();

    static {
        for (int i = 0; i < SECS.length; i++) SECTIONS[i] = SECS[i].key;
        Object[][] t = {
                {DokshoUi.C_BG, R.string.doksho_ui_c_bg}, {DokshoUi.C_TEXT, R.string.doksho_ui_c_text},
                {DokshoUi.C_TEXT2, R.string.doksho_ui_c_text2}, {DokshoUi.C_ACCENT, R.string.doksho_ui_c_accent},
                {DokshoUi.C_WARN, R.string.doksho_ui_c_warn},
                {DokshoUi.C_LINK, R.string.doksho_ui_c_link}, {DokshoUi.C_ICON, R.string.doksho_ui_c_icon},
                {DokshoUi.C_FIELD_TEXT, R.string.doksho_ui_c_field_text}, {DokshoUi.C_FIELD_HINT, R.string.doksho_ui_c_field_hint},
                {DokshoUi.C_FIELD_LINE, R.string.doksho_ui_c_field_line},
                {DokshoUi.C_BTN_TEXT, R.string.doksho_ui_c_btn_text}, {DokshoUi.C_BTN_FRAME, R.string.doksho_ui_c_btn_frame},
                {DokshoUi.C_BTN_MAIN, R.string.doksho_ui_c_btn_main}, {DokshoUi.C_BTN_DELETE, R.string.doksho_ui_c_btn_delete},
                {DokshoUi.C_BOX_BORDER, R.string.doksho_ui_c_box_border},
                {DokshoUi.C_BAR_BG, R.string.doksho_ui_c_bar_bg}, {DokshoUi.C_BAR_FG, R.string.doksho_ui_c_bar_fg},
                {DokshoUi.C_BAR_ICON, R.string.doksho_ui_c_bar_icon}, {DokshoUi.C_PROGRESS, R.string.doksho_ui_c_progress},
                {DokshoUi.C_DLG_BG, R.string.doksho_ui_c_dlg_bg}, {DokshoUi.C_DLG_TEXT, R.string.doksho_ui_c_dlg_text},
                {DokshoUi.C_DLG_TEXT2, R.string.doksho_ui_c_dlg_text2}, {DokshoUi.C_DLG_BORDER, R.string.doksho_ui_c_dlg_border},
                {DokshoUi.C_DLG_ICON, R.string.doksho_ui_c_dlg_icon}, {DokshoUi.C_DLG_BTN_TEXT, R.string.doksho_ui_c_dlg_btn_text},
                {DokshoUi.C_DLG_BTN_FRAME, R.string.doksho_ui_c_dlg_btn_frame}, {DokshoUi.C_DLG_BTN_MAIN, R.string.doksho_ui_c_dlg_btn_main},
                {DokshoUi.C_SWITCH_ON, R.string.doksho_ui_c_switch_on}, {DokshoUi.C_SWITCH_OFF, R.string.doksho_ui_c_switch_off},
                {DokshoUi.C_CHECK, R.string.doksho_ui_c_check}, {DokshoUi.C_SLIDER, R.string.doksho_ui_c_slider},
                {DokshoUi.C_MENU_TEXT, R.string.doksho_ui_c_menu_text}, {DokshoUi.C_MENU_FRAME, R.string.doksho_ui_c_menu_frame},
                {DokshoUi.C_MENU_DIVIDER, R.string.doksho_ui_c_menu_divider},
                {DokshoUi.C_ROLE_VIEW, R.string.doksho_ui_c_role_view}, {DokshoUi.C_ROLE_CONNECT, R.string.doksho_ui_c_role_connect},
                {DokshoUi.C_ROLE_MESSAGE, R.string.doksho_ui_c_role_message}, {DokshoUi.C_ROLE_CONTACT, R.string.doksho_ui_c_role_contact},
                {DokshoUi.C_ROLE_SHARE, R.string.doksho_ui_c_role_share}, {DokshoUi.C_ROLE_BLOCK, R.string.doksho_ui_c_role_block},
                {DokshoUi.C_ROLE_DELETE, R.string.doksho_ui_c_role_delete},
                {DokshoUi.C_TOAST_BG, R.string.doksho_ui_c_toast_bg}, {DokshoUi.C_TOAST_TEXT, R.string.doksho_ui_c_toast_text},
                {DokshoUi.C_TOAST_FRAME, R.string.doksho_ui_c_toast_frame},
                {DokshoUi.C_PAGE_TITLE, R.string.doksho_ui_c_page_title}, {DokshoUi.C_PAGE_HEADING, R.string.doksho_ui_c_page_heading},
                {DokshoUi.C_PAGE_LABEL, R.string.doksho_ui_c_page_label}, {DokshoUi.C_PAGE_NOTE, R.string.doksho_ui_c_page_note},
                {DokshoUi.C_PAGE_RULE, R.string.doksho_ui_c_page_rule}, {DokshoUi.C_PAGE_DIVIDER, R.string.doksho_ui_c_page_divider},
                {DokshoUi.C_CHIP_FRAME, R.string.doksho_ui_c_chip_frame}, {DokshoUi.C_CHIP_TEXT, R.string.doksho_ui_c_chip_text},
                {DokshoUi.C_SEC_BASE, R.string.doksho_ui_c_sec_base}, {DokshoUi.C_SEC_CONTROLS, R.string.doksho_ui_c_sec_controls},
                {DokshoUi.C_SEC_WORDS, R.string.doksho_ui_c_sec_words}, {DokshoUi.C_SEC_FRAME, R.string.doksho_ui_c_sec_frame},
                {DokshoUi.C_SEC_REACH, R.string.doksho_ui_c_sec_reach}, {DokshoUi.C_SEC_WARNING, R.string.doksho_ui_c_sec_warning},
                {DokshoUi.C_SEC_FLASH, R.string.doksho_ui_c_sec_flash},
                {DokshoUi.C_PAGE_SURROUND, R.string.doksho_ui_c_page_surround}, {DokshoUi.C_SEL_HANDLE, R.string.doksho_ui_c_sel_handle},
                {DokshoUi.C_NIGHT_TEXT, R.string.doksho_ui_c_night_text}, {DokshoUi.C_NIGHT_BG, R.string.doksho_ui_c_night_bg},
                {DokshoUi.C_FL_FIELD_FRAME, R.string.doksho_fl_c_field_frame}, {DokshoUi.C_FL_FIELD_TEXT, R.string.doksho_fl_c_field_text},
                {DokshoUi.C_FL_FIELD_HINT, R.string.doksho_fl_c_field_hint}, {DokshoUi.C_FL_COUNT_FOUND, R.string.doksho_fl_c_count_found},
                {DokshoUi.C_FL_COUNT_TOTAL, R.string.doksho_fl_c_count_total}, {DokshoUi.C_FL_CLEAR_ALL, R.string.doksho_fl_c_clear_all},
                {DokshoUi.C_FL_BASE, R.string.doksho_fl_c_base}, {DokshoUi.C_FL_BADGE_GROUND, R.string.doksho_fl_c_badge_ground},
                {DokshoUi.C_FL_BADGE_TEXT, R.string.doksho_fl_c_badge_text}, {DokshoUi.C_FL_PANEL_FRAME, R.string.doksho_fl_c_panel_frame},
                {DokshoUi.C_FL_PANEL_GROUND, R.string.doksho_fl_c_panel_ground}, {DokshoUi.C_FL_HELP, R.string.doksho_fl_c_help},
                {DokshoUi.C_FL_DROP_MARK, R.string.doksho_fl_c_drop_mark}, {DokshoUi.C_FL_GREEN, R.string.doksho_fl_c_green},
                {DokshoUi.C_FL_RED, R.string.doksho_fl_c_red}, {DokshoUi.C_FL_ORANGE, R.string.doksho_fl_c_orange},
                {DokshoUi.C_FL_BLUE, R.string.doksho_fl_c_blue}, {DokshoUi.C_FL_LIGHT_BLUE, R.string.doksho_fl_c_light_blue},
                {DokshoUi.C_FL_ROSE, R.string.doksho_fl_c_rose}, {DokshoUi.C_FL_VIOLET, R.string.doksho_fl_c_violet},
                {DokshoUi.C_FD_SAVE, R.string.doksho_ui_c_fd_save},
                {DokshoUi.C_FD_DIRECTORY, R.string.doksho_ui_c_fd_directory},
                {DokshoUi.C_FD_OPEN, R.string.doksho_ui_c_fd_open},
                {DokshoUi.C_FD_NAME, R.string.doksho_ui_c_fd_name},
                {DokshoUi.C_FD_TOOL, R.string.doksho_ui_c_fd_tool},
                {DokshoUi.C_FD_STAND_BACK, R.string.doksho_ui_c_fd_stand_back},
                {DokshoUi.C_FD_MARK, R.string.doksho_ui_c_fd_mark},
                {DokshoUi.C_FD_ROW_LINE, R.string.doksho_ui_c_fd_row_line},
                {DokshoUi.C_FD_GRIP, R.string.doksho_ui_c_fd_grip},
                {DokshoUi.C_FD_TAGS, R.string.doksho_ui_c_fd_tags},
                {DokshoUi.C_FD_SIGN_NAME, R.string.doksho_ui_c_fd_sign_name},
                {DokshoUi.C_FD_SIGN_REGEX, R.string.doksho_ui_c_fd_sign_regex},
                {DokshoUi.C_FD_HELP, R.string.doksho_ui_c_fd_help},
                {DokshoUi.C_SH_FRAME, R.string.doksho_ui_c_sh_frame},
                {DokshoUi.C_SH_NAME, R.string.doksho_ui_c_sh_name},
                {DokshoUi.C_SH_ADD, R.string.doksho_ui_c_sh_add},
                {DokshoUi.C_SH_COUNT, R.string.doksho_ui_c_sh_count},
                {DokshoUi.C_SH_COUNT_GROUND, R.string.doksho_ui_c_sh_count_ground},
                {DokshoUi.C_SH_GRIP, R.string.doksho_ui_c_sh_grip},
                {DokshoUi.C_SH_TILE, R.string.doksho_ui_c_sh_tile},
                {DokshoUi.C_SH_CHOSEN, R.string.doksho_ui_c_sh_chosen},
                {DokshoUi.C_SH_CAUTION, R.string.doksho_ui_c_sh_caution},
        };
        for (Object[] row : t) ROLE_TITLES.put((String) row[0], (Integer) row[1]);
        Object[][] n = {
                {DokshoUi.C_FD_SAVE, R.string.doksho_ui_n_fd_save},
                {DokshoUi.C_FD_DIRECTORY, R.string.doksho_ui_n_fd_directory},
                {DokshoUi.C_FD_OPEN, R.string.doksho_ui_n_fd_open},
                {DokshoUi.C_FD_NAME, R.string.doksho_ui_n_fd_name},
                {DokshoUi.C_FD_TOOL, R.string.doksho_ui_n_fd_tool},
                {DokshoUi.C_FD_STAND_BACK, R.string.doksho_ui_n_fd_stand_back},
                {DokshoUi.C_FD_MARK, R.string.doksho_ui_n_fd_mark},
                {DokshoUi.C_FD_ROW_LINE, R.string.doksho_ui_n_fd_row_line},
                {DokshoUi.C_FD_GRIP, R.string.doksho_ui_n_fd_grip},
                {DokshoUi.C_FD_TAGS, R.string.doksho_ui_n_fd_tags},
                {DokshoUi.C_FD_SIGN_NAME, R.string.doksho_ui_n_fd_sign_name},
                {DokshoUi.C_FD_SIGN_REGEX, R.string.doksho_ui_n_fd_sign_regex},
                {DokshoUi.C_FD_HELP, R.string.doksho_ui_n_fd_help},
                {DokshoUi.C_SH_FRAME, R.string.doksho_ui_n_sh_frame},
                {DokshoUi.C_SH_NAME, R.string.doksho_ui_n_sh_name},
                {DokshoUi.C_SH_ADD, R.string.doksho_ui_n_sh_add},
                {DokshoUi.C_SH_COUNT, R.string.doksho_ui_n_sh_count},
                {DokshoUi.C_SH_COUNT_GROUND, R.string.doksho_ui_n_sh_count_ground},
                {DokshoUi.C_SH_GRIP, R.string.doksho_ui_n_sh_grip},
                {DokshoUi.C_SH_TILE, R.string.doksho_ui_n_sh_tile},
                {DokshoUi.C_SH_CHOSEN, R.string.doksho_ui_n_sh_chosen},
                {DokshoUi.C_SH_CAUTION, R.string.doksho_ui_n_sh_caution},
        };
        for (Object[] row : n) ROLE_NOTES.put((String) row[0], (Integer) row[1]);
    }

    private static Sec sec(String key) {
        for (Sec x : SECS) {
            if (x.key.equals(key)) return x;
        }
        return SECS[SECS.length - 1];
    }
    private ExportImportPanel panel;
    /** Something Librera paints at creation changed: the main screen is recreated on leaving. */
    private boolean libreraDirty;
    /** The font slot an import is for (family key), so the imported font is chosen right away. */
    private String pendingFontKey;

    /** Opened from the main screen (its Preferences tab is one Back away) rather than from a reader. */
    private static final String EXTRA_FROM_MAIN = "doksho_from_main";

    public static void open(@NonNull Context context) {
        Intent i = new Intent(context, DokshoUiActivity.class);
        if (!(context instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.putExtra(EXTRA_FROM_MAIN, context instanceof MainTabs2);
        context.startActivity(i);
    }

    /** The "白い熊 読書 UI" link as the first row of {@code parent} (the Preferences page / sidebar). */
    public static void addLink(@Nullable ViewGroup parent) {
        if (parent == null) return;
        Context c = parent.getContext();
        float d = c.getResources().getDisplayMetrics().density;
        // something to press: the main pill of its place, hugging its label, with a › — it opens a screen
        TextView link = new TextView(c);
        link.setText(c.getString(R.string.doksho_ui_link) + "  \u203A");
        link.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        link.setTypeface(link.getTypeface(), android.graphics.Typeface.BOLD);
        link.setTextColor(DokshoUi.i(DokshoUi.C_BTN_TEXT));
        link.setGravity(Gravity.CENTER_VERTICAL);
        link.setPadding((int) (14 * d), (int) (9 * d), (int) (16 * d), (int) (9 * d));
        link.setBackground(DokshoTheme.pill(c, DokshoUi.i(DokshoUi.C_BTN_MAIN), true));
        int size = DokshoTheme.labelIconSize(link);
        link.setCompoundDrawablePadding(size / 2);
        link.setCompoundDrawablesRelative(DokshoTheme.tinted(c, R.drawable.glyphicons_137_cogwheel,
                DokshoUi.i(DokshoUi.C_ROLE_VIEW), size), null, null, null);
        link.setTag(DokshoViews.NO_SKIN);
        link.setOnClickListener(v -> open(v.getContext()));
        android.widget.FrameLayout holder = new android.widget.FrameLayout(c);
        holder.setPadding((int) (12 * d), (int) (8 * d), (int) (12 * d), (int) (8 * d));
        holder.addView(link, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(holder, 0, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(DokshoLanguage.wrap(base)); // the page in the app's language
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DokshoUi.init(this);
        scroll = new ScrollView(this);
        scroll.setTag(DokshoViews.NO_SKIN);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setTag(DokshoViews.NO_SKIN);
        page.setPadding(0, 0, 0, dp(32));
        host = page;
        scroll.addView(page, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
        panel = new ExportImportPanel(this, this);
        rebuild();
    }

    @Override
    protected void onResume() {
        super.onResume();
        rebuild(); // the export status is re-queried on every open
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isFinishing()) DokshoDiag.cleanupLater(this);
    }

    @Override
    public void finish() {
        if (libreraDirty) {
            AppProfile.save(this);
            Intent main = new Intent(this, MainTabs2.class);
            main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(main);
        }
        super.finish();
    }

    // ---------------------------------------------------------------------------------------------
    // colours of the page itself
    // ---------------------------------------------------------------------------------------------

    private int bg() {
        return DokshoUi.i(DokshoUi.C_BG);
    }

    /** The labels of this page. */
    private int ink() {
        return DokshoUi.i(DokshoUi.C_PAGE_LABEL);
    }

    /** The explanations of this page. */
    private int ink2() {
        return DokshoUi.i(DokshoUi.C_PAGE_NOTE);
    }

    private int heading() {
        return DokshoUi.i(DokshoUi.C_PAGE_HEADING);
    }

    private int accent() {
        return DokshoUi.i(DokshoUi.C_ACCENT);
    }

    private int dp(float v) {
        return DokshoViews.dp(this, v);
    }

    // ---------------------------------------------------------------------------------------------
    // the page
    // ---------------------------------------------------------------------------------------------

    private void rebuild() {
        final int y = scroll.getScrollY();
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(bg()));
            w.setStatusBarColor(bg());
            w.setNavigationBarColor(bg());
        }
        scroll.setBackgroundColor(bg());
        page = host;
        page.removeAllViews();
        sectionHeads.clear();
        sectionBodies.clear();
        sectionChevrons.clear();

        TextView title = body(Doksho.NAME + " UI", DokshoUi.i(DokshoUi.HEAD_FONT_SIZE) + 4, DokshoUi.i(DokshoUi.C_PAGE_TITLE), true, true);
        title.setPadding(dp(IND_HEAD), dp(14), dp(16), dp(4));
        page.addView(title);
        actionRow(IND_HEAD, R.drawable.glyphicons_137_cogwheel, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_ui_app_settings), getString(R.string.doksho_ui_app_settings_sum),
                true, true, v -> openAppSettings());

        List<String> order = sectionOrder();
        List<DokshoSectionIndex.Item> chips = new ArrayList<>();
        for (String key : order) {
            Sec x = sec(key);
            chips.add(new DokshoSectionIndex.Item(key, getString(x.title), x.icon, x.kind.color()));
        }
        View index = DokshoSectionIndex.build(this, chips, DokshoUi.i(DokshoUi.C_CHIP_FRAME),
                DokshoUi.i(DokshoUi.C_CHIP_TEXT), new DokshoSectionIndex.Listener() {
            @Override
            public void onJump(@NonNull String key) {
                jumpTo(key);
            }

            @Override
            public void onReordered(@NonNull List<String> newOrder) {
                DokshoUi.set(DokshoUi.PAGE_ORDER, android.text.TextUtils.join(",", newOrder));
                rebuild();
            }
        });
        index.setPadding(dp(IND_HEAD), dp(4), dp(16), dp(8));
        page.addView(index);

        Set<String> open = openSections();
        for (int i = 0; i < order.size(); i++) {
            String key = order.get(i);
            LinearLayout body = new LinearLayout(this);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setTag(DokshoViews.NO_SKIN);
            sectionHeader(key, i == 0, body, open.contains(key));
            host.addView(body);
            body.setVisibility(open.contains(key) ? View.VISIBLE : View.GONE);
            sectionBodies.put(key, body);
            page = body;
            sectionIcon = sectionIconOf(key);
            buildSection(key);
            page = host;
        }

        scroll.post(() -> scroll.scrollTo(0, y));
    }

    // ---- sections: order, folding, index ---------------------------------------------------------

    private List<String> sectionOrder() {
        List<String> known = Arrays.asList(SECTIONS);
        List<String> out = new ArrayList<>();
        String stored = DokshoUi.s(DokshoUi.PAGE_ORDER);
        // "App language" is first also in an order stored before the section existed: nothing dragged it yet
        if (!stored.isEmpty() && !Arrays.asList(stored.split(",")).contains("language")) out.add("language");
        for (String k : stored.split(",")) {
            if (known.contains(k) && !out.contains(k)) out.add(k);
        }
        for (String k : SECTIONS) {
            if (!out.contains(k)) out.add(k);
        }
        return out;
    }

    /** The sections left open; every section starts folded. */
    private Set<String> openSections() {
        Set<String> out = new LinkedHashSet<>();
        for (String k : DokshoUi.s(DokshoUi.PAGE_OPEN).split(",")) {
            if (!k.isEmpty()) out.add(k);
        }
        return out;
    }

    private void setOpen(String key, boolean open) {
        Set<String> s = openSections();
        if (open) s.add(key);
        else s.remove(key);
        DokshoUi.set(DokshoUi.PAGE_OPEN, android.text.TextUtils.join(",", s));
    }

    private void showOpen(String key, boolean open) {
        View body = sectionBodies.get(key);
        if (body != null) body.setVisibility(open ? View.VISIBLE : View.GONE);
        TextView chev = sectionChevrons.get(key);
        if (chev != null) chev.setRotation(open ? 90 : 0);
    }

    /** A chip's tap: unfold the section and scroll to its heading. */
    private void jumpTo(String key) {
        setOpen(key, true);
        showOpen(key, true);
        final View head = sectionHeads.get(key);
        if (head != null) scroll.post(() -> scroll.smoothScrollTo(0, head.getTop()));
    }

    private int sectionTitle(String key) {
        return sec(key).title;
    }

    private int sectionIconOf(String key) {
        return sec(key).icon;
    }

    private void buildSection(String key) {
        switch (key) {
            case "language": sectionLanguage(); break;
            case "eximport": sectionExportImport(); break;
            case "foundation": sectionFoundation(); break;
            case "text": sectionText(); break;
            case "buttons": sectionButtons(); break;
            case "bars": sectionBars(); break;
            case "dialogs": sectionDialogs(); break;
            case "switches": sectionSwitches(); break;
            case "menus": sectionMenus(); break;
            case "filters": sectionFilters(); break;
            case "reading": sectionReading(); break;
            case "toasts": sectionToasts(); break;
            case "page": sectionPage(); break;
            case "diag": sectionDiagnostics(); break;
            case "maint": sectionMaintenance(); break;
            default: sectionAbout(); break;
        }
    }

    /**
     * Librera's own preferences: the main screen's Preferences tab. From the main screen it is brought back
     * and switched to that tab; from a reader a main screen opens over it, so Back returns to the book
     * (bringing the existing one back would clear the reader off the stack, unsaved edits and all).
     */
    private void openAppSettings() {
        int tab = UITab.getCurrentTabIndex(UITab.PrefFragment);
        if (getIntent().getBooleanExtra(EXTRA_FROM_MAIN, false)) {
            MainTabs2.startActivity(this, tab);
            finish();
            return;
        }
        Intent i = new Intent(this, MainTabs2.class);
        i.putExtra(MainTabs2.EXTRA_SHOW_TABS, true); // no "open the last book"
        i.putExtra(MainTabs2.EXTRA_PAGE_NUMBER, tab);
        startActivity(i);
    }

    // ---- 0. App language ------------------------------------------------------------------------

    /** The app's language: one row that opens the picker. Librera's own setting, so its Preferences button shows the same. */
    private void sectionLanguage() {
        actionRow(IND_L1, R.drawable.glyphicons_417_globe, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_ui_lang_row, DokshoLanguage.currentLabel(this)),
                getString(R.string.doksho_ui_lang_sum), true, true,
                v -> DokshoLanguage.show(this, () -> {
                    libreraDirty = true; // the main screen is rebuilt in the new language on leaving
                    recreate();
                }));
    }

    // ---- 1. Export / Import ----------------------------------------------------------------------

    private void sectionExportImport() {
        View row = actionRow(IND_L1, R.drawable.glyphicons_487_exchange, DokshoTheme.Role.SHARE,
                getString(R.string.doksho_eim_entry), eximportSummary(null), true, true,
                v -> panel.show());
        actionRow(IND_L1, R.drawable.glyphicons_66_tag, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_tags_row), DokshoFileDialog.tagListSummary(this), false, true,
                v -> DokshoFileDialog.pickTagList(this, this::rebuild));
        if (ShiroikumaExport.exportDir(this) != null) {
            // The last-export lookup lists the directory: off the main thread, filled in when known.
            final TextView summary = lastSummary;
            final Context app = getApplicationContext();
            new Thread(() -> {
                final DocumentFile newest = ShiroikumaExport.newestExport(app);
                runOnUiThread(() -> {
                    if (!isFinishing() && summary.isAttachedToWindow()) summary.setText(eximportSummary(newest == null ? NONE : newest));
                });
            }, "doksho-ui-status").start();
        }

        final Context ctx = this;
        Switch enabled = toggle(AutomationAuth.isEnabled(ctx), on -> AutomationAuth.setEnabled(ctx, on));
        itemRow(IND_L1, R.drawable.glyphicons_761_sync, DokshoTheme.Role.SHARE, getString(R.string.doksho_auto_switch),
                getString(R.string.doksho_auto_switch_desc), true, enabled, v -> enabled.toggle());

        Switch require = toggle(AutomationAuth.isTokenRequired(ctx), on -> {
            AutomationAuth.setTokenRequired(ctx, on);
            rebuild();
        });
        itemRow(IND_L1, R.drawable.glyphicons_217_lock, DokshoTheme.Role.BLOCK,
                getString(R.string.doksho_auto_require_token), getString(R.string.doksho_auto_require_token_desc), true,
                require, v -> require.toggle());

        if (AutomationAuth.isTokenRequired(ctx)) {
            View regen = DokshoViews.pill(this, getString(R.string.doksho_auto_regenerate), v ->
                    DokshoViews.showConfirm(this, getString(R.string.doksho_auto_token_regen_title),
                            getString(R.string.doksho_auto_token_regen_msg), getString(R.string.doksho_auto_regenerate),
                            () -> {
                                AutomationAuth.regenerateToken(ctx);
                                DokshoViews.toast(ctx, getString(R.string.doksho_auto_token_regenerated));
                                rebuild();
                            }));
            itemRow(IND_L2, R.drawable.glyphicons_614_copy, DokshoTheme.Role.SHARE, getString(R.string.doksho_auto_token),
                    AutomationAuth.abbreviate(AutomationAuth.token(ctx)) + "\n" + getString(R.string.doksho_auto_token_desc),
                    true, regen, v -> {
                        ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cb != null) {
                            cb.setPrimaryClip(ClipData.newPlainText("automation_token", AutomationAuth.token(ctx)));
                            DokshoViews.toast(ctx, getString(R.string.doksho_auto_token_copied));
                        }
                    });
        }
    }

    /** Marker for "looked, found nothing" (null = not looked yet). */
    private static final Object NONE = new Object();

    /**
     * Directory in yellow once set, "not set" in red; then the last export — red when there is
     * none. {@code newest} is null while the lookup is still running.
     */
    private CharSequence eximportSummary(@Nullable Object newest) {
        SpannableStringBuilder sb = new SpannableStringBuilder(getString(R.string.doksho_eim_entry_desc));
        sb.append('\n');
        String dir = ShiroikumaExport.dirLabel(this);
        int start = sb.length();
        sb.append(getString(R.string.doksho_eim_dir)).append(": ")
                .append(dir != null ? dir : getString(R.string.doksho_eim_dir_unset));
        sb.setSpan(new ForegroundColorSpan(dir != null ? ink() : DokshoUi.i(DokshoUi.C_WARN)), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.append('\n');
        start = sb.length();
        boolean warn;
        if (dir == null) {
            sb.append(getString(R.string.doksho_eim_warn_nodir));
            warn = true;
        } else if (newest == null) {
            sb.append(getString(R.string.doksho_eim_last_checking));
            warn = false;
        } else if (!(newest instanceof DocumentFile)) {
            sb.append(getString(R.string.doksho_eim_warn_none));
            warn = true;
        } else {
            DocumentFile f = (DocumentFile) newest;
            long ts = f.lastModified();
            sb.append(getString(R.string.doksho_eim_last_line, DateFormat.getDateFormat(this).format(ts) + " "
                    + DateFormat.getTimeFormat(this).format(ts) + " · " + ShiroikumaExport.humanSize(f.length())));
            warn = false;
        }
        sb.setSpan(new ForegroundColorSpan(warn ? DokshoUi.i(DokshoUi.C_WARN) : ink()), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    // ---- Foundation ---------------------------------------------------------------------------------

    private void sectionFoundation() {
        Switch skin = toggle(DokshoUi.skin(), on -> {
            DokshoUi.set(DokshoUi.SKIN, on);
            DokshoSkin.applyToLibrera();
            libreraDirty = true;
            rebuild();
        });
        itemRow(IND_L1, R.drawable.glyphicons_92_contrast, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_skin),
                getString(R.string.doksho_ui_skin_desc), true, skin, v -> skin.toggle());
        roles(DokshoUi.C_BG, DokshoUi.C_TEXT, DokshoUi.C_TEXT2, DokshoUi.C_ACCENT, DokshoUi.C_WARN);
        preview(generalPreview());
    }

    // ---- Text ---------------------------------------------------------------------------------------

    private void sectionText() {
        roles(DokshoUi.C_LINK, DokshoUi.C_ICON);

        sub(getString(R.string.doksho_ui_sub_fields));
        roles(DokshoUi.C_FIELD_TEXT, DokshoUi.C_FIELD_HINT, DokshoUi.C_FIELD_LINE);

        sub(getString(R.string.doksho_ui_sub_ui_text));
        final TextView[] uiPv = new TextView[1];
        fontRow(DokshoUi.FONT_FAMILY, DokshoUi.FONT_WEIGHT);
        slider(R.string.doksho_ui_font_weight, DokshoUi.FONT_WEIGHT, 100, 900, 100, String::valueOf,
                () -> styleUiSample(uiPv[0]));
        slider(R.string.doksho_ui_font_size, DokshoUi.FONT_SCALE, 70, 160, 5, v -> v + " %",
                () -> styleUiSample(uiPv[0]));
        uiPv[0] = sample();
        styleUiSample(uiPv[0]);
        preview(uiPv[0]);

        actionRow(IND_L1, R.drawable.glyphicons_399_import, DokshoTheme.Role.SHARE,
                getString(R.string.doksho_font_import_row), getString(R.string.doksho_font_import_desc), false, true,
                v -> importFont(null));
    }

    // ---- Buttons & boxes ----------------------------------------------------------------------------

    private void sectionButtons() {
        roles(DokshoUi.C_BTN_TEXT, DokshoUi.C_BTN_FRAME, DokshoUi.C_BTN_MAIN, DokshoUi.C_BTN_DELETE);

        sub(getString(R.string.doksho_ui_sub_boxes));
        roles(DokshoUi.C_BOX_BORDER);
        final View[] boxPv = new View[1];
        slider(R.string.doksho_ui_border_w, DokshoUi.BOX_BORDER_W, 0, 80, 5, this::tenthsDp, () -> refreshBox(boxPv[0]));
        slider(R.string.doksho_ui_radius, DokshoUi.BOX_RADIUS, 0, 40, 1, v -> v + " dp", () -> refreshBox(boxPv[0]));
        boxPv[0] = boxPreview();
        preview(boxPv[0]);
    }

    // ---- Bars ---------------------------------------------------------------------------------------

    private void sectionBars() {
        roles(DokshoUi.C_BAR_BG, DokshoUi.C_BAR_FG, DokshoUi.C_BAR_ICON, DokshoUi.C_PROGRESS);
        preview(barPreview());
    }

    // ---- Dialogs ------------------------------------------------------------------------------------

    private void sectionDialogs() {
        roles(DokshoUi.C_DLG_BG, DokshoUi.C_DLG_TEXT, DokshoUi.C_DLG_TEXT2, DokshoUi.C_DLG_BORDER, DokshoUi.C_DLG_ICON);

        sub(getString(R.string.doksho_ui_sub_dlg_buttons));
        roles(DokshoUi.C_DLG_BTN_TEXT, DokshoUi.C_DLG_BTN_FRAME, DokshoUi.C_DLG_BTN_MAIN);

        sub(getString(R.string.doksho_ui_sub_dlg_shape));
        final View[] dlgPv = new View[1];
        slider(R.string.doksho_ui_border_w, DokshoUi.DLG_BORDER_W, 0, 80, 5, this::tenthsDp, () -> refreshDialog(dlgPv[0]));
        slider(R.string.doksho_ui_radius, DokshoUi.DLG_RADIUS, 0, 40, 1, v -> v + " dp", () -> refreshDialog(dlgPv[0]));
        dlgPv[0] = dialogPreview();
        preview(dlgPv[0]);

        sub(getString(R.string.doksho_ui_sub_file_dialog));
        actionRow(IND_L1, R.drawable.doksho_sh_lock, DokshoTheme.Role.VIEW, getString(R.string.doksho_access_title),
                getString(DokshoStorage.granted() ? R.string.doksho_access_on : R.string.doksho_access_off), false, true,
                v -> DokshoStorage.openPage(this, false));
        roles(DokshoUi.C_FD_SAVE, DokshoUi.C_FD_DIRECTORY, DokshoUi.C_FD_OPEN, DokshoUi.C_FD_NAME, DokshoUi.C_FD_TOOL, DokshoUi.C_FD_STAND_BACK, DokshoUi.C_FD_MARK, DokshoUi.C_FD_ROW_LINE, DokshoUi.C_FD_GRIP, DokshoUi.C_FD_TAGS, DokshoUi.C_FD_SIGN_NAME, DokshoUi.C_FD_SIGN_REGEX, DokshoUi.C_FD_HELP);

        sub(getString(R.string.doksho_ui_sub_share_dialog));
        roles(DokshoUi.C_SH_FRAME, DokshoUi.C_SH_NAME, DokshoUi.C_SH_ADD, DokshoUi.C_SH_COUNT, DokshoUi.C_SH_COUNT_GROUND,
                DokshoUi.C_SH_GRIP, DokshoUi.C_SH_TILE, DokshoUi.C_SH_CHOSEN, DokshoUi.C_SH_CAUTION);
    }

    // ---- Switches & marks ---------------------------------------------------------------------------

    private void sectionSwitches() {
        roles(DokshoUi.C_SWITCH_ON, DokshoUi.C_SWITCH_OFF);
        sub(getString(R.string.doksho_ui_sub_marks));
        roles(DokshoUi.C_CHECK, DokshoUi.C_SLIDER);
    }

    // ---- Menus --------------------------------------------------------------------------------------

    private void sectionMenus() {
        roles(DokshoUi.C_MENU_TEXT, DokshoUi.C_MENU_FRAME, DokshoUi.C_MENU_DIVIDER);
        sub(getString(R.string.doksho_ui_sub_menu_icons));
        roles(DokshoUi.C_ROLE_VIEW, DokshoUi.C_ROLE_CONNECT, DokshoUi.C_ROLE_MESSAGE, DokshoUi.C_ROLE_CONTACT,
                DokshoUi.C_ROLE_SHARE, DokshoUi.C_ROLE_BLOCK, DokshoUi.C_ROLE_DELETE);
    }

    // ---- Filters (the filter look, shiroikuma.doksho.filter) ---------------------------------------

    private void sectionFilters() {
        sub(getString(R.string.doksho_fl_sub_colours));
        roles(DokshoUi.C_FL_FIELD_FRAME, DokshoUi.C_FL_FIELD_TEXT, DokshoUi.C_FL_FIELD_HINT, DokshoUi.C_FL_COUNT_FOUND,
                DokshoUi.C_FL_COUNT_TOTAL, DokshoUi.C_FL_CLEAR_ALL, DokshoUi.C_FL_BASE, DokshoUi.C_FL_BADGE_GROUND,
                DokshoUi.C_FL_BADGE_TEXT, DokshoUi.C_FL_PANEL_FRAME, DokshoUi.C_FL_PANEL_GROUND, DokshoUi.C_FL_HELP,
                DokshoUi.C_FL_DROP_MARK);
        sub(getString(R.string.doksho_fl_sub_meaning));
        roles(DokshoUi.C_FL_GREEN, DokshoUi.C_FL_RED, DokshoUi.C_FL_ORANGE, DokshoUi.C_FL_BLUE, DokshoUi.C_FL_LIGHT_BLUE,
                DokshoUi.C_FL_ROSE, DokshoUi.C_FL_VIOLET);
        sub(getString(R.string.doksho_fl_sub_measures));
        for (final shiroikuma.doksho.filter.FilterStyle.Measure m : shiroikuma.doksho.filter.FilterStyle.MEASURES) {
            slider(m.labelRes, m.key, Math.round(m.min * 100), Math.round(m.max * 100), Math.round(m.step * 100),
                    v -> measureLabel(v, m.unit), null);
        }
        preview(filterPreview());
    }

    private String measureLabel(int hundredths, String unit) {
        float v = hundredths / 100f;
        String n = v == Math.round(v) ? String.valueOf(Math.round(v))
                : String.format(Locale.ROOT, "%.2f", v).replaceAll("0+$", "");
        return "%".equals(unit) ? n + " %" : n + " " + unit;
    }

    /** The head as the Library tab draws it, with a few made-up formats: EPUB chosen, sorted by title. */
    private View filterPreview() {
        shiroikuma.doksho.filter.FilterHead head = new shiroikuma.doksho.filter.FilterHead(this, "preview");
        head.setTag(DokshoViews.NO_SKIN);
        head.useOwnField(R.string.doksho_fl_preview_hint);
        shiroikuma.doksho.filter.FilterModel m = new shiroikuma.doksho.filter.FilterModel();
        m.states.add(new shiroikuma.doksho.filter.FilterModel.State("epub", "EPUB", R.drawable.doksho_fl_book,
                DokshoUi.i(DokshoUi.C_FL_GREEN), 210));
        m.states.add(new shiroikuma.doksho.filter.FilterModel.State("pdf", "PDF", R.drawable.doksho_fl_book,
                DokshoUi.i(DokshoUi.C_FL_BLUE), 140));
        m.states.add(new shiroikuma.doksho.filter.FilterModel.State("djvu", "DJVU", R.drawable.doksho_fl_book,
                DokshoUi.i(DokshoUi.C_FL_ORANGE), 30));
        m.chosenState = "epub";
        m.allColor = DokshoUi.i(DokshoUi.C_FL_BASE);
        m.found = 3;
        m.total = 380;
        m.queryOn = true;
        shiroikuma.doksho.filter.FilterModel.Group sort = new shiroikuma.doksho.filter.FilterModel.Group("sort",
                getString(R.string.doksho_fl_group_sort), R.drawable.glyphicons_476_sort_attributes,
                DokshoUi.i(DokshoUi.C_FL_BASE));
        sort.sort = true;
        sort.defaultChip = "data";
        sort.add(new shiroikuma.doksho.filter.FilterModel.Chip("data", getString(R.string.by_date),
                R.drawable.glyphicons_476_sort_attributes, DokshoUi.i(DokshoUi.C_FL_BASE)));
        shiroikuma.doksho.filter.FilterModel.Chip title = new shiroikuma.doksho.filter.FilterModel.Chip("title",
                getString(R.string.by_title), R.drawable.glyphicons_476_sort_attributes, DokshoUi.i(DokshoUi.C_FL_BASE)).on(true);
        title.tokenLabel = getString(R.string.by_title) + " ↑";
        title.chipLabel = title.tokenLabel;
        sort.add(title);
        m.groups.add(sort);
        head.setModel(m);
        return head;
    }

    // ---- Toasts -------------------------------------------------------------------------------------

    private void sectionToasts() {
        roles(DokshoUi.C_TOAST_BG, DokshoUi.C_TOAST_TEXT, DokshoUi.C_TOAST_FRAME);
        actionRow(IND_L1, R.drawable.glyphicons_636_circle_info, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_ui_toast_sample), getString(R.string.doksho_ui_toast_note), false, false,
                v -> DokshoViews.toast(this, getString(R.string.doksho_ui_toast_text)));
    }

    // ---- This page ----------------------------------------------------------------------------------

    private void sectionPage() {
        roles(DokshoUi.C_PAGE_TITLE, DokshoUi.C_PAGE_HEADING, DokshoUi.C_PAGE_LABEL, DokshoUi.C_PAGE_NOTE,
                DokshoUi.C_PAGE_RULE, DokshoUi.C_PAGE_DIVIDER, DokshoUi.C_CHIP_FRAME, DokshoUi.C_CHIP_TEXT);

        sub(getString(R.string.doksho_ui_sub_sec_icons));
        roles(DokshoUi.C_SEC_BASE, DokshoUi.C_SEC_CONTROLS, DokshoUi.C_SEC_WORDS, DokshoUi.C_SEC_FRAME,
                DokshoUi.C_SEC_REACH, DokshoUi.C_SEC_WARNING, DokshoUi.C_SEC_FLASH);

        sub(getString(R.string.doksho_ui_sub_headings));
        final TextView[] headPv = new TextView[1];
        fontRow(DokshoUi.HEAD_FONT_FAMILY, DokshoUi.HEAD_FONT_WEIGHT);
        slider(R.string.doksho_ui_font_weight, DokshoUi.HEAD_FONT_WEIGHT, 100, 900, 100, String::valueOf,
                () -> styleHeadSample(headPv[0]));
        slider(R.string.doksho_ui_font_head_size, DokshoUi.HEAD_FONT_SIZE, 12, 36, 1, v -> v + " sp",
                () -> styleHeadSample(headPv[0]));
        headPv[0] = sample();
        headPv[0].setText(R.string.doksho_ui_head_sample);
        styleHeadSample(headPv[0]);
        preview(headPv[0]);
    }

    // ---- Maintenance --------------------------------------------------------------------------------

    private void sectionMaintenance() {
        actionRow(IND_L1, R.drawable.glyphicons_471_sort, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_ui_reset_order), getString(R.string.doksho_ui_reset_order_desc), false, false,
                v -> {
                    DokshoUi.set(DokshoUi.PAGE_ORDER, "");
                    rebuild();
                });
        actionRow(IND_L1, R.drawable.doksho_fl_filter, DokshoTheme.Role.VIEW,
                getString(R.string.doksho_fl_reset_order), getString(R.string.doksho_fl_reset_order_desc), false, false,
                v -> {
                    shiroikuma.doksho.filter.FilterLookPrefs.resetOrder(this);
                    DokshoViews.toast(this, getString(R.string.doksho_fl_reset_order_done));
                    rebuild();
                });
        actionRow(IND_L1, R.drawable.glyphicons_809_drop_plus, DokshoTheme.Role.DELETE,
                getString(R.string.doksho_ui_reset_colours), getString(R.string.doksho_ui_reset_colours_desc), false, false,
                v -> DokshoViews.showConfirm(this, getString(R.string.doksho_ui_reset_colours),
                        getString(R.string.doksho_ui_reset_colours_confirm),
                        getString(R.string.doksho_ui_reset_colours_action), () -> {
                            DokshoUi.resetColours();
                            DokshoSkin.applyToLibrera();
                            libreraDirty = true;
                            rebuild();
                        }));
        actionRow(IND_L1, R.drawable.glyphicons_82_refresh, DokshoTheme.Role.DELETE,
                getString(R.string.doksho_ui_reset), getString(R.string.doksho_ui_reset_desc), false, false,
                v -> DokshoViews.showConfirm(this, getString(R.string.doksho_ui_reset),
                        getString(R.string.doksho_ui_reset_confirm), getString(R.string.doksho_ui_reset_action), () -> {
                            DokshoUi.reset();
                            DokshoSkin.applyToLibrera();
                            libreraDirty = true;
                            rebuild();
                        }));
    }

    private String tenthsDp(int tenths) {
        return String.format(Locale.ROOT, "%.1f dp", tenths / 10f);
    }

    /** One swatch row per role, each under the label it has on this page. */
    private void roles(String... keys) {
        for (String key : keys) {
            Integer title = ROLE_TITLES.get(key);
            if (title != null) colorRow(title, key, DokshoUi.C_BAR_BG.equals(key) || DokshoUi.C_BAR_FG.equals(key));
        }
    }

    private TextView sample() {
        TextView tv = new TextView(this);
        tv.setText(R.string.doksho_font_sample);
        tv.setTag(DokshoViews.NO_SKIN);
        return tv;
    }

    private void styleUiSample(TextView tv) {
        if (tv == null) return;
        tv.setTextColor(ink());
        tv.setTypeface(DokshoFonts.at(this, DokshoUi.s(DokshoUi.FONT_FAMILY), DokshoUi.i(DokshoUi.FONT_WEIGHT), false));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f * DokshoUi.i(DokshoUi.FONT_SCALE) / 100f);
    }

    private void styleHeadSample(TextView tv) {
        if (tv == null) return;
        tv.setTextColor(ink());
        tv.setTypeface(DokshoFonts.at(this, DokshoUi.s(DokshoUi.HEAD_FONT_FAMILY), DokshoUi.i(DokshoUi.HEAD_FONT_WEIGHT), false));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, DokshoUi.i(DokshoUi.HEAD_FONT_SIZE));
    }

    // ---- 6. Reading -------------------------------------------------------------------------------

    private void sectionReading() {
        sub(getString(R.string.doksho_ui_sub_page));
        roles(DokshoUi.C_PAGE_SURROUND, DokshoUi.C_SEL_HANDLE);
        Switch edge = toggle(DokshoUi.b(DokshoUi.EDGE_PAGING), on -> DokshoUi.set(DokshoUi.EDGE_PAGING, on));
        itemRow(IND_L2, R.drawable.glyphicons_589_book_open, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_edge_paging),
                getString(R.string.doksho_ui_edge_paging_desc), true, edge, v -> edge.toggle());
        Switch scrollEdges = toggle(DokshoUi.b(DokshoUi.SCROLL_EDGES), on -> DokshoUi.set(DokshoUi.SCROLL_EDGES, on));
        itemRow(IND_L2, R.drawable.glyphicons_216_fullscreen, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_scroll_edges),
                getString(R.string.doksho_ui_scroll_edges_desc), true, scrollEdges, v -> scrollEdges.toggle());
        Switch paperPicture = toggle(DokshoUi.b(DokshoUi.PAPER_PICTURE), on -> DokshoUi.set(DokshoUi.PAPER_PICTURE, on));
        itemRow(IND_L2, R.drawable.glyphicons_37_file, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_paper_picture),
                getString(R.string.doksho_ui_paper_picture_desc), true, paperPicture, v -> paperPicture.toggle());
        sub(getString(R.string.doksho_ui_sub_night));
        roles(DokshoUi.C_NIGHT_TEXT, DokshoUi.C_NIGHT_BG);
        final ImageView[] pv = new ImageView[1];
        slider(R.string.doksho_ui_night_strength, DokshoUi.NIGHT_STRENGTH, 0, 100, 5,
                v -> v == 0 ? getString(R.string.doksho_ui_night_off) : v + " %", () -> nightSample(pv[0]));
        Switch nightBy = toggle(DokshoUi.b(DokshoUi.NIGHT_BY), on -> DokshoUi.set(DokshoUi.NIGHT_BY, on));
        itemRow(IND_L2, R.drawable.doksho_night_by, DokshoTheme.Role.VIEW, getString(R.string.doksho_night_by),
                getString(R.string.doksho_ui_night_by_desc), true, nightBy, v -> nightBy.toggle());
        Switch sunButton = toggle(DokshoUi.b(DokshoUi.NIGHT_SUN_BUTTON), on -> DokshoUi.set(DokshoUi.NIGHT_SUN_BUTTON, on));
        itemRow(IND_L2, R.drawable.glyphicons_232_sun, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_night_sun_button),
                getString(R.string.doksho_ui_night_sun_button_desc), true, sunButton, v -> sunButton.toggle());
        pv[0] = new ImageView(this);
        pv[0].setTag(DokshoViews.NO_SKIN);
        pv[0].setAdjustViewBounds(true);
        nightSample(pv[0]);
        preview(pv[0]);
    }

    /** A day page — a white-to-black ramp and black print on white — through the night duotone. */
    private void nightSample(ImageView iv) {
        if (iv == null) return;
        int w = dp(280), h = dp(64);
        android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bmp);
        c.drawColor(Color.WHITE);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setShader(new android.graphics.LinearGradient(0, 0, w, 0, Color.WHITE, Color.BLACK,
                android.graphics.Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h / 3f, p);
        p.setShader(null);
        p.setColor(Color.BLACK);
        p.setTextSize(h / 2.6f);
        c.drawText(getString(R.string.doksho_ui_night_sample), dp(8), h - dp(10), p);
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        if (DokshoUi.i(DokshoUi.NIGHT_STRENGTH) > 0) DokshoNight.apply(px, DokshoUi.i(DokshoUi.NIGHT_STRENGTH), DokshoNight.NO_LEVELS);
        else for (int i = 0; i < px.length; i++) px[i] = 0xFF000000 | ~px[i]; // Librera's plain inversion
        bmp.setPixels(px, 0, w, 0, 0, w, h);
        iv.setImageBitmap(bmp);
        GradientDrawable frame = new GradientDrawable();
        frame.setStroke(Math.max(1, dp(1)), ink2());
        iv.setBackground(frame);
        iv.setPadding(dp(1), dp(1), dp(1), dp(1));
    }

    // ---- Diagnostics ---------------------------------------------------------------------------------

    private void sectionDiagnostics() {
        sub(getString(R.string.doksho_diag_sub_watch));
        for (final DokshoDiag.Kind k : DokshoDiag.Kind.values()) {
            final boolean child = k == DokshoDiag.Kind.HEAP;
            Switch sw = toggle(DokshoDiag.isOn(k), on -> {
                if (on) askNotifications();
                DokshoDiag.set(this, k, on);
                if (k == DokshoDiag.Kind.LEAKS && !on && DokshoDiag.isOn(DokshoDiag.Kind.HEAP)) {
                    DokshoDiag.set(this, DokshoDiag.Kind.HEAP, false);
                }
                rebuild();
            });
            if (child && !DokshoDiag.isOn(DokshoDiag.Kind.LEAKS)) {
                sw.setEnabled(false);
                sw.setAlpha(0.38f);
            }
            int kIcon = k == DokshoDiag.Kind.LEAKS ? R.drawable.glyphicons_25_eye
                    : k == DokshoDiag.Kind.HEAP ? R.drawable.glyphicons_144_database_search : R.drawable.glyphicons_305_no_symbol;
            itemRow(child ? IND_L2 : IND_L1, kIcon, DokshoTheme.Role.VIEW, getString(k.titleRes), getString(k.descRes),
                    true, sw, v -> { if (sw.isEnabled()) sw.toggle(); });
        }

        sub(getString(R.string.doksho_diag_sub_data));
        File dir = DokshoDiag.dir(this);
        itemRow(IND_L1, R.drawable.glyphicons_336_folder, DokshoTheme.Role.VIEW, getString(R.string.doksho_diag_stored),
                getString(R.string.doksho_diag_stored_counting), false, null, null);
        final TextView storedText = lastSummary;
        final Context app = getApplicationContext();
        final String where = dir == null ? "" : "\n" + getString(R.string.doksho_diag_dir, dir.getAbsolutePath());
        new Thread(() -> {
            DokshoDiag.Summary sum = DokshoDiag.summarize(app);
            final String line = sum.files == 0 ? getString(R.string.doksho_diag_stored_none)
                    : getString(R.string.doksho_diag_stored_line, sum.files, DokshoDiag.humanSize(sum.bytes),
                    sum.firstDay, sum.lastDay);
            runOnUiThread(() -> {
                if (!isFinishing() && storedText.isAttachedToWindow()) storedText.setText(line + where);
            });
        }, "doksho-diag-stored").start();

        diagKeepSlider();

        actionRow(IND_L1, R.drawable.glyphicons_301_square_upload, DokshoTheme.Role.SHARE,
                getString(R.string.doksho_diag_export), getString(R.string.doksho_diag_export_desc), false, true, v -> {
            DokshoFileDialog.directory(this, R.string.doksho_fd_for_diag, null, this::exportDiag);
        });
        actionRow(IND_L1, R.drawable.glyphicons_578_share, DokshoTheme.Role.SHARE,
                getString(R.string.doksho_diag_share), getString(R.string.doksho_diag_share_desc), false, true, v -> {
            Intent share = DokshoDiag.shareIntent(this);
            if (share == null) DokshoViews.toast(this, getString(R.string.doksho_diag_nothing));
            else DokshoShare.start(this, share, null);
        });
        actionRow(IND_L1, R.drawable.glyphicons_17_bin, DokshoTheme.Role.DELETE,
                getString(R.string.doksho_diag_purge), getString(R.string.doksho_diag_purge_desc), false, false,
                v -> confirmPurge());
    }

    private void askNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    /** Keep for N days: 0 = all (the default); clean-up runs on leaving the page and at start. */
    private void diagKeepSlider() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(IND_L1), dp(2), dp(16), dp(2));
        row.setTag(DokshoViews.NO_SKIN);
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView keepLabel = body(getString(R.string.doksho_diag_keep), 16, ink(), false, false);
        labelIcon(keepLabel, R.drawable.glyphicons_55_clock, DokshoUi.i(DokshoUi.C_ROLE_VIEW));
        top.addView(keepLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView value = body(keepLabel(DokshoDiag.getKeepDays(this)), 15, ink(), false, false);
        value.setGravity(Gravity.END);
        top.addView(value, new LinearLayout.LayoutParams(dp(90), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(top);
        SeekBar bar = new SeekBar(this);
        bar.setTag(DokshoViews.NO_SKIN);
        bar.setMax(90);
        bar.setProgress(DokshoDiag.getKeepDays(this));
        ColorPickerDialog.tint(bar, DokshoUi.i(DokshoUi.C_SLIDER));
        bar.setPadding(dp(8), dp(2), dp(8), dp(2));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                DokshoDiag.setKeepDays(DokshoUiActivity.this, progress);
                value.setText(keepLabel(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        row.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(row);
    }

    private String keepLabel(int days) {
        return days <= 0 ? getString(R.string.doksho_diag_keep_all) : getString(R.string.doksho_diag_keep_days, days);
    }

    /** The warning states how many files, how big, and which days and hours of each kind go. */
    private void confirmPurge() {
        final Context app = getApplicationContext();
        new Thread(() -> {
            final DokshoDiag.Summary sum = DokshoDiag.summarize(app);
            runOnUiThread(() -> {
                if (isFinishing()) return;
                if (sum.files == 0) {
                    DokshoViews.toast(this, getString(R.string.doksho_diag_nothing));
                    return;
                }
                java.text.SimpleDateFormat hm = new java.text.SimpleDateFormat("HH:mm", Locale.US);
                StringBuilder detail = new StringBuilder();
                for (java.util.Map.Entry<String, long[]> k : sum.kinds.entrySet()) {
                    detail.append(k.getKey()).append(": ").append((int) k.getValue()[0]).append(" files, ")
                            .append(DokshoDiag.humanSize(k.getValue()[1])).append('\n');
                    java.util.TreeMap<String, long[]> perDay = sum.days.get(k.getKey());
                    if (perDay == null) continue;
                    for (java.util.Map.Entry<String, long[]> d : perDay.entrySet()) {
                        detail.append("    ").append(d.getKey()).append("  ")
                                .append(hm.format(new java.util.Date(d.getValue()[0]))).append('–')
                                .append(hm.format(new java.util.Date(d.getValue()[1]))).append('\n');
                    }
                }
                DokshoViews.showConfirm(this, getString(R.string.doksho_diag_purge_title),
                        getString(R.string.doksho_diag_purge_body, sum.files, DokshoDiag.humanSize(sum.bytes),
                                detail.toString().trim()),
                        getString(R.string.doksho_diag_purge_yes), () -> {
                            int n = DokshoDiag.purge(this);
                            DokshoViews.toast(this, getString(R.string.doksho_diag_purged, n));
                            rebuild();
                        });
            });
        }, "doksho-diag-purge").start();
    }

    private void exportDiag(@NonNull final Uri dir) {
        final Context app = getApplicationContext();
        new Thread(() -> {
            String msg;
            try {
                msg = getString(R.string.doksho_diag_export_done, DokshoDiag.export(app, dir));
            } catch (Exception e) {
                msg = getString(R.string.doksho_diag_export_failed, String.valueOf(e.getMessage()));
            }
            final String m = msg;
            runOnUiThread(() -> DokshoViews.toast(this, m));
        }, "doksho-diag-export").start();
    }

    // ---- 7. About -----------------------------------------------------------------------------------

    private void sectionAbout() {
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // shown without a version
        }
        actionRow(IND_L1, R.drawable.glyphicons_417_globe, DokshoTheme.Role.VIEW, Doksho.NAME + " " + version,
                Doksho.GITHUB, false, true,
                v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(Doksho.GITHUB))));
    }

    // ---------------------------------------------------------------------------------------------
    // row builders (kxkb layout numbers)
    // ---------------------------------------------------------------------------------------------

    private TextView body(CharSequence s, float sizeSp, int color, boolean heading, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        if (heading) {
            tv.setTypeface(DokshoFonts.at(this, DokshoUi.s(DokshoUi.HEAD_FONT_FAMILY),
                    bold ? DokshoUi.i(DokshoUi.HEAD_FONT_WEIGHT) : 400, false));
        } else {
            tv.setTypeface(DokshoFonts.at(this, DokshoUi.s(DokshoUi.FONT_FAMILY),
                    bold ? Math.max(700, DokshoUi.i(DokshoUi.FONT_WEIGHT)) : DokshoUi.i(DokshoUi.FONT_WEIGHT), false));
        }
        tv.setTag(DokshoViews.NO_SKIN);
        return tv;
    }

    /**
     * A section's heading: the 1 px darker-accent rule (not above the first), the bold title underlined as wide
     * as its text, and › at the right — turned down when the section is open. A tap folds or unfolds it.
     */
    private void sectionHeader(final String key, boolean first, final LinearLayout body, boolean open) {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(0, first ? dp(6) : dp(10), 0, dp(2));
        outer.setTag(DokshoViews.NO_SKIN);
        if (!first) {
            View rule = new View(this);
            rule.setBackgroundColor(DokshoUi.i(DokshoUi.C_PAGE_DIVIDER));
            outer.addView(rule, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        }
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setTag(DokshoViews.NO_SKIN);
        line.setClickable(true);
        line.setBackground(ripple());
        line.addView(underlined(getString(sectionTitle(key)), DokshoUi.i(DokshoUi.HEAD_FONT_SIZE), 2.5f, IND_HEAD, 8,
                        sec(key).icon, sec(key).kind.color()),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView chev = body("\u203A", DokshoUi.i(DokshoUi.HEAD_FONT_SIZE) + 6, heading(), false, true);
        chev.setIncludeFontPadding(false);
        chev.setGravity(Gravity.CENTER);
        chev.setRotation(open ? 90 : 0);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(32), dp(32));
        clp.rightMargin = dp(16);
        clp.topMargin = dp(6);
        line.addView(chev, clp);
        line.setOnClickListener(v -> {
            boolean nowOpen = body.getVisibility() != View.VISIBLE;
            setOpen(key, nowOpen);
            showOpen(key, nowOpen);
        });
        outer.addView(line);
        host.addView(outer);
        sectionHeads.put(key, outer);
        sectionChevrons.put(key, chev);
    }

    private void sub(String title) {
        View v = underlined(title, Math.max(10, DokshoUi.i(DokshoUi.HEAD_FONT_SIZE) - 3), 1.5f, IND_SUB, 10);
        page.addView(v);
    }

    private View underlined(String title, float sizeSp, float lineDp, int indentDp, int topDp) {
        return underlined(title, sizeSp, lineDp, indentDp, topDp, 0, 0);
    }

    /**
     * A heading, underlined only as wide as its text. With {@code iconRes}: its icon at the left, as tall as
     * the heading's line (1.25 × the text size, never under 18 dp), in {@code iconColor} — a section's colour.
     */
    private View underlined(String title, float sizeSp, float lineDp, int indentDp, int topDp, int iconRes, int iconColor) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);
        wrap.setPadding(dp(indentDp), dp(topDp), dp(16), dp(2));
        TextView label = body(title, sizeSp, heading(), true, true);
        if (iconRes != 0) {
            int size = DokshoTheme.labelIconSize(label);
            ImageView iv = icon(iconRes, iconColor);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(size, size);
            ilp.rightMargin = size / 2;
            wrap.addView(iv, ilp);
        }
        // wrap_content inner box: the underline (match_parent inside it) is exactly as wide as the text
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.addView(label);
        View line = new View(this);
        line.setBackgroundColor(heading());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(lineDp)));
        lp.topMargin = dp(2);
        inner.addView(line, lp);
        wrap.addView(inner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private View itemRow(int indentDp, CharSequence title, @Nullable CharSequence summary, @Nullable View widget,
                         @Nullable View.OnClickListener onClick) {
        return itemRow(indentDp, sectionIcon, DokshoTheme.Role.VIEW, title, summary, true, widget, onClick);
    }

    /**
     * A row: its role-coloured icon, the label (bold when an explanation follows) with the explanation in dim
     * gold beneath and a 2 dp dim-gold rule down the left, the control on the right. Only as tall as its
     * content — 2 dp above and below, no minimum height. {@code explained} false: the summary is a value
     * (a colour's #AARRGGBB), shown without the rule.
     */
    private View itemRow(int indentDp, int icon, DokshoTheme.Role role, CharSequence title,
                         @Nullable CharSequence summary, boolean explained, @Nullable View widget,
                         @Nullable View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(indentDp), dp(2), dp(16), dp(2));
        row.setTag(DokshoViews.NO_SKIN);
        if (onClick != null) {
            row.setClickable(true);
            row.setOnClickListener(onClick);
            row.setBackground(ripple());
        }
        boolean hasSummary = summary != null && summary.length() > 0;
        if (hasSummary && explained) row.addView(leftRule(), leftRuleParams());
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView label = body(title, 16, ink(), false, hasSummary && explained);
        int gutter = labelIcon(label, icon, role.color());
        texts.addView(label);
        lastSummary = null;
        if (hasSummary) {
            lastSummary = body(summary, 13, ink2(), false, false);
            lastSummary.setPadding(gutter, 0, 0, 0);
            texts.addView(lastSummary);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (widget != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(10);
            row.addView(widget, lp);
        }
        page.addView(row);
        return row;
    }

    private View leftRule() {
        View rule = new View(this);
        rule.setBackgroundColor(DokshoUi.i(DokshoUi.C_PAGE_RULE));
        return rule;
    }

    private LinearLayout.LayoutParams leftRuleParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(2), ViewGroup.LayoutParams.MATCH_PARENT);
        lp.rightMargin = dp(10);
        return lp;
    }

    private ImageView icon(int res, int color) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setImageTintList(ColorStateList.valueOf(color));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setTag(DokshoViews.NO_SKIN);
        return iv;
    }

    /**
     * The row's icon, sized by its label — as tall as the label's line (1.25 × its text size, never under
     * 18 dp) and standing on that line, as the label's start drawable. Returns the gutter: how far the
     * label's text starts right of its icon's left edge, so what sits under the label can line up with it.
     */
    private int labelIcon(TextView label, int iconRes, int color) {
        int size = DokshoTheme.labelIconSize(label);
        int gap = size / 2;
        label.setCompoundDrawablePadding(gap);
        label.setCompoundDrawablesRelative(DokshoTheme.firstLine(DokshoTheme.tinted(this, iconRes, color, size), label), null, null, null);
        label.setGravity(Gravity.CENTER_VERTICAL);
        return size + gap;
    }

    /**
     * Something to press: an outlined pill (never filled) as wide as its label, its role-coloured icon inside at
     * the left — thick frame and bold for the main action of its section, thin otherwise; › when it opens
     * something; red frame and label when it deletes — the explanation beneath, aligned with the label, and the
     * dim-gold rule down the left of both.
     */
    private View actionRow(int indentDp, int icon, DokshoTheme.Role role, CharSequence title,
                           @Nullable CharSequence summary, boolean main, boolean opens,
                           @NonNull View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(indentDp), dp(3), dp(16), dp(3));
        row.setTag(DokshoViews.NO_SKIN);
        boolean hasSummary = summary != null && summary.length() > 0;
        if (hasSummary) row.addView(leftRule(), leftRuleParams());
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        boolean destructive = role == DokshoTheme.Role.DELETE;
        int ink = destructive ? DokshoUi.i(DokshoUi.C_BTN_DELETE) : DokshoUi.i(DokshoUi.C_BTN_TEXT);
        int frame = destructive ? ink : DokshoUi.i(main ? DokshoUi.C_BTN_MAIN : DokshoUi.C_BTN_FRAME);
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(14), dp(9), dp(16), dp(9));
        pill.setTag(DokshoViews.NO_SKIN);
        pill.setBackground(DokshoTheme.pill(this, frame, main));
        pill.setClickable(true);
        pill.setOnClickListener(onClick);
        TextView label = body(title, 16, ink, false, main);
        int gutter = labelIcon(label, icon, role.color());
        pill.addView(label);
        if (opens) {
            TextView chevron = body("\u203A", 22, ink, false, main);
            chevron.setIncludeFontPadding(false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = dp(10);
            pill.addView(chevron, lp);
        }
        texts.addView(pill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        lastSummary = null;
        if (hasSummary) {
            lastSummary = body(summary, 13, ink2(), false, false);
            lastSummary.setPadding(dp(14) + gutter, dp(3), 0, 0);
            texts.addView(lastSummary);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        page.addView(row);
        return row;
    }

    private android.graphics.drawable.RippleDrawable ripple() {
        return new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf((ink() & 0x00FFFFFF) | 0x33000000), null, new ColorDrawable(Color.WHITE));
    }

    interface OnToggle {
        void on(boolean value);
    }

    private Switch toggle(boolean value, OnToggle onToggle) {
        Switch s = new Switch(this);
        s.setChecked(value);
        s.setTag(DokshoViews.NO_SKIN);
        DokshoTheme.outlinedSwitch(s, false);
        s.setOnCheckedChangeListener((b, checked) -> onToggle.on(checked));
        return s;
    }

    /** A colour row: the value as #AARRGGBB, a bordered swatch of it; tap opens the picker. */
    private void colorRow(int titleRes, final String key, final boolean touchesLibrera) {
        int c = DokshoUi.i(key);
        View swatch = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setColor(c);
        g.setStroke(Math.max(1, dp(1.5f)), ink());
        g.setCornerRadius(dp(4));
        swatch.setBackground(g);
        swatch.setTag(DokshoViews.NO_SKIN);
        swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
        LinearLayout holder = new LinearLayout(this);
        holder.setGravity(Gravity.CENTER_VERTICAL);
        final Runnable touched = () -> {
            if (touchesLibrera) {
                DokshoSkin.applyToLibrera();
                libreraDirty = true;
            }
            rebuild();
        };
        if (DokshoUi.isSet(key) && c != DokshoUi.defaultOf(key)) {
            // ↺: this one role back to its default
            TextView back = body("\u21BA", 20, ink(), false, true);
            back.setContentDescription(getString(R.string.doksho_ui_role_reset));
            back.setGravity(Gravity.CENTER);
            back.setClickable(true);
            back.setBackground(ripple());
            back.setOnClickListener(v -> {
                DokshoUi.unset(key);
                touched.run();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(36), dp(28));
            blp.rightMargin = dp(6);
            holder.addView(back, blp);
        }
        holder.addView(swatch, new LinearLayout.LayoutParams(dp(28), dp(28)));
        holder.setTag(DokshoViews.NO_SKIN);
        final String title = getString(titleRes);
        final boolean wasSet = DokshoUi.isSet(key);
        final int before = c;
        final Integer note = ROLE_NOTES.get(key);
        final String value = String.format(Locale.ROOT, "#%08X", c);
        itemRow(IND_L2, R.drawable.glyphicons_809_drop_plus, DokshoTheme.Role.VIEW, title,
                note == null ? value : getString(note) + "\n" + value, note != null, holder,
                v -> ColorPickerDialog.show(this, title, DokshoUi.i(key), color -> {
                    if (color == DokshoUi.i(key)) return;
                    if (color == before && !wasSet) {
                        // cancelled: a role that followed its default goes on following it
                        DokshoUi.unset(key);
                        touched.run();
                        return;
                    }
                    DokshoUi.set(key, color);
                    if (touchesLibrera) {
                        DokshoSkin.applyToLibrera();
                        libreraDirty = true;
                    }
                    rebuild();
                }));
    }

    interface Label {
        String of(int value);
    }

    /** A slider row: title with the value on the right, the bar beneath; live while dragging. */
    private void slider(int titleRes, final String key, final int min, final int max, final int step,
                        final Label label, @Nullable final Runnable live) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(IND_L2), dp(2), dp(16), dp(2));
        row.setTag(DokshoViews.NO_SKIN);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView sliderLabel = body(getString(titleRes), 16, ink(), false, false);
        labelIcon(sliderLabel, sliderIcon(key), DokshoUi.i(DokshoUi.C_ROLE_VIEW));
        top.addView(sliderLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView value = body(label.of(DokshoUi.i(key)), 15, ink(), false, false);
        value.setGravity(Gravity.END);
        top.addView(value, new LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(top);

        SeekBar bar = new SeekBar(this);
        bar.setTag(DokshoViews.NO_SKIN);
        bar.setMax((max - min) / step);
        bar.setProgress((DokshoUi.i(key) - min) / step);
        ColorPickerDialog.tint(bar, DokshoUi.i(DokshoUi.C_SLIDER));
        bar.setPadding(dp(8), dp(2), dp(8), dp(2));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                int v = min + progress * step;
                DokshoUi.set(key, v);
                value.setText(label.of(v));
                if (live != null) live.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                rebuild(); // the page itself repaints in the new value
            }
        });
        row.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(row);
    }

    private int sliderIcon(String key) {
        if (key.endsWith("_border_w")) return R.drawable.glyphicons_94_crop;
        if (key.endsWith("_radius")) return R.drawable.glyphicons_298_circle_empty;
        if (key.endsWith("_weight")) return R.drawable.glyphicons_101_text;
        if (key.equals(DokshoUi.NIGHT_STRENGTH)) return R.drawable.glyphicons_231_moon;
        return R.drawable.glyphicons_106_text_height;
    }

    /** The font row: the chosen font's name, set in that very font. */
    private void fontRow(final String familyKey, final String weightKey) {
        String id = DokshoUi.s(familyKey);
        TextView valueView = body(DokshoFonts.displayName(this, id), 17, ink(), false, false);
        valueView.setTypeface(DokshoFonts.at(this, id, DokshoUi.i(weightKey), false));
        itemRow(IND_L2, R.drawable.glyphicons_101_text, DokshoTheme.Role.VIEW, getString(R.string.doksho_ui_font_family),
                null, false, valueView,
                v -> FontPickerDialog.show(this, getString(R.string.doksho_ui_font_family), DokshoUi.s(familyKey),
                        DokshoUi.i(weightKey), chosen -> {
                            DokshoUi.set(familyKey, chosen);
                            rebuild();
                        }, () -> importFont(familyKey)));
    }

    /** A preview block, indented like the rows it previews. */
    private void preview(View content) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(IND_L2), dp(4), dp(16), dp(6));
        wrap.setTag(DokshoViews.NO_SKIN);
        wrap.addView(body(getString(R.string.doksho_ui_preview), 12, ink2(), false, false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        wrap.addView(content, lp);
        page.addView(wrap);
    }

    // ---- previews ---------------------------------------------------------------------------------

    private View generalPreview() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.setBackground(boxShape(bg(), DokshoUi.i(DokshoUi.C_BOX_BORDER), DokshoUi.BOX_BORDER_W, DokshoUi.BOX_RADIUS));
        box.setTag(DokshoViews.NO_SKIN);
        box.addView(body(getString(R.string.doksho_ui_pv_title), 16, DokshoUi.i(DokshoUi.C_TEXT), false, true));
        box.addView(body(getString(R.string.doksho_ui_pv_secondary), 13, DokshoUi.i(DokshoUi.C_TEXT2), false, false));
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.glyphicons_589_book_open_icon);
        icon.setColorFilter(DokshoUi.i(DokshoUi.C_ICON));
        line.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView link = body(getString(R.string.doksho_ui_pv_link), 14, DokshoUi.i(DokshoUi.C_LINK), false, false);
        link.setPadding(dp(8), 0, 0, 0);
        line.addView(link);
        box.addView(line);
        return box;
    }

    private View barPreview() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12), dp(6), dp(12), dp(6));
        int fg = DokshoUi.i(DokshoUi.C_BAR_FG);
        bar.setBackground(boxShape(DokshoUi.i(DokshoUi.C_BAR_BG), fg, DokshoUi.BOX_BORDER_W, DokshoUi.BOX_RADIUS));
        bar.setTag(DokshoViews.NO_SKIN);
        int[] icons = {R.drawable.glyphicons_600_menu, R.drawable.glyphicons_589_book_open_icon};
        for (int res : icons) {
            ImageView iv = new ImageView(this);
            iv.setImageResource(res);
            iv.setColorFilter(DokshoUi.i(DokshoUi.C_BAR_ICON));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(24), dp(24));
            lp.rightMargin = dp(12);
            bar.addView(iv, lp);
        }
        bar.addView(body(getString(R.string.doksho_ui_pv_bar), 15, fg, false, false));
        return bar;
    }

    private View dialogPreview() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(12), dp(16), dp(12));
        box.setTag(DokshoViews.NO_SKIN);
        refreshDialog(box);
        return box;
    }

    private void refreshDialog(View v) {
        if (!(v instanceof LinearLayout)) return;
        LinearLayout box = (LinearLayout) v;
        box.removeAllViews();
        box.setBackground(boxShape(DokshoUi.i(DokshoUi.C_DLG_BG), DokshoUi.i(DokshoUi.C_DLG_BORDER),
                DokshoUi.DLG_BORDER_W, DokshoUi.DLG_RADIUS));
        box.addView(body(getString(R.string.doksho_ui_pv_dialog_title), 17, DokshoUi.i(DokshoUi.C_DLG_TEXT), false, true));
        box.addView(body(getString(R.string.doksho_ui_pv_dialog_body), 14, DokshoUi.i(DokshoUi.C_DLG_TEXT2), false, false));
        LinearLayout buttons = DokshoViews.buttonRow(this);
        buttons.setPadding(0, dp(8), 0, 0);
        buttons.addView(DokshoViews.pill(this, getString(R.string.doksho_eim_cancel), null));
        View gap = new View(this);
        buttons.addView(gap, new LinearLayout.LayoutParams(dp(8), 0));
        buttons.addView(DokshoViews.mainPill(this, getString(R.string.doksho_eim_ok), false, null));
        box.addView(buttons);
    }

    private View boxPreview() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(DokshoViews.NO_SKIN);
        refreshBox(row);
        return row;
    }

    private void refreshBox(View v) {
        if (!(v instanceof LinearLayout)) return;
        LinearLayout row = (LinearLayout) v;
        row.removeAllViews();
        TextView box = body(getString(R.string.doksho_ui_pv_box), 15, DokshoUi.i(DokshoUi.C_TEXT), false, false);
        box.setPadding(dp(14), dp(10), dp(14), dp(10));
        box.setBackground(boxShape(bg(), DokshoUi.i(DokshoUi.C_BOX_BORDER), DokshoUi.BOX_BORDER_W, DokshoUi.BOX_RADIUS));
        row.addView(box);
        TextView pill = body(getString(R.string.doksho_ui_pv_pill), 15, DokshoUi.i(DokshoUi.C_BTN_TEXT), false, false);
        pill.setPadding(dp(18), dp(6), dp(18), dp(6));
        pill.setBackground(DokshoTheme.pill(this, DokshoUi.i(DokshoUi.C_BTN_FRAME), false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(12);
        row.addView(pill, lp);
    }

    private GradientDrawable boxShape(int fill, int stroke, String widthKey, String radiusKey) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        int w = DokshoUi.borderPx(this, widthKey);
        if (w > 0) g.setStroke(w, stroke);
        g.setCornerRadius(DokshoUi.dp(this, DokshoUi.i(radiusKey)));
        return g;
    }

    // ---------------------------------------------------------------------------------------------
    // pickers — the Export / Import panel's host side, and font import
    // ---------------------------------------------------------------------------------------------

    @Override
    public void pickExportDir(@Nullable Uri initial) {
        DokshoFileDialog.directory(this, R.string.doksho_fd_for_export, startFor(initial), dir -> {
            panel.onDirPicked(dir);
            rebuild();
        });
    }

    @Override
    public void pickImportFile(@Nullable Uri initial) {
        DokshoFileDialog.open(this, R.string.doksho_fd_for_import, startFor(initial),
                new String[]{"zip"}, f -> panel.onImportFilePicked(Uri.fromFile(f)));
    }

    @Override
    public void onChainFinished() {
        finish();
    }

    private void importFont(@Nullable String familyKey) {
        pendingFontKey = familyKey;
        DokshoFileDialog.open(this, R.string.doksho_fd_for_font, null,
                new String[]{"ttf", "otf", "ttc"}, this::finishFontImport);
    }

    private void finishFontImport(@NonNull File file) {
        try {
            String id = DokshoFonts.importFont(this, Uri.fromFile(file));
            if (pendingFontKey != null) DokshoUi.set(pendingFontKey, id);
            DokshoViews.toast(this, getString(R.string.doksho_font_imported, DokshoFonts.displayName(this, id)));
            rebuild();
        } catch (Exception e) {
            DokshoViews.showInfo(this, getString(R.string.doksho_font_import_fail_title),
                    String.valueOf(e.getMessage()), true, null);
        }
    }

    /** The start directory of the file dialog: the one a file Uri stands for, else the dialog's own. */
    @Nullable
    private static File startFor(@Nullable Uri uri) {
        return uri != null && "file".equals(uri.getScheme()) && uri.getPath() != null ? new File(uri.getPath()) : null;
    }
}
