package shiroikuma.doksho;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 白い熊 読書 UI — every setting of the fork's UI page, with its default. One SharedPreferences file
 * ({@link #PREFS}) holds them all; it is exactly what the Export / Import "UI" category carries.
 *
 * <p>The defaults are the house black-yellow look: pure {@code #000000} grounds, pure
 * {@code #FFFF00} ink and borders — never a theme-derived near-black or amber.
 *
 * <p>Readers call the static getters; the page writes through {@link #set}, which bumps
 * {@link #stamp()} so every skinned window knows to repaint.
 */
public final class DokshoUi {

    public static final String PREFS = "doksho_ui";

    public static final int BLACK = 0xFF000000;
    public static final int YELLOW = 0xFFFFFF00;
    public static final int YELLOW_DIM = 0xFFC8C800;
    /** The colours that carry meaning — written once, here; each is the default of a settable role. */
    public static final int WARN_DEFAULT = 0xFFFF5252;
    public static final int GREEN = 0xFF00A550;
    public static final int BLUE_DEEP = 0xFF0066FF;
    public static final int BLUE_SKY = 0xFF00B0FF;
    public static final int ORANGE = 0xFFFF8000;
    public static final int ROSE = 0xFFFF3D7F;
    public static final int RED = 0xFFFF0000;
    public static final int SWITCH_OFF_DEFAULT = 0xFF8C8C00;
    public static final int HANDLE_DEFAULT = 0xFF1E4BD2;

    // ---- keys ------------------------------------------------------------------------------------

    /** Fork behaviour: paint the whole app in these colours (off = upstream's own look). */
    public static final String SKIN = "skin_enabled";

    public static final String C_BG = "c_bg";
    public static final String C_TEXT = "c_text";
    public static final String C_TEXT2 = "c_text2";
    public static final String C_ACCENT = "c_accent";
    public static final String C_BOX_BORDER = "c_box_border";

    public static final String C_BAR_BG = "c_bar_bg";
    public static final String C_BAR_FG = "c_bar_fg";

    public static final String C_DLG_BG = "c_dlg_bg";
    public static final String C_DLG_TEXT = "c_dlg_text";
    public static final String C_DLG_BORDER = "c_dlg_border";

    /** Switches (black-yellow skill): on is the accent, off its own opaque darker yellow. */
    public static final String C_SWITCH_OFF = "c_switch_off";

    // ---- item roles: each follows the role it is derived from until it is set by itself -----------
    public static final String C_LINK = "c_link";
    public static final String C_ICON = "c_icon";
    public static final String C_FIELD_TEXT = "c_field_text";
    public static final String C_FIELD_HINT = "c_field_hint";
    public static final String C_FIELD_LINE = "c_field_line";
    public static final String C_WARN = "c_warn";
    public static final String C_BTN_TEXT = "c_btn_text";
    public static final String C_BTN_FRAME = "c_btn_frame";
    public static final String C_BTN_MAIN = "c_btn_main";
    public static final String C_BTN_DELETE = "c_btn_delete";
    public static final String C_BAR_ICON = "c_bar_icon";
    public static final String C_PROGRESS = "c_progress";
    public static final String C_DLG_TEXT2 = "c_dlg_text2";
    public static final String C_DLG_BTN_TEXT = "c_dlg_btn_text";
    public static final String C_DLG_BTN_FRAME = "c_dlg_btn_frame";
    public static final String C_DLG_BTN_MAIN = "c_dlg_btn_main";
    public static final String C_DLG_ICON = "c_dlg_icon";
    public static final String C_TOAST_BG = "c_toast_bg";
    public static final String C_TOAST_TEXT = "c_toast_text";
    public static final String C_TOAST_FRAME = "c_toast_frame";
    public static final String C_SWITCH_ON = "c_switch_on";
    public static final String C_CHECK = "c_check";
    public static final String C_SLIDER = "c_slider";
    public static final String C_MENU_TEXT = "c_menu_text";
    public static final String C_MENU_FRAME = "c_menu_frame";
    public static final String C_MENU_DIVIDER = "c_menu_divider";
    public static final String C_ROLE_VIEW = "c_role_view";
    public static final String C_PAGE_TITLE = "c_page_title";
    public static final String C_PAGE_HEADING = "c_page_heading";
    public static final String C_PAGE_LABEL = "c_page_label";
    public static final String C_PAGE_NOTE = "c_page_note";
    public static final String C_PAGE_RULE = "c_page_rule";
    public static final String C_PAGE_DIVIDER = "c_page_divider";
    public static final String C_CHIP_FRAME = "c_chip_frame";
    public static final String C_CHIP_TEXT = "c_chip_text";
    public static final String C_SEC_BASE = "c_sec_base";
    public static final String C_SEC_CONTROLS = "c_sec_controls";
    public static final String C_SEC_WORDS = "c_sec_words";
    public static final String C_SEC_FRAME = "c_sec_frame";
    public static final String C_SEC_REACH = "c_sec_reach";
    public static final String C_SEC_WARNING = "c_sec_warning";
    public static final String C_SEC_FLASH = "c_sec_flash";
    public static final String C_SEL_HANDLE = "c_sel_handle";
    /** Icon roles of menus, lists and the UI page — each icon coloured by what its row does. */
    public static final String C_ROLE_CONNECT = "c_role_connect";
    public static final String C_ROLE_MESSAGE = "c_role_message";
    public static final String C_ROLE_CONTACT = "c_role_contact";
    public static final String C_ROLE_SHARE = "c_role_share";
    public static final String C_ROLE_BLOCK = "c_role_block";
    public static final String C_ROLE_DELETE = "c_role_delete";

    /** The filter look (shiroikuma.doksho.filter.FilterStyle): the field, count, row, badge, fold-under and the meaning colours. */
    public static final String C_FL_FIELD_FRAME = "c_fl_field_frame";
    public static final String C_FL_FIELD_TEXT = "c_fl_field_text";
    public static final String C_FL_FIELD_HINT = "c_fl_field_hint";
    public static final String C_FL_COUNT_FOUND = "c_fl_count_found";
    public static final String C_FL_COUNT_TOTAL = "c_fl_count_total";
    public static final String C_FL_CLEAR_ALL = "c_fl_clear_all";
    public static final String C_FL_BASE = "c_fl_base";
    public static final String C_FL_BADGE_GROUND = "c_fl_badge_ground";
    public static final String C_FL_BADGE_TEXT = "c_fl_badge_text";
    public static final String C_FL_PANEL_FRAME = "c_fl_panel_frame";
    public static final String C_FL_PANEL_GROUND = "c_fl_panel_ground";
    public static final String C_FL_HELP = "c_fl_help";
    public static final String C_FL_DROP_MARK = "c_fl_drop_mark";
    public static final String C_FL_GREEN = "c_fl_green";
    public static final String C_FL_RED = "c_fl_red";
    public static final String C_FL_ORANGE = "c_fl_orange";
    public static final String C_FL_BLUE = "c_fl_blue";
    public static final String C_FL_LIGHT_BLUE = "c_fl_light_blue";
    public static final String C_FL_ROSE = "c_fl_rose";
    public static final String C_FL_VIOLET = "c_fl_violet";
    // the file dialog (shiroikuma.doksho.files)
    public static final String C_FD_SAVE = "c_fd_save";
    public static final String C_FD_DIRECTORY = "c_fd_directory";
    public static final String C_FD_OPEN = "c_fd_open";
    public static final String C_FD_NAME = "c_fd_name";
    public static final String C_FD_TOOL = "c_fd_tool";
    public static final String C_FD_STAND_BACK = "c_fd_stand_back";
    public static final String C_FD_MARK = "c_fd_mark";
    public static final String C_FD_ROW_LINE = "c_fd_row_line";
    public static final String C_FD_GRIP = "c_fd_grip";
    public static final String C_FD_TAGS = "c_fd_tags";
    public static final String C_FD_SIGN_NAME = "c_fd_sign_name";
    public static final String C_FD_SIGN_REGEX = "c_fd_sign_regex";
    public static final String C_FD_HELP = "c_fd_help";
    // the share dialog and the editor of its pills (shiroikuma.doksho.share)
    public static final String C_SH_FRAME = "c_sh_frame";
    public static final String C_SH_NAME = "c_sh_name";
    public static final String C_SH_ADD = "c_sh_add";
    public static final String C_SH_COUNT = "c_sh_count";
    public static final String C_SH_COUNT_GROUND = "c_sh_count_ground";
    public static final String C_SH_GRIP = "c_sh_grip";
    public static final String C_SH_TILE = "c_sh_tile";
    public static final String C_SH_CHOSEN = "c_sh_chosen";
    public static final String C_SH_CAUTION = "c_sh_caution";
    public static final int VIOLET = 0xFFB070FF;

    /** The UI page's section order and the sections left open (comma lists of section keys). */
    public static final String PAGE_ORDER = "page_order";
    public static final String PAGE_OPEN = "page_open";

    public static final String BOX_BORDER_W = "box_border_w";   // tenths of a dp
    public static final String BOX_RADIUS = "box_radius";       // dp
    public static final String DLG_BORDER_W = "dlg_border_w";   // tenths of a dp
    public static final String DLG_RADIUS = "dlg_radius";       // dp

    public static final String FONT_FAMILY = "font_family";     // "" = system, else a DokshoFonts id
    public static final String FONT_WEIGHT = "font_weight";     // 100..900
    public static final String FONT_SCALE = "font_scale";       // percent

    public static final String HEAD_FONT_FAMILY = "head_font_family";
    public static final String HEAD_FONT_WEIGHT = "head_font_weight";
    public static final String HEAD_FONT_SIZE = "head_font_size"; // sp, the UI page's own headings

    /** Reader night mode (DokshoNight): the duotone's ends and how strongly it replaces the inversion. */
    public static final String C_NIGHT_TEXT = "c_night_text";
    public static final String C_NIGHT_BG = "c_night_bg";
    public static final String NIGHT_STRENGTH = "night_strength"; // percent, 0 = Librera's own
    public static final String NIGHT_SUN_BUTTON = "night_sun_button"; // Librera's sun / moon button in the reader's toolbar
    public static final String PAPER_PICTURE = "paper_picture"; // Librera's paper picture over the pages of Book mode
    public static final String NIGHT_BY = "night_by"; // the black-yellow night mode: full duotone, page levels

    /** Reading (DokshoPaging): the colour around the page, and book mode's edge scrolling. */
    public static final String C_PAGE_SURROUND = "c_page_surround";
    public static final String EDGE_PAGING = "edge_paging";
    /** Scroll mode (DokshoPaging.scrollLimitsX): sideways panning stops at the page's edges. */
    public static final String SCROLL_EDGES = "scroll_edges";
    /** Set once books have been switched to Scroll mode (the film) as the fork's default. */
    public static final String FILM_DEFAULT_DONE = "film_default_done";

    /** PDF tools (shiroikuma.doksho.annot): the last tool, and each tool's options. */
    public static final String ANNOT_TOOL = "annot_tool";
    public static final String ANNOT_PEN_COLOR = "annot_pen_color";
    public static final String ANNOT_PEN_WIDTH = "annot_pen_width";       // tenths of a point
    public static final String ANNOT_PEN_OPACITY = "annot_pen_opacity";   // percent
    public static final String ANNOT_PEN_FINGER = "annot_pen_finger";     // a finger draws (off: stylus only)
    public static final String ANNOT_ERASER_SIZE = "annot_eraser_size";   // dp, the circle's radius
    public static final String ANNOT_ERASE_INK = "annot_erase_ink";
    public static final String ANNOT_ERASE_TEXT = "annot_erase_text";
    public static final String ANNOT_ERASE_OTHER = "annot_erase_other";
    public static final String ANNOT_TEXT_FONT = "annot_text_font";       // 0 sans, 1 serif, 2 mono
    public static final String ANNOT_TEXT_SIZE = "annot_text_size";       // points
    public static final String ANNOT_TEXT_COLOR = "annot_text_color";
    public static final String ANNOT_TEXT_FONT_FILE = "annot_text_font_file"; // a TrueType / OpenType file; "" = ANNOT_TEXT_FONT
    public static final String ANNOT_FORM_FONT = "annot_form_font";
    public static final String ANNOT_FORM_SIZE = "annot_form_size";       // points, 0 = fit the field
    public static final String ANNOT_FORM_COLOR = "annot_form_color";
    public static final String ANNOT_FORM_OWN = "annot_form_own";         // keep the field's own style
    public static final String ANNOT_FORM_FONT_FILE = "annot_form_font_file"; // a TrueType / OpenType file; "" = ANNOT_FORM_FONT

    /** Colour-picker memory: the last colours chosen, newest first, comma-separated ARGB ints. */
    public static final String RECENT_COLORS = "recent_colors";
    public static final int MAX_RECENT = 8;

    private static final List<Setting> ALL = new ArrayList<>();

    /** A default worked out from other roles, so an item follows its parent until it is set by itself. */
    interface Def {
        int get();
    }

    private static Def of(final String parent) {
        return () -> i(parent);
    }

    /** {@code f} of the way from the role {@code from} to the role {@code to}, opaque. */
    private static Def mix(final String from, final String to, final float f) {
        return () -> DokshoTheme.mix(i(from), i(to), f);
    }

    /** A setting's key, kind and default — the page, reset and export all read this one table. */
    public static final class Setting {
        public final String key;
        public final boolean isBool;
        public final boolean isString;
        public final int defInt;
        public final boolean defBool;
        public final String defString;
        /** A colour role's default when it is derived from other roles; null for a plain value. */
        Def def;

        Setting(String key, Def def) {
            this(key, 0);
            this.def = def;
        }

        Setting(String key, int def) {
            this.key = key;
            this.isBool = false;
            this.isString = false;
            this.defInt = def;
            this.defBool = false;
            this.defString = null;
        }

        Setting(String key, boolean def) {
            this.key = key;
            this.isBool = true;
            this.isString = false;
            this.defInt = 0;
            this.defBool = def;
            this.defString = null;
        }

        Setting(String key, String def) {
            this.key = key;
            this.isBool = false;
            this.isString = true;
            this.defInt = 0;
            this.defBool = false;
            this.defString = def;
        }
    }

    static {
        ALL.add(new Setting(SKIN, true));

        ALL.add(new Setting(C_BG, BLACK));
        ALL.add(new Setting(C_TEXT, YELLOW));
        ALL.add(new Setting(C_TEXT2, YELLOW_DIM));
        ALL.add(new Setting(C_ACCENT, YELLOW));
        ALL.add(new Setting(C_BOX_BORDER, YELLOW));

        ALL.add(new Setting(C_BAR_BG, BLACK));
        ALL.add(new Setting(C_BAR_FG, YELLOW));

        ALL.add(new Setting(C_DLG_BG, BLACK));
        ALL.add(new Setting(C_DLG_TEXT, YELLOW));
        ALL.add(new Setting(C_DLG_BORDER, YELLOW));

        ALL.add(new Setting(C_SWITCH_OFF, SWITCH_OFF_DEFAULT));
        // menu icon roles — the defaults settled on 2026-11-23 (heavy green, heavy blue, light blue, rose)
        ALL.add(new Setting(C_ROLE_VIEW, of(C_ACCENT)));
        ALL.add(new Setting(C_ROLE_CONNECT, GREEN));
        ALL.add(new Setting(C_ROLE_MESSAGE, BLUE_DEEP));
        ALL.add(new Setting(C_ROLE_CONTACT, BLUE_SKY));
        ALL.add(new Setting(C_ROLE_SHARE, ORANGE));
        ALL.add(new Setting(C_ROLE_BLOCK, ROSE));
        ALL.add(new Setting(C_ROLE_DELETE, RED));

        ALL.add(new Setting(C_LINK, of(C_ACCENT)));
        ALL.add(new Setting(C_ICON, of(C_ACCENT)));
        ALL.add(new Setting(C_FIELD_TEXT, of(C_TEXT)));
        ALL.add(new Setting(C_FIELD_HINT, of(C_TEXT2)));
        ALL.add(new Setting(C_FIELD_LINE, of(C_ACCENT)));
        ALL.add(new Setting(C_WARN, WARN_DEFAULT));
        ALL.add(new Setting(C_BTN_TEXT, of(C_TEXT)));
        ALL.add(new Setting(C_BTN_FRAME, of(C_BOX_BORDER)));
        ALL.add(new Setting(C_BTN_MAIN, of(C_BTN_FRAME)));
        ALL.add(new Setting(C_BTN_DELETE, of(C_ROLE_DELETE)));
        ALL.add(new Setting(C_BAR_ICON, of(C_BAR_FG)));
        ALL.add(new Setting(C_PROGRESS, of(C_ACCENT)));
        ALL.add(new Setting(C_DLG_TEXT2, mix(C_DLG_BG, C_DLG_TEXT, 0.78f)));
        ALL.add(new Setting(C_DLG_BTN_TEXT, of(C_DLG_TEXT)));
        ALL.add(new Setting(C_DLG_BTN_FRAME, of(C_DLG_BORDER)));
        ALL.add(new Setting(C_DLG_BTN_MAIN, of(C_DLG_BTN_FRAME)));
        ALL.add(new Setting(C_DLG_ICON, of(C_DLG_BORDER)));
        ALL.add(new Setting(C_TOAST_BG, of(C_DLG_BG)));
        ALL.add(new Setting(C_TOAST_TEXT, of(C_DLG_TEXT)));
        ALL.add(new Setting(C_TOAST_FRAME, of(C_DLG_BORDER)));
        ALL.add(new Setting(C_SWITCH_ON, of(C_ACCENT)));
        ALL.add(new Setting(C_CHECK, of(C_ACCENT)));
        ALL.add(new Setting(C_SLIDER, of(C_ACCENT)));
        ALL.add(new Setting(C_MENU_TEXT, of(C_DLG_TEXT)));
        ALL.add(new Setting(C_MENU_FRAME, of(C_DLG_BORDER)));
        ALL.add(new Setting(C_MENU_DIVIDER, mix(C_DLG_BG, C_ACCENT, 0.7f)));
        ALL.add(new Setting(C_PAGE_TITLE, of(C_TEXT)));
        ALL.add(new Setting(C_PAGE_HEADING, of(C_TEXT)));
        ALL.add(new Setting(C_PAGE_LABEL, of(C_TEXT)));
        ALL.add(new Setting(C_PAGE_NOTE, of(C_TEXT2)));
        ALL.add(new Setting(C_PAGE_RULE, of(C_TEXT2)));
        ALL.add(new Setting(C_PAGE_DIVIDER, mix(C_BG, C_ACCENT, 0.7f)));
        ALL.add(new Setting(C_CHIP_FRAME, of(C_ACCENT)));
        ALL.add(new Setting(C_CHIP_TEXT, of(C_ACCENT)));
        // the seven section-icon colours, each with one meaning
        ALL.add(new Setting(C_SEC_BASE, of(C_ACCENT)));
        ALL.add(new Setting(C_SEC_CONTROLS, GREEN));
        ALL.add(new Setting(C_SEC_WORDS, BLUE_SKY));
        ALL.add(new Setting(C_SEC_FRAME, BLUE_DEEP));
        ALL.add(new Setting(C_SEC_REACH, ORANGE));
        ALL.add(new Setting(C_SEC_WARNING, RED));
        ALL.add(new Setting(C_SEC_FLASH, ROSE));
        ALL.add(new Setting(C_SEL_HANDLE, HANDLE_DEFAULT));
        // the filter look — each follows the role it is drawn like until it is set by itself
        ALL.add(new Setting(C_FL_FIELD_FRAME, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_FIELD_TEXT, of(C_FIELD_TEXT)));
        ALL.add(new Setting(C_FL_FIELD_HINT, of(C_FIELD_HINT)));
        ALL.add(new Setting(C_FL_COUNT_FOUND, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_COUNT_TOTAL, of(C_TEXT2)));
        ALL.add(new Setting(C_FL_CLEAR_ALL, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_BASE, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_BADGE_GROUND, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_BADGE_TEXT, of(C_BG)));
        ALL.add(new Setting(C_FL_PANEL_FRAME, of(C_BOX_BORDER)));
        ALL.add(new Setting(C_FL_PANEL_GROUND, of(C_BG)));
        ALL.add(new Setting(C_FL_HELP, of(C_TEXT2)));
        ALL.add(new Setting(C_FL_DROP_MARK, of(C_ACCENT)));
        ALL.add(new Setting(C_FL_GREEN, GREEN));
        ALL.add(new Setting(C_FL_RED, RED));
        ALL.add(new Setting(C_FL_ORANGE, ORANGE));
        ALL.add(new Setting(C_FL_BLUE, BLUE_DEEP));
        ALL.add(new Setting(C_FL_LIGHT_BLUE, BLUE_SKY));
        ALL.add(new Setting(C_FL_ROSE, ROSE));
        ALL.add(new Setting(C_FL_VIOLET, VIOLET));
        // the file dialog — each follows the role it is drawn like until it is set by itself
        ALL.add(new Setting(C_FD_SAVE, of(C_FL_ORANGE)));
        ALL.add(new Setting(C_FD_DIRECTORY, of(C_FL_BLUE)));
        ALL.add(new Setting(C_FD_OPEN, of(C_FL_LIGHT_BLUE)));
        ALL.add(new Setting(C_FD_NAME, of(C_FL_LIGHT_BLUE)));
        ALL.add(new Setting(C_FD_TOOL, of(C_ACCENT)));
        ALL.add(new Setting(C_FD_STAND_BACK, mix(C_DLG_BG, C_DLG_TEXT, 0.5f)));
        ALL.add(new Setting(C_FD_MARK, of(C_ACCENT)));
        ALL.add(new Setting(C_FD_ROW_LINE, mix(C_DLG_BG, C_ACCENT, 0.3f)));
        ALL.add(new Setting(C_FD_GRIP, of(C_ACCENT)));
        ALL.add(new Setting(C_FD_TAGS, of(C_FL_LIGHT_BLUE)));
        ALL.add(new Setting(C_FD_SIGN_NAME, of(C_FL_ROSE)));
        ALL.add(new Setting(C_FD_SIGN_REGEX, of(C_FL_ORANGE)));
        ALL.add(new Setting(C_FD_HELP, of(C_FL_BLUE)));
        // the share dialog — the same way
        ALL.add(new Setting(C_SH_FRAME, of(C_MENU_FRAME)));
        ALL.add(new Setting(C_SH_NAME, of(C_MENU_TEXT)));
        ALL.add(new Setting(C_SH_ADD, of(C_ROLE_SHARE)));
        ALL.add(new Setting(C_SH_COUNT, of(C_TEXT2)));
        ALL.add(new Setting(C_SH_COUNT_GROUND, of(C_DLG_BG)));
        ALL.add(new Setting(C_SH_GRIP, of(C_ACCENT)));
        ALL.add(new Setting(C_SH_TILE, of(C_MENU_DIVIDER)));
        ALL.add(new Setting(C_SH_CHOSEN, of(C_ACCENT)));
        ALL.add(new Setting(C_SH_CAUTION, of(C_FL_ORANGE)));
        for (shiroikuma.doksho.filter.FilterStyle.Measure m : shiroikuma.doksho.filter.FilterStyle.MEASURES) {
            ALL.add(new Setting(m.key, m.stored()));
        }

        ALL.add(new Setting(PAGE_ORDER, ""));
        ALL.add(new Setting(PAGE_OPEN, ""));

        ALL.add(new Setting(BOX_BORDER_W, 15));
        ALL.add(new Setting(BOX_RADIUS, 12));
        ALL.add(new Setting(DLG_BORDER_W, 20));
        ALL.add(new Setting(DLG_RADIUS, 8));

        ALL.add(new Setting(FONT_FAMILY, ""));
        ALL.add(new Setting(FONT_WEIGHT, 400));
        ALL.add(new Setting(FONT_SCALE, 100));

        ALL.add(new Setting(HEAD_FONT_FAMILY, ""));
        ALL.add(new Setting(HEAD_FONT_WEIGHT, 700));
        ALL.add(new Setting(HEAD_FONT_SIZE, 20));

        ALL.add(new Setting(C_NIGHT_TEXT, YELLOW));
        ALL.add(new Setting(C_NIGHT_BG, BLACK));
        ALL.add(new Setting(NIGHT_STRENGTH, 100));
        ALL.add(new Setting(NIGHT_BY, false));
        ALL.add(new Setting(NIGHT_SUN_BUTTON, false));
        ALL.add(new Setting(PAPER_PICTURE, false));

        ALL.add(new Setting(C_PAGE_SURROUND, BLACK));
        ALL.add(new Setting(EDGE_PAGING, true));
        ALL.add(new Setting(SCROLL_EDGES, true));
        ALL.add(new Setting(FILM_DEFAULT_DONE, false));

        ALL.add(new Setting(ANNOT_TOOL, 0));
        ALL.add(new Setting(ANNOT_PEN_COLOR, HANDLE_DEFAULT));
        ALL.add(new Setting(ANNOT_PEN_WIDTH, 15));
        ALL.add(new Setting(ANNOT_PEN_OPACITY, 100));
        ALL.add(new Setting(ANNOT_PEN_FINGER, true));
        ALL.add(new Setting(ANNOT_ERASER_SIZE, 12));
        ALL.add(new Setting(ANNOT_ERASE_INK, true));
        ALL.add(new Setting(ANNOT_ERASE_TEXT, true));
        ALL.add(new Setting(ANNOT_ERASE_OTHER, true));
        ALL.add(new Setting(ANNOT_TEXT_FONT, 0));
        ALL.add(new Setting(ANNOT_TEXT_SIZE, 12));
        ALL.add(new Setting(ANNOT_TEXT_COLOR, BLACK));
        ALL.add(new Setting(ANNOT_TEXT_FONT_FILE, ""));
        ALL.add(new Setting(ANNOT_FORM_FONT, 0));
        ALL.add(new Setting(ANNOT_FORM_SIZE, 0));
        ALL.add(new Setting(ANNOT_FORM_COLOR, BLACK));
        ALL.add(new Setting(ANNOT_FORM_OWN, false));
        ALL.add(new Setting(ANNOT_FORM_FONT_FILE, ""));
    }

    private static SharedPreferences sp;
    private static volatile int stamp = 1;

    private DokshoUi() {
    }

    public static void init(@NonNull Context context) {
        if (sp == null) {
            sp = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        }
    }

    private static SharedPreferences sp() {
        return sp;
    }

    @NonNull
    public static List<Setting> settings() {
        return ALL;
    }

    private static final java.util.HashMap<String, Setting> BY_KEY = new java.util.HashMap<>();

    private static Setting find(String key) {
        if (BY_KEY.isEmpty()) {
            synchronized (BY_KEY) {
                for (Setting s : ALL) BY_KEY.put(s.key, s);
            }
        }
        Setting s = BY_KEY.get(key);
        if (s == null) throw new IllegalArgumentException("unknown setting " + key);
        return s;
    }

    // ---- read ------------------------------------------------------------------------------------

    public static int i(String key) {
        Setting s = find(key);
        if (s.def != null) {
            return sp() != null && sp().contains(key) ? sp().getInt(key, 0) : s.def.get();
        }
        return sp() == null ? s.defInt : sp().getInt(key, s.defInt);
    }

    /** The value {@code key} has when nothing is stored for it. */
    public static int defaultOf(String key) {
        Setting s = find(key);
        return s.def != null ? s.def.get() : s.defInt;
    }

    /** Whether {@code key} was set by hand (a role that is not follows its default). */
    public static boolean isSet(String key) {
        return sp() != null && sp().contains(key);
    }

    /** Back to its default: one setting. */
    public static void unset(String key) {
        sp().edit().remove(key).apply();
        changed();
    }

    /** Back to their defaults: every colour role, nothing else. */
    public static void resetColours() {
        SharedPreferences.Editor e = sp().edit();
        for (Setting s : ALL) {
            if (s.key.startsWith("c_")) e.remove(s.key);
        }
        e.commit();
        changed();
    }

    public static boolean b(String key) {
        Setting s = find(key);
        return sp() == null ? s.defBool : sp().getBoolean(key, s.defBool);
    }

    @NonNull
    public static String s(String key) {
        Setting s = find(key);
        String v = sp() == null ? s.defString : sp().getString(key, s.defString);
        return v == null ? "" : v;
    }

    public static boolean skin() {
        return b(SKIN);
    }

    /** Monotonic change counter: a skinned window repaints when the stamp it painted with is stale. */
    public static int stamp() {
        return stamp;
    }

    // ---- write -----------------------------------------------------------------------------------

    public static void set(String key, int value) {
        sp().edit().putInt(key, value).apply();
        changed();
    }

    public static void set(String key, boolean value) {
        sp().edit().putBoolean(key, value).apply();
        changed();
    }

    public static void set(String key, String value) {
        sp().edit().putString(key, value).apply();
        changed();
    }

    /** Back to the house defaults — every setting, the colour memory kept. */
    public static void reset() {
        SharedPreferences.Editor e = sp().edit();
        for (Setting s : ALL) e.remove(s.key);
        shiroikuma.doksho.filter.FilterLookPrefs.clearAll(e, sp());
        e.commit();
        changed();
    }

    public static void changed() {
        stamp++;
    }

    // ---- colour memory ---------------------------------------------------------------------------

    /** The one-click swatches: remembered colours newest first, topped up with the house colours. */
    @NonNull
    public static List<Integer> recentColors() {
        LinkedHashSet<Integer> out = new LinkedHashSet<>();
        String raw = sp() == null ? "" : sp().getString(RECENT_COLORS, "");
        if (raw != null) {
            for (String part : raw.split(",")) {
                try {
                    if (!part.trim().isEmpty()) out.add((int) Long.parseLong(part.trim()));
                } catch (NumberFormatException ignored) {
                    // a damaged entry just drops out
                }
            }
        }
        out.add(BLACK);
        out.add(YELLOW);
        out.add(Color.WHITE);
        out.add(YELLOW_DIM);
        List<Integer> list = new ArrayList<>(out);
        return list.size() > MAX_RECENT ? list.subList(0, MAX_RECENT) : list;
    }

    public static void rememberColor(int color) {
        LinkedHashSet<Integer> out = new LinkedHashSet<>();
        out.add(color);
        String raw = sp().getString(RECENT_COLORS, "");
        if (raw != null) {
            for (String part : raw.split(",")) {
                try {
                    if (!part.trim().isEmpty()) out.add((int) Long.parseLong(part.trim()));
                } catch (NumberFormatException ignored) {
                    // skip
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Integer c : out) {
            if (n++ >= MAX_RECENT) break;
            if (sb.length() > 0) sb.append(',');
            sb.append(c);
        }
        sp().edit().putString(RECENT_COLORS, sb.toString()).apply();
    }

    // ---- derived ---------------------------------------------------------------------------------

    public static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    /** A border width setting (tenths of a dp) in pixels; 0 stays 0. */
    public static int borderPx(Context c, String key) {
        int tenths = i(key);
        if (tenths <= 0) return 0;
        return Math.max(1, Math.round(dp(c, tenths / 10f)));
    }
}
