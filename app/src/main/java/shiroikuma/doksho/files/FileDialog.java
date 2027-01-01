package shiroikuma.doksho.files;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foobnix.pdf.info.R;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import shiroikuma.doksho.DokshoTheme;
import shiroikuma.doksho.DokshoUi;
import shiroikuma.doksho.DokshoViews;
import shiroikuma.doksho.filter.FilterHead;
import shiroikuma.doksho.filter.FilterModel;

/**
 * The one file dialog — saving a file, opening one, choosing a directory — almost of page size: the
 * form of the black-yellow-theme skill, “File dialog”, as in 白い熊 書類管理 ({@code SkSaveDialog.kt}).
 *
 * <p>From the top: a head that says what is being done and what for; the line of tools (search, order,
 * look, hidden ones); the search while one runs; the path, whose first step opens the places; the
 * storage bar; the filters of a search; the list in a box of its own; the name, when a file is saved;
 * Cancel and the main pill, which repeats the icon of the head. Menus, the info and the panel of all
 * tags lie over the content, inside the frame; Back closes them first.
 *
 * <p>The same without the head, the frame and the foot is the Directories tab ({@link Mode#BROWSE}, 白い熊,
 * 2027-01-01): {@link #view()} stands in the page, a tap opens the book, a long press brings its menu, and
 * {@link Browser} does what is the tab's own.
 */
public final class FileDialog {

    public enum Mode {
        SAVE, OPEN, DIRECTORY, BROWSE
    }

    /** What the Directories tab does with what is in the list. */
    public interface Browser {
        /** The directory now shown. */
        void onAt(@NonNull File dir);

        void onBook(@NonNull File book);

        void onBookMenu(@NonNull File book);

        void onFavourite(@NonNull File file, boolean now);

        /** The favourites and the books read to the end, by path; asked for off the main thread. */
        @NonNull
        Set<String> favourites();

        @NonNull
        Set<String> readBooks();

        boolean isShown(@NonNull File file);

        /** A file waits to be pasted. */
        boolean isPasting();

        void onPaste(@NonNull File dir);

        void onDelete(@NonNull File dir);

        void onNewText(@NonNull File dir);

        void onAsBook(@NonNull File dir, @NonNull List<File> pictures);

        boolean isHidingRead();

        void setHidingRead(boolean hide);

        boolean isAllShown();

        void setAllShown(boolean all);

        void onAddStorage();

        /** The storages that were added: what each is called, and its path or address. */
        @NonNull
        List<String[]> storages();

        void onStorage(@NonNull String address);

        void onForget(@NonNull String address);
    }

    public interface OnFile {
        void on(@NonNull File file);
    }

    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int LIST_HEAD = 48;
    private static final long TYPING_PAUSE = 150;

    private static final String[] ORDERS = {"name", "newest", "largest", "kind"};
    private static final int[] ORDER_WORDS = {R.string.doksho_fd_order_name, R.string.doksho_fd_order_newest,
            R.string.doksho_fd_order_largest, R.string.doksho_fd_order_kind};
    private static final int[] ORDER_ICONS = {R.drawable.doksho_fd_order_name, R.drawable.doksho_fd_order_newest,
            R.drawable.doksho_fd_order_size, R.drawable.doksho_fd_order_kind};
    private static final String[] LOOKS = {"columns", "single", "compact", "tiles", "large"};
    private static final int[] LOOK_WORDS = {R.string.doksho_fd_look_columns, R.string.doksho_fd_look_single,
            R.string.doksho_fd_look_compact, R.string.doksho_fd_look_tiles, R.string.doksho_fd_look_large};
    private static final int[] LOOK_ICONS = {R.drawable.doksho_fd_look_columns, R.drawable.doksho_fd_look_list,
            R.drawable.doksho_fd_look_compact, R.drawable.doksho_fd_look_tiles, R.drawable.doksho_fd_look_large};

    private final Activity a;
    private final Mode mode;
    private final String purpose;
    private final Set<String> exts = new LinkedHashSet<>();
    private final OnFile onFile;
    private final String use;
    private Dialog dialog;
    @Nullable
    private Browser browser;

    // the state
    private File dir;
    private String order;
    private String look;
    private boolean hidden;
    @Nullable
    private File marked;
    private boolean searchOn;
    private String query = "";
    private boolean regex;
    private final Set<String> chips = new LinkedHashSet<>();
    @Nullable
    private SearchSession session;
    private final ExecutorService reader = Executors.newSingleThreadExecutor();
    private int reading;
    /** The directory whose entries are in the list. */
    @Nullable
    private File shownDir;
    private boolean keyboard;
    private boolean wasFiltering;
    /** A search has brought something to show in the filters. */
    private boolean filtersReady;

    // the views
    private Shell shell;
    private FrameLayout panel;
    private LinearLayout body;
    private FrameLayout overlay;
    private LinearLayout head;
    private View headDivider;
    private LinearLayout top;
    private LinearLayout tools;
    private ImageView searchTool;
    private ImageView orderTool;
    private ImageView lookTool;
    private ImageView hiddenTool;
    private SearchView search;
    private LinearLayout pathBox;
    private LinearLayout crumbs;
    private HorizontalScrollView crumbScroll;
    private LinearLayout storage;
    private StorageBar storageBar;
    private TextView storageText;
    private FilterHead filters;
    private TextView count;
    private RecyclerView list;
    private GridLayoutManager grid;
    private ListView.Adapter adapter;
    private LinearLayout foot;
    private TextView nameLabel;
    private LinearLayout nameBox;
    private EditText name;
    private TextView mainPill;
    @Nullable
    private SearchView.Card openCard;
    @Nullable
    private View menuAnchor;

    private final Runnable runSearch = this::searchNow;

    // the tab: where each directory stood when it was left, and where to go once the list is there
    private final Map<File, Integer> stood = new HashMap<>();
    private int goTo = -1;
    private List<File> pictures = new ArrayList<>();
    private ImageView moreTool;

    /**
     * @param purpose what the file or directory is for: the line under the title
     * @param start   the directory to begin in, or null for the one the dialog was used in last
     * @param name    the name to save under; only for {@link Mode#SAVE}
     * @param exts    the endings that can be taken, without the dot; for a file to save the one it gets
     */
    public FileDialog(@NonNull Activity a, @NonNull Mode mode, @NonNull String purpose, @Nullable File start,
                      @Nullable String name, @NonNull String[] exts, @NonNull OnFile onFile) {
        this.a = a;
        this.mode = mode;
        this.purpose = purpose;
        this.onFile = onFile;
        boolean pictures = mode == Mode.OPEN && exts.length > 0;
        for (String e : exts) {
            String bare = (e.startsWith(".") ? e.substring(1) : e).toLowerCase(Locale.ROOT);
            this.exts.add(bare);
            pictures &= FileEntry.isPictureOrVideo(bare);
        }
        use = mode == Mode.SAVE ? "save" : mode == Mode.DIRECTORY ? "directory" : pictures ? "pictures" : "open";
        order = TagStore.order(a);
        look = TagStore.look(a, use);
        hidden = TagStore.hidden(a);
        dir = begin(start);
        build(name == null ? "" : name);
    }

    /** The Directories tab: no dialog, but {@link #view()} in the page. */
    public FileDialog(@NonNull Activity a, @NonNull File start, @NonNull Browser browser) {
        this.a = a;
        this.mode = Mode.BROWSE;
        this.purpose = "";
        this.onFile = f -> { };
        this.browser = browser;
        use = "browse";
        order = TagStore.order(a);
        look = TagStore.look(a, use);
        hidden = browser.isAllShown();
        dir = begin(start);
        build("");
        open(dir);
    }

    @NonNull
    public View view() {
        return shell;
    }

    @NonNull
    public File directory() {
        return dir;
    }

    /** The tab goes there; where it is there already, the list is read again. */
    public void go(@NonNull File d) {
        if (d.equals(dir)) {
            refresh();
            return;
        }
        open(d);
    }

    /** Reads the list again in its place. */
    public void refresh() {
        if (!isSearching()) readDirectory();
    }

    /** Back in the tab: what lies over the list, then the search, then the directory above. */
    public boolean back() {
        if (closeOverlay()) return true;
        if (searchOn) {
            endSearch();
            return true;
        }
        File root = Places.of(a, dir).root;
        File above = dir.getParentFile();
        if (above == null || dir.equals(root)) return false;
        openAgain(above);
        return true;
    }

    public void setKeyboard(boolean open) {
        if (keyboard == open) return;
        keyboard = open;
        shell.post(this::updateRoom);
    }

    /** The tab's view is gone for good. */
    public void close() {
        if (session != null) session.close();
        session = null;
        reader.shutdownNow();
    }

    private boolean isBrowse() {
        return mode == Mode.BROWSE;
    }

    private File begin(@Nullable File start) {
        File at = start;
        while (at != null && !at.isDirectory()) at = at.getParentFile();
        if (start != null && at != null && !at.getPath().equals("/")) return at;
        List<File> used = TagStore.used(a);
        if (!used.isEmpty()) return used.get(0);
        File downloads = Places.downloads();
        return downloads.isDirectory() ? downloads : android.os.Environment.getExternalStorageDirectory();
    }

    public void show() {
        dialog = new Dialog(a, android.R.style.Theme_Translucent_NoTitleBar) {
            @SuppressWarnings("deprecation")
            @SuppressLint("GestureBackNavigation")
            @Override
            public void onBackPressed() {
                if (!closeOverlay()) super.onBackPressed();
            }
        };
        dialog.setContentView(shell);
        // a tap beside the panel does nothing: a name that was typed is not lost by accident
        dialog.setCanceledOnTouchOutside(false);
        Window w = dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable((DokshoViews.ground() & 0x00FFFFFF) | 0xB3000000));
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams p = w.getAttributes();
            p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(p);
        }
        WindowCompat.setDecorFitsSystemWindows(w, false);
        dialog.show();
        w.setLayout(MATCH, MATCH);
        open(dir);
    }

    // ---- small helpers ---------------------------------------------------------------------------

    private int dp(float v) {
        return Look.dp(a, v);
    }

    private static int role(String key) {
        return DokshoUi.i(key);
    }

    private String word(@StringRes int res) {
        return a.getString(res);
    }

    private static LinearLayout.LayoutParams line(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private static void show(@Nullable View v, boolean shown) {
        if (v == null) return;
        int want = shown ? View.VISIBLE : View.GONE;
        if (v.getVisibility() != want) v.setVisibility(want);
    }

    private LinearLayout linear(int orientation) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(orientation);
        return l;
    }

    private int modeColour() {
        return role(mode == Mode.SAVE ? DokshoUi.C_FD_SAVE : mode == Mode.OPEN ? DokshoUi.C_FD_OPEN : DokshoUi.C_FD_DIRECTORY);
    }

    private int modeIcon() {
        return mode == Mode.SAVE ? R.drawable.doksho_fd_save : mode == Mode.OPEN ? R.drawable.doksho_fd_file
                : R.drawable.doksho_fd_directory;
    }

    private boolean takes(FileEntry e) {
        return !e.dir && (exts.isEmpty() || exts.contains(e.ext));
    }

    // ---- building --------------------------------------------------------------------------------

    private void build(String startName) {
        shell = new Shell(a);
        shell.setTag(DokshoViews.NO_SKIN);
        shell.setClickable(true);
        panel = new FrameLayout(a);
        if (isBrowse()) {
            panel.setBackgroundColor(DokshoViews.ground());
        } else {
            panel.setBackground(Look.box(a, DokshoViews.ground(), role(DokshoUi.C_DLG_BORDER), 3, 24));
            panel.setPadding(dp(3), dp(3), dp(3), dp(3));
            panel.setClipToOutline(true);
        }
        body = linear(LinearLayout.VERTICAL);
        if (!isBrowse()) buildHead();
        top = linear(LinearLayout.VERTICAL);
        body.addView(top, line(MATCH, WRAP));
        buildTools();
        buildSearch();
        buildPath();
        buildStorage();
        buildFilters();
        buildList();
        if (!isBrowse()) buildFoot(startName);
        panel.addView(body, new FrameLayout.LayoutParams(MATCH, MATCH));
        overlay = new FrameLayout(a);
        overlay.setVisibility(View.GONE);
        overlay.setOnClickListener(v -> closeOverlay());
        overlay.setSoundEffectsEnabled(false);
        panel.addView(overlay, new FrameLayout.LayoutParams(MATCH, MATCH));
        shell.addView(panel, new FrameLayout.LayoutParams(MATCH, MATCH));
        // What lies over the content keeps to its place in it, when the keyboard goes for one.
        body.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (overlay.getVisibility() == View.VISIBLE) shell.post(this::placeOverlay);
            if (isFiltering() != wasFiltering) shell.post(this::updateRoom);
        });
        updateTools();
        if (isBrowse()) return; // the page keeps clear of the bars itself
        ViewCompat.setOnApplyWindowInsetsListener(shell, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            keyboard = insets.isVisible(WindowInsetsCompat.Type.ime());
            int m = dp(10);
            shell.setPadding(bars.left + m, bars.top + m, bars.right + m, bars.bottom + m);
            shell.post(this::updateRoom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void buildHead() {
        head = linear(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(16), dp(12), dp(16), dp(12));
        ImageView ring = Look.icon(a, modeIcon(), modeColour());
        ring.setPadding(dp(11), dp(11), dp(11), dp(11));
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(DokshoViews.ground());
        oval.setStroke(dp(2.5f), modeColour());
        ring.setBackground(oval);
        head.addView(ring, line(dp(50), dp(50)));
        LinearLayout texts = linear(LinearLayout.VERTICAL);
        TextView title = DokshoViews.text(a, word(mode == Mode.SAVE ? R.string.doksho_fd_title_save
                : mode == Mode.OPEN ? R.string.doksho_fd_title_open : R.string.doksho_fd_title_directory), 22,
                role(DokshoUi.C_DLG_TEXT), true);
        ViewCompat.setAccessibilityHeading(title, true);
        texts.addView(title);
        TextView what = DokshoViews.text(a, purpose, 14, role(DokshoUi.C_DLG_TEXT2), false);
        what.setMaxLines(2);
        what.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams wl = line(MATCH, WRAP);
        wl.topMargin = dp(2);
        texts.addView(what, wl);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, WRAP, 1f);
        tl.setMarginStart(dp(14));
        head.addView(texts, tl);
        body.addView(head, line(MATCH, WRAP));
        headDivider = new View(a);
        headDivider.setBackgroundColor(role(DokshoUi.C_MENU_DIVIDER));
        body.addView(headDivider, line(MATCH, dp(1)));
    }

    private void buildTools() {
        tools = linear(LinearLayout.HORIZONTAL);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setPadding(dp(18), 0, dp(8), 0);
        TextView where = DokshoViews.text(a, word(mode == Mode.SAVE ? R.string.doksho_fd_where_save
                : isBrowse() ? R.string.folders : R.string.doksho_fd_where_location), 20, role(DokshoUi.C_DLG_TEXT), false);
        where.setMaxLines(1);
        where.setEllipsize(TextUtils.TruncateAt.END);
        tools.addView(where, new LinearLayout.LayoutParams(0, WRAP, 1f));
        searchTool = tool(v -> {
            if (searchOn) endSearch();
            else beginSearch();
        });
        orderTool = tool(v -> showOrderMenu());
        orderTool.setContentDescription(word(R.string.doksho_fd_order));
        lookTool = tool(v -> showLookMenu());
        lookTool.setContentDescription(word(R.string.doksho_fd_look));
        hiddenTool = tool(v -> {
            hidden = !hidden;
            if (browser != null) browser.setAllShown(hidden);
            else TagStore.setHidden(a, hidden);
            updateTools();
            readDirectory();
            if (searchOn) newSession();
        });
        if (isBrowse()) {
            moreTool = tool(v -> showMoreMenu());
            moreTool.setContentDescription(word(R.string.doksho_fd_more));
        }
        top.addView(tools, line(MATCH, dp(52)));
    }

    private ImageView tool(View.OnClickListener onTap) {
        ImageView v = new ImageView(a);
        v.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(Color.WHITE);
        v.setBackground(new RippleDrawable(ColorStateList.valueOf((role(DokshoUi.C_FD_TOOL) & 0x00FFFFFF) | 0x4D000000),
                null, oval));
        v.setOnClickListener(onTap);
        tools.addView(v, line(dp(44), dp(44)));
        return v;
    }

    private void setTool(ImageView v, int icon) {
        v.setImageResource(icon);
        Look.tint(v, role(DokshoUi.C_FD_TOOL));
    }

    private static int indexOf(String[] all, String one) {
        for (int i = 0; i < all.length; i++) if (all[i].equals(one)) return i;
        return 0;
    }

    /** Each tool says by its icon how it stands. */
    private void updateTools() {
        setTool(searchTool, searchOn ? R.drawable.doksho_fl_close : R.drawable.doksho_fl_search);
        searchTool.setContentDescription(word(searchOn ? R.string.doksho_fd_search_end : R.string.doksho_fd_search_begin));
        setTool(orderTool, ORDER_ICONS[indexOf(ORDERS, order)]);
        setTool(lookTool, LOOK_ICONS[indexOf(LOOKS, look)]);
        setTool(hiddenTool, hidden ? R.drawable.doksho_fd_eye : R.drawable.doksho_fd_eye_off);
        hiddenTool.setContentDescription(word(isBrowse()
                ? hidden ? R.string.doksho_fd_all_shown : R.string.doksho_fd_all_not_shown
                : hidden ? R.string.doksho_fd_hidden_shown : R.string.doksho_fd_hidden_not_shown));
        if (moreTool != null) setTool(moreTool, R.drawable.doksho_fl_more_vert);
    }

    private void buildSearch() {
        search = new SearchView(a, new SearchView.Host() {
            @Override
            public void onQuery(@NonNull String q, boolean isRegex) {
                query = q;
                regex = isRegex;
                shell.removeCallbacks(runSearch);
                shell.postDelayed(runSearch, TYPING_PAUSE);
            }

            @Override
            public void onEnd() {
                endSearch();
            }

            @Override
            public void onInfo() {
                if (search.isInfoOpen()) closeOverlay();
                else showInfo();
            }

            @Override
            public void onAllTags() {
                if (search.isTagPanelOpen()) closeOverlay();
                else showTagPanel(0);
            }

            @Override
            public void onWayChanged() {
                if (search.isInfoOpen()) showInfo();
                else if (search.isTagPanelOpen() && search.way() != SearchView.Way.TAGS) closeOverlay();
            }

            @Override
            public void onTyping() {
                shell.post(FileDialog.this::updateRoom);
            }
        });
        search.setVisibility(View.GONE);
        top.addView(search, line(MATCH, WRAP));
    }

    private void buildPath() {
        pathBox = linear(LinearLayout.HORIZONTAL);
        pathBox.setGravity(Gravity.CENTER_VERTICAL);
        pathBox.setBackground(Look.box(a, DokshoViews.ground(), role(DokshoUi.C_DLG_BORDER), 1.25f, 14));
        ImageView icon = Look.icon(a, R.drawable.doksho_fd_directory, role(DokshoUi.C_FD_DIRECTORY));
        icon.setOnClickListener(v -> showPlacesMenu());
        LinearLayout.LayoutParams il = line(dp(22), dp(22));
        il.setMarginStart(dp(12));
        pathBox.addView(icon, il);
        crumbScroll = new shiroikuma.doksho.SideScroll(a);
        crumbScroll.setHorizontalScrollBarEnabled(false);
        crumbs = linear(LinearLayout.HORIZONTAL);
        crumbs.setGravity(Gravity.CENTER_VERTICAL);
        crumbs.setPaddingRelative(0, 0, dp(8), 0);
        crumbScroll.setFillViewport(true);
        crumbScroll.addView(crumbs, new FrameLayout.LayoutParams(WRAP, MATCH));
        pathBox.addView(crumbScroll, new LinearLayout.LayoutParams(0, dp(44), 1f));
        View.OnLongClickListener type = v -> {
            askPath();
            return true;
        };
        icon.setOnLongClickListener(type);
        pathBox.setOnLongClickListener(type);
        crumbs.setOnLongClickListener(type); // the empty part of the line belongs to the scroller
        LinearLayout.LayoutParams lp = line(MATCH, WRAP);
        lp.setMarginStart(dp(14));
        lp.setMarginEnd(dp(14));
        top.addView(pathBox, lp);
    }

    private void showPath() {
        crumbs.removeAllViews();
        Places.Storage s = Places.of(a, dir);
        crumb(s.name + " ▾", dir.equals(s.root), v -> showPlacesMenu());
        String rel = dir.getAbsolutePath().substring(Math.min(dir.getAbsolutePath().length(), s.root.getAbsolutePath().length()));
        File at = s.root;
        for (String part : rel.split("/")) {
            if (part.isEmpty()) continue;
            at = new File(at, part);
            final File target = at;
            crumbs.addView(DokshoViews.text(a, "›", 16, role(DokshoUi.C_DLG_TEXT2), false));
            crumb(part, target.equals(dir), v -> openAgain(target));
        }
        crumbScroll.post(() -> crumbScroll.fullScroll(View.FOCUS_RIGHT));
    }

    private void crumb(String text, boolean here, View.OnClickListener onTap) {
        TextView t = DokshoViews.text(a, text, 16, role(here ? DokshoUi.C_DLG_TEXT : DokshoUi.C_DLG_TEXT2), here);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(8), 0, dp(8), 0);
        t.setOnClickListener(onTap);
        t.setOnLongClickListener(v -> {
            askPath();
            return true;
        });
        crumbs.addView(t, line(WRAP, MATCH));
    }

    private void buildStorage() {
        storage = linear(LinearLayout.HORIZONTAL);
        storage.setGravity(Gravity.CENTER_VERTICAL);
        storage.setPadding(dp(18), dp(8), dp(18), 0);
        storageBar = new StorageBar(a);
        storage.addView(storageBar, new LinearLayout.LayoutParams(0, dp(6), 1f));
        storageText = DokshoViews.text(a, "", 13, role(DokshoUi.C_DLG_TEXT2), false);
        LinearLayout.LayoutParams lp = line(WRAP, WRAP);
        lp.setMarginStart(dp(10));
        storage.addView(storageText, lp);
        top.addView(storage, line(MATCH, WRAP));
    }

    private void showStorage() {
        long total = dir.getTotalSpace();
        long free = dir.getUsableSpace();
        storage.setAlpha(total > 0 ? 1f : 0f);
        if (total <= 0) return;
        boolean low = free < total / 10;
        int warn = role(DokshoUi.C_WARN);
        storageText.setText(a.getString(R.string.doksho_fd_free, Formatter.formatShortFileSize(a, free),
                Formatter.formatShortFileSize(a, total)));
        storageText.setTextColor(low ? warn : role(DokshoUi.C_DLG_TEXT2));
        storageBar.set((total - free) / (float) total, low ? warn : role(DokshoUi.C_BAR_FG));
    }

    private void buildFilters() {
        filters = new FilterHead(a, SearchFilters.SCREEN);
        filters.setFieldShown(false);
        filters.setListener(new FilterHead.Listener() {
            @Override
            public void onClearAll() {
                chips.clear();
                searchNow();
            }

            @Override
            public void onState(@Nullable String id) {
                for (String c : new ArrayList<>(chips)) if (c.startsWith(SearchSession.CHIP_KIND)) chips.remove(c);
                if (id != null) chips.add(id);
                searchNow();
            }

            @Override
            public void onChip(@NonNull FilterModel.Group group, @NonNull FilterModel.Chip chip) {
                if (!chips.remove(chip.id)) chips.add(chip.id);
                searchNow();
            }

            @Override
            public void onTokenRemoved(@NonNull FilterModel.Group group, @NonNull FilterModel.Chip chip) {
                chips.remove(chip.id);
                searchNow();
            }
        });
        filters.setVisibility(View.GONE);
        LinearLayout.LayoutParams lp = line(MATCH, WRAP);
        lp.setMargins(dp(8), dp(6), dp(8), 0);
        top.addView(filters, lp);
    }

    private void buildList() {
        FrameLayout box = new FrameLayout(a);
        int frame = role(DokshoUi.C_DLG_BORDER);
        box.setBackground(Look.box(a, DokshoViews.ground(), frame, 1.25f, 16));
        // drawn again over the rows, which would otherwise cover it at the sides
        box.setForeground(Look.box(a, Color.TRANSPARENT, frame, 1.25f, 16));
        box.setClipToOutline(true);

        LinearLayout line = linear(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(dp(16), 0, dp(8), 0);
        count = DokshoViews.text(a, "", 14, role(DokshoUi.C_DLG_TEXT2), false);
        count.setMaxLines(2);
        count.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(0, WRAP, 1f);
        cl.setMarginEnd(dp(8));
        line.addView(count, cl);
        if (mode != Mode.OPEN) {
            TextView fresh = new TextView(a);
            fresh.setText(R.string.doksho_fd_new_directory);
            fresh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            Look.pill(fresh, false, 12, 6);
            fresh.setPadding(dp(12), dp(6), dp(14), dp(6));
            Look.startIcon(fresh, R.drawable.doksho_fd_directory_new, role(DokshoUi.C_FD_DIRECTORY), 6);
            fresh.setOnClickListener(v -> askNewDirectory());
            line.addView(fresh, line(WRAP, WRAP));
        }
        box.addView(line, new FrameLayout.LayoutParams(MATCH, dp(LIST_HEAD)));
        View divider = new View(a);
        divider.setBackgroundColor(role(DokshoUi.C_MENU_DIVIDER));
        FrameLayout.LayoutParams dl = new FrameLayout.LayoutParams(MATCH, dp(1));
        dl.topMargin = dp(LIST_HEAD);
        box.addView(divider, dl);

        adapter = new ListView.Adapter(new ListView.Host() {
            @Override
            public boolean isBright(@NonNull FileEntry e) {
                return e.dir || mode == Mode.OPEN && takes(e) || browser != null && browser.isShown(e.file);
            }

            @Override
            public boolean isTappable(@NonNull FileEntry e) {
                return e.dir || isBrowse() || mode == Mode.SAVE || mode == Mode.OPEN && takes(e);
            }

            @Override
            public void onDirectory(@NonNull File d) {
                open(d);
            }

            @Override
            public void onFile(@NonNull FileEntry e) {
                if (browser != null) {
                    search.stopTyping();
                    browser.onBook(e.file);
                } else if (mode == Mode.SAVE) {
                    name.setText(e.name);
                    name.setSelection(name.length());
                } else {
                    mark(e.file.equals(marked) ? null : e.file);
                }
            }

            @Override
            public boolean isBrowsing() {
                return isBrowse();
            }

            @Override
            public void onLong(@NonNull FileEntry e) {
                if (browser == null) return;
                search.stopTyping();
                if (e.dir) showDirectoryMenu(e.file);
                else browser.onBookMenu(e.file);
            }

            @Override
            public void onFavourite(@NonNull FileEntry e) {
                favourite(e.file);
            }
        });
        list = new RecyclerView(a);
        list.setItemAnimator(null);
        list.setClipToPadding(false);
        list.setVerticalScrollBarEnabled(false);
        grid = new GridLayoutManager(a, 1);
        grid.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return adapter.isHeading(position) ? grid.getSpanCount() : 1;
            }
        });
        list.setLayoutManager(grid);
        list.setAdapter(adapter);
        list.addItemDecoration(new ListView.Lines(adapter));
        list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol) list.post(this::applyLook);
        });
        FrameLayout.LayoutParams ll = new FrameLayout.LayoutParams(MATCH, MATCH);
        ll.topMargin = dp(LIST_HEAD + 1);
        box.addView(list, ll);
        FrameLayout.LayoutParams gl = new FrameLayout.LayoutParams(MATCH, MATCH);
        gl.topMargin = dp(LIST_HEAD + 1);
        box.addView(new ListView.Grip(a, list), gl);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
        lp.setMargins(dp(14), dp(10), dp(14), dp(4));
        body.addView(box, lp);
    }

    private void buildFoot(String startName) {
        foot = linear(LinearLayout.VERTICAL);
        foot.setPadding(dp(14), dp(6), dp(14), dp(14));
        if (mode == Mode.SAVE) buildName(startName);
        PillRow pills = new PillRow(a);
        TextView cancel = new TextView(a);
        cancel.setText(R.string.doksho_eim_cancel);
        cancel.setOnClickListener(v -> dialog.dismiss());
        mainPill = new TextView(a);
        mainPill.setText(mode == Mode.SAVE ? R.string.doksho_save : mode == Mode.OPEN ? R.string.doksho_fd_open
                : R.string.doksho_fd_use_directory);
        mainPill.setOnClickListener(v -> confirm());
        for (TextView p : new TextView[]{cancel, mainPill}) {
            p.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            Look.pill(p, p == mainPill, 18, 8);
            pills.addView(p, line(WRAP, WRAP));
        }
        Look.startIcon(cancel, R.drawable.doksho_fl_close, role(DokshoUi.C_DLG_BTN_TEXT), 8);
        Look.startIcon(mainPill, modeIcon(), modeColour(), 8);
        LinearLayout.LayoutParams lp = line(MATCH, WRAP);
        lp.topMargin = dp(12);
        foot.addView(pills, lp);
        body.addView(foot, line(MATCH, WRAP));
        mark(null);
    }

    private void buildName(String startName) {
        int blue = role(DokshoUi.C_FD_NAME);
        nameLabel = DokshoViews.text(a, word(R.string.doksho_fd_name_label), 14, role(DokshoUi.C_DLG_TEXT), true);
        nameLabel.setPadding(dp(4), 0, 0, dp(4));
        Look.startIcon(nameLabel, R.drawable.doksho_fd_edit, blue, 6);
        foot.addView(nameLabel, line(MATCH, WRAP));
        nameBox = linear(LinearLayout.HORIZONTAL);
        nameBox.setGravity(Gravity.CENTER_VERTICAL);
        nameBox.setPadding(dp(12), dp(2), dp(12), dp(2));
        String ext = exts.isEmpty() ? "" : exts.iterator().next();
        LinearLayout.LayoutParams il = line(dp(24), dp(24));
        il.setMarginEnd(dp(10));
        nameBox.addView(Look.icon(a, FileEntry.iconFor(ext), blue), il);
        name = field(17);
        name.setId(View.generateViewId());
        name.setMinimumHeight(dp(46));
        name.setText(startName);
        name.setOnFocusChangeListener((v, on) -> frameName());
        nameLabel.setLabelFor(name.getId());
        nameBox.addView(name, new LinearLayout.LayoutParams(0, WRAP, 1f));
        foot.addView(nameBox, line(MATCH, WRAP));
        frameName();
    }

    /** The field is heavier while it is written in. */
    private void frameName() {
        nameBox.setBackground(Look.box(a, DokshoViews.ground(), role(DokshoUi.C_DLG_BORDER), name.isFocused() ? 2 : 1.25f, 14));
    }

    /** One line of writing without a ground of its own; no name can hold a “/”. */
    private EditText field(int sizeSp) {
        EditText e = new EditText(a);
        e.setBackground(null);
        e.setPadding(0, 0, 0, 0);
        e.setGravity(Gravity.CENTER_VERTICAL);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        e.setTextColor(role(DokshoUi.C_DLG_TEXT));
        e.setHintTextColor(role(DokshoUi.C_DLG_TEXT2));
        Look.weight(e, false);
        Look.cursor(e);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        e.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        e.setSingleLine(true);
        e.setFilters(new InputFilter[]{(src, s, end, dst, ds, de) -> {
            String t = src.subSequence(s, end).toString();
            return t.indexOf('/') < 0 ? null : t.replace("/", "");
        }});
        return e;
    }

    // ---- the directory ---------------------------------------------------------------------------

    /** Enters a directory; a search ends with it, and the mark is dropped. */
    private void open(@NonNull File d) {
        closeOverlay();
        if (isBrowse() && !isSearching() && !d.equals(dir)) stood.put(dir, grid.findFirstVisibleItemPosition());
        goTo = -1;
        if (searchOn) stopSearch();
        dir = d;
        mark(null);
        showPath();
        showStorage();
        list.scrollToPosition(0);
        if (browser != null) browser.onAt(d);
        readDirectory();
    }

    /** Back to a directory: the list stands where it stood. */
    private void openAgain(@NonNull File d) {
        open(d);
        Integer at = stood.get(d);
        goTo = at == null ? -1 : at;
    }

    private void favourite(File f) {
        boolean now = !adapter.isFavourite(f);
        adapter.setFavourite(f, now);
        browser.onFavourite(f, now);
    }

    private void readDirectory() {
        final int id = ++reading;
        final File d = dir;
        final boolean all = hidden;
        final String by = order;
        if (!isSearching() && !d.equals(shownDir)) count.setText(R.string.doksho_fd_loading);
        if (reader.isShutdown()) return;
        reader.execute(() -> {
            File[] files = d.listFiles();
            final Set<String> stars = browser == null ? Collections.<String>emptySet() : browser.favourites();
            final Set<String> read = browser == null ? Collections.<String>emptySet() : browser.readBooks();
            final List<File> shots = new ArrayList<>();
            final boolean readable = files != null;
            List<FileEntry> entries = new ArrayList<>();
            if (files != null) for (File f : files) {
                if (!all && f.getName().startsWith(".") || read.contains(f.getPath())) continue;
                FileEntry e = new FileEntry(f);
                if (browser == null || all || e.dir || browser.isShown(f)) entries.add(e);
            }
            FileEntry.sort(entries, by);
            if (browser != null) for (FileEntry e : entries) if (e.kind == FileEntry.Kind.PICTURES) shots.add(e.file);
            final List<SearchSession.Item> items = new ArrayList<>();
            for (FileEntry e : entries) items.add(new SearchSession.Item(e));
            shell.post(() -> {
                if (id != reading) return;
                adapter.setFavourites(stars);
                if (isSearching()) return;
                shownDir = d;
                pictures = shots;
                adapter.submit(items);
                if (goTo >= 0) grid.scrollToPositionWithOffset(goTo, 0);
                goTo = -1;
                count.setText(!readable ? word(R.string.doksho_fd_unreadable)
                        : a.getResources().getQuantityString(R.plurals.doksho_fd_items, items.size(), items.size()));
            });
        });
    }

    // As many entries side by side as the box holds.
    private void applyLook() {
        float widthDp = list.getWidth() / a.getResources().getDisplayMetrics().density;
        if (widthDp <= 0) return;
        grid.setSpanCount(ListView.columns(look, widthDp));
        list.setPadding(0, ListView.isTiles(look) ? dp(2) : 0, 0, dp(8));
        adapter.setLook(look, shell.getWidth() / a.getResources().getDisplayMetrics().density >= 560);
        list.invalidateItemDecorations();
    }

    private void mark(@Nullable File f) {
        marked = f;
        adapter.setMarked(f);
        if (mode != Mode.OPEN) return;
        mainPill.setEnabled(f != null);
        mainPill.setAlpha(f != null ? 1f : 0.38f);
    }

    // ---- the search ------------------------------------------------------------------------------

    private boolean isSearching() {
        return searchOn && !query.trim().isEmpty();
    }

    private void beginSearch() {
        closeOverlay();
        searchOn = true;
        query = "";
        regex = false;
        chips.clear();
        search.begin();
        search.setVisibility(View.VISIBLE);
        updateTools();
        updateRoom();
        newSession();
        search.startTyping();
    }

    private void stopSearch() {
        searchOn = false;
        shell.removeCallbacks(runSearch);
        if (session != null) session.close();
        session = null;
        query = "";
        chips.clear();
        closeOverlay();
        search.stopTyping();
        search.setVisibility(View.GONE);
        filtersReady = false;
        filters.setVisibility(View.GONE);
        updateTools();
        updateRoom();
    }

    private void endSearch() {
        stopSearch();
        mark(null);
        list.scrollToPosition(0);
        readDirectory();
    }

    private void newSession() {
        if (session != null) session.close();
        session = new SearchSession(dir, hidden, browser == null || hidden ? null : browser::isShown, new SearchSession.Listener() {
            @Override
            public void onResult(@NonNull SearchSession.Result r) {
                if (!isSearching()) return;
                adapter.submit(r.items);
                count.setText(R.string.doksho_fd_results);
                search.setError(r.error == null ? null : a.getString(R.string.doksho_fd_regex_error, r.error));
                filters.setModel(SearchFilters.model(a, r, chips));
                filtersReady = true;
                updateRoom();
            }

            @Override
            public void onAllTags(@NonNull SearchSession.AllTags t) {
                search.setAllTags(t);
                // not at every step of the count: the panel would be built again and again
                if (t.done && search.isTagPanelOpen() && openCard != null) showTagPanel(openCard.scroll.getScrollY());
            }
        });
        if (isSearching()) searchNow();
    }

    private void searchNow() {
        shell.removeCallbacks(runSearch);
        if (session == null) return;
        if (!isSearching()) {
            // without a query the directory is shown
            session.search(null, Collections.<String>emptySet(), order);
            chips.clear();
            search.setError(null);
            filtersReady = false;
            updateRoom();
            readDirectory();
            return;
        }
        boolean asTyped = regex || TagNames.Query.divider(query) != null;
        session.search(TagNames.Query.parse(asTyped ? query : query.trim(), regex, TagStore.tags(a)),
                new LinkedHashSet<>(chips), order);
    }

    // ---- menus, the info and the panel of all tags -------------------------------------------------

    private void showOrderMenu() {
        Menu m = new Menu(a);
        for (int i = 0; i < ORDERS.length; i++) {
            final String o = ORDERS[i];
            m.row(ORDER_ICONS[i], DokshoUi.C_FD_TOOL, word(ORDER_WORDS[i]), null, o.equals(order), () -> {
                order = o;
                TagStore.setOrder(a, o);
                updateTools();
                list.scrollToPosition(0);
                if (isSearching()) searchNow();
                else readDirectory();
            });
        }
        showMenu(m, tools, 250, Gravity.END);
    }

    private void showLookMenu() {
        Menu m = new Menu(a);
        for (int i = 0; i < LOOKS.length; i++) {
            final String l = LOOKS[i];
            m.row(LOOK_ICONS[i], DokshoUi.C_FD_TOOL, word(LOOK_WORDS[i]), null, l.equals(look), () -> {
                look = l;
                TagStore.setLook(a, use, l);
                updateTools();
                applyLook();
            });
        }
        showMenu(m, tools, 250, Gravity.END);
    }

    /** What is done with the directory on the screen. */
    private void showMoreMenu() {
        Menu m = new Menu(a);
        favouriteRow(m, dir);
        pasteRow(m, dir);
        m.row(R.drawable.doksho_fd_text, DokshoUi.C_FD_TOOL, word(R.string.doksho_fd_new_text), null, false, () -> browser.onNewText(dir));
        final List<File> shots = pictures;
        if (!shots.isEmpty()) {
            m.row(R.drawable.doksho_fd_book, DokshoUi.C_FD_TOOL, word(R.string.open_folder_as_a_book), null, false,
                    () -> browser.onAsBook(dir, shots));
        }
        final boolean hiding = browser.isHidingRead();
        m.row(R.drawable.doksho_fd_eye_off, DokshoUi.C_FD_TOOL, word(R.string.hide_read_books), null, hiding, () -> {
            browser.setHidingRead(!hiding);
            refresh();
        });
        showMenu(m, tools, 300, Gravity.END);
    }

    /** The menu of a directory in the list, by a long press. */
    private void showDirectoryMenu(final File d) {
        Menu m = new Menu(a);
        m.title(d.getName());
        favouriteRow(m, d);
        pasteRow(m, d);
        m.row(R.drawable.doksho_fd_delete, DokshoUi.C_WARN, word(R.string.delete), null, false, () -> browser.onDelete(d));
        showMenu(m, null, 300, Gravity.CENTER);
    }

    private void favouriteRow(Menu m, final File d) {
        boolean star = adapter.isFavourite(d);
        m.row(star ? R.drawable.doksho_sh_heart : R.drawable.doksho_fd_heart_empty, DokshoUi.C_FD_TOOL,
                word(star ? R.string.remove_from_favorites : R.string.add_to_favorites), null, false, () -> favourite(d));
    }

    private void pasteRow(Menu m, final File d) {
        if (!browser.isPasting()) return;
        m.row(R.drawable.doksho_fd_paste, DokshoUi.C_FD_TOOL, word(R.string.paste), null, false, () -> browser.onPaste(d));
    }

    private void showPlacesMenu() {
        Menu m = new Menu(a);
        m.word(R.string.doksho_fd_storages);
        File here = Places.of(a, dir).root;
        for (final Places.Storage s : Places.storages(a)) {
            m.row(R.drawable.doksho_fd_directory, DokshoUi.C_FD_DIRECTORY, s.name, null, s.root.equals(here), () -> open(s.root));
        }
        List<File> bookmarks = Places.bookmarks();
        if (!bookmarks.isEmpty()) m.word(R.string.doksho_fd_bookmarks);
        for (final File f : bookmarks) {
            m.row(R.drawable.doksho_fd_code, DokshoUi.C_FD_DIRECTORY, f.getName(), null, false, () -> open(f));
        }
        List<File> used = TagStore.used(a);
        used.remove(dir);
        if (!used.isEmpty()) m.word(R.string.doksho_fd_used_last);
        for (int i = 0; i < used.size() && i < TagStore.USED_MOST; i++) {
            final File f = used.get(i);
            m.row(R.drawable.doksho_fd_order_newest, DokshoUi.C_FD_DIRECTORY, f.getName(), f.getAbsolutePath(), false, () -> open(f));
        }
        if (browser != null) {
            List<String[]> added = browser.storages();
            if (!added.isEmpty()) m.word(R.string.doksho_fd_added);
            for (final String[] s : added) {
                // a long press takes it off the menu; the directory itself stays as it is
                m.row(R.drawable.doksho_fd_directory, DokshoUi.C_FD_DIRECTORY, s[0], null, false, () -> browser.onStorage(s[1]))
                        .setOnLongClickListener(v -> {
                            browser.onForget(s[1]);
                            DokshoViews.toast(a, a.getString(R.string.doksho_fd_forgotten, s[0]));
                            showPlacesMenu();
                            return true;
                        });
            }
            m.row(R.drawable.doksho_fd_directory_new, DokshoUi.C_FD_DIRECTORY, word(R.string.add_resource), null, false, browser::onAddStorage);
        }
        m.row(R.drawable.doksho_fd_keyboard, DokshoUi.C_FD_TOOL, word(R.string.doksho_fd_type_path), null, false, this::askPath);
        showMenu(m, pathBox, 360, Gravity.START);
    }

    // A menu is drawn inside the panel and not as a popup, so that it stays within it in every size.
    private void showMenu(Menu m, @Nullable View anchor, int widthDp, int side) {
        clearOverlay();
        if (search.isTyping()) search.stopTyping();
        ScrollView s = new ScrollView(a);
        s.setClickable(true);
        s.setClipToOutline(true);
        s.setBackground(Look.box(a, DokshoViews.ground(), role(DokshoUi.C_MENU_FRAME), 1.5f, 18));
        s.addView(m);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.min(dp(widthDp), panel.getWidth() - panel.getPaddingLeft() * 2 - dp(28)), WRAP, anchor == null ? side : Gravity.TOP | side);
        lp.setMargins(dp(14), anchor == null ? dp(14) : 0, dp(14), dp(14));
        overlay.addView(s, lp);
        menuAnchor = anchor;
        overlay.setVisibility(View.VISIBLE);
        placeOverlay();
    }

    private void showInfo() {
        clearOverlay();
        search.stopTyping();
        showCard(search.buildInfo(panel.getWidth() / a.getResources().getDisplayMetrics().density >= 560, this::closeOverlay));
        search.setOpen(true, false);
    }

    private void showTagPanel(final int scrollY) {
        clearOverlay();
        search.stopTyping();
        final SearchView.Card card = search.buildTagPanel(this::closeOverlay, () -> {
            // chosen and not chosen are drawn again, where one was
            if (search.isTagPanelOpen() && openCard != null) showTagPanel(openCard.scroll.getScrollY());
        });
        showCard(card);
        search.setOpen(false, true);
        if (scrollY > 0) card.scroll.post(() -> card.scroll.scrollTo(0, scrollY));
    }

    // The card lies under the pills of the search and above the foot; the tools and the search above
    // it stay in use, so touches beside it go through.
    private void showCard(SearchView.Card card) {
        openCard = card;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(MATCH, MATCH);
        lp.setMargins(dp(14), 0, dp(14), 0);
        overlay.addView(card, lp);
        overlay.setVisibility(View.VISIBLE);
        overlay.setClickable(false);
        placeOverlay();
    }

    private int bottomOf(View v) {
        Rect r = new Rect(0, 0, v.getWidth(), v.getHeight());
        body.offsetDescendantRectToMyCoords(v, r);
        return r.bottom;
    }

    private void placeOverlay() {
        View v = overlay.getChildAt(0);
        if (v == null || menuAnchor == null && openCard == null) return; // a menu in the middle keeps its place
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) v.getLayoutParams();
        int above = menuAnchor != null ? bottomOf(menuAnchor) + dp(2) : bottomOf(search) - dp(4);
        int below = menuAnchor == null && foot != null && foot.getVisibility() == View.VISIBLE ? foot.getHeight() : dp(14);
        if (lp.topMargin == above && lp.bottomMargin == below) return;
        lp.topMargin = above;
        lp.bottomMargin = below;
        v.setLayoutParams(lp);
    }

    private void clearOverlay() {
        overlay.removeAllViews();
        overlay.setVisibility(View.GONE);
        overlay.setClickable(true);
        openCard = null;
        menuAnchor = null;
        search.setOpen(false, false);
    }

    /** Closes the menu, the info or the panel that is open; whether there was one. */
    private boolean closeOverlay() {
        if (overlay.getVisibility() != View.VISIBLE) return false;
        clearOverlay();
        shell.post(this::updateRoom);
        return true;
    }

    // ---- the room --------------------------------------------------------------------------------

    private float room() {
        return (shell.getHeight() - shell.getPaddingTop() - shell.getPaddingBottom())
                / a.getResources().getDisplayMetrics().density;
    }

    // While the filters are open, below the height of the fully unfolded screen, the head, the path and
    // the storage bar step aside for the list (白い熊, 2026-12-31).
    private boolean isFiltering() {
        return searchOn && filters.getVisibility() == View.VISIBLE && filters.isOpen() && openCard == null && room() < 1100;
    }

    // With the keyboard open, or on a low screen, the list keeps its room: first the head and the storage
    // bar step aside, then the tools and the name's label. While a search is typed there, the path, the
    // filters and the foot step aside too, so that what is found can be seen.
    private void updateRoom() {
        if (shell.getHeight() == 0) return;
        float room = room();
        boolean low = room < 560;
        boolean filtering = isFiltering();
        wasFiltering = filtering;
        show(head, !low && !filtering);
        show(headDivider, !low && !filtering);
        show(storage, !low && !filtering);
        boolean typing = searchOn && search.isTyping();
        boolean veryLow = room < 330 && !typing;
        show(top, !veryLow);
        if (nameLabel != null) show(nameLabel, !veryLow);
        boolean typingSearch = low && keyboard && typing;
        show(pathBox, !typingSearch && !filtering);
        show(filters, isSearching() && filtersReady && !typingSearch);
        show(foot, !typingSearch);
    }

    // ---- small dialogs ---------------------------------------------------------------------------

    private interface Taken {
        /** Whether the text was good, and the small dialog closes. */
        boolean on(@NonNull String text);
    }

    private void ask(@StringRes int title, String text, @StringRes int hint, @StringRes int action, final Taken taken) {
        LinearLayout box = linear(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(20), dp(22), dp(16));
        box.setBackground(DokshoViews.panelBackground(a));
        box.setTag(DokshoViews.NO_SKIN);
        box.addView(DokshoViews.text(a, word(title), 19, DokshoViews.ink(), true));
        final EditText e = field(16);
        if (title == R.string.doksho_fd_go_path) e.setFilters(new InputFilter[0]);
        e.setText(text);
        e.setHint(hint);
        e.setSelection(e.length());
        e.setPadding(dp(12), dp(9), dp(12), dp(9));
        e.setBackground(Look.box(a, DokshoViews.ground(), role(DokshoUi.C_DLG_BORDER), 1.25f, 14));
        LinearLayout.LayoutParams el = line(MATCH, WRAP);
        el.topMargin = dp(10);
        box.addView(e, el);
        final AlertDialog d = DokshoViews.boxDialog(a, box, true);
        LinearLayout row = DokshoViews.buttonRow(a);
        row.addView(DokshoViews.pill(a, word(R.string.doksho_eim_cancel), v -> d.dismiss()));
        row.addView(new View(a), line(dp(12), 1));
        row.addView(DokshoViews.mainPill(a, word(action), false, v -> {
            if (taken.on(e.getText().toString().trim())) d.dismiss();
        }));
        box.addView(row);
        d.show();
        DokshoViews.transparentWindow(d);
        Window w = d.getWindow();
        if (w != null) {
            // an alert dialog without a field of its own keeps the keyboard away
            w.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        e.requestFocus();
    }

    private void askPath() {
        closeOverlay();
        ask(R.string.doksho_fd_go_path, dir.getAbsolutePath(), R.string.doksho_fd_path, R.string.doksho_fd_go, text -> {
            File f = new File(text);
            File target = f.isDirectory() ? f : f.isFile() ? f.getParentFile() : null;
            if (target == null || !f.isAbsolute()) {
                DokshoViews.toast(a, word(R.string.doksho_fd_no_path));
                return false;
            }
            open(target);
            return true;
        });
    }

    private void askNewDirectory() {
        closeOverlay();
        ask(R.string.doksho_fd_new_directory, "", R.string.doksho_fd_new_directory_name, R.string.doksho_fd_create, text -> {
            if (!isName(text)) {
                DokshoViews.toast(a, word(R.string.doksho_file_bad_name));
                return false;
            }
            File made = new File(dir, text);
            if (!made.isDirectory() && !made.mkdirs()) {
                DokshoViews.toast(a, word(R.string.doksho_fd_create_failed));
                return false;
            }
            open(made);
            return true;
        });
    }

    private static boolean isName(String s) {
        return !s.isEmpty() && !s.equals(".") && !s.equals("..");
    }

    // ---- the end ---------------------------------------------------------------------------------

    private void confirm() {
        if (mode == Mode.DIRECTORY) {
            finish(dir);
            return;
        }
        if (mode == Mode.OPEN) {
            if (marked != null) finish(marked);
            return;
        }
        String n = name.getText().toString().trim();
        if (!isName(n)) {
            DokshoViews.toast(a, word(R.string.doksho_file_bad_name));
            return;
        }
        String ext = exts.isEmpty() ? "" : "." + exts.iterator().next();
        if (!n.toLowerCase(Locale.ROOT).endsWith(ext)) n += ext;
        final File target = new File(dir, n);
        if (target.isDirectory()) {
            DokshoViews.toast(a, word(R.string.doksho_fd_name_is_directory));
        } else if (target.exists()) {
            askReplace(target);
        } else {
            finish(target);
        }
    }

    private void askReplace(final File target) {
        LinearLayout box = DokshoViews.infoBox(a, word(R.string.doksho_fd_replace_title),
                a.getString(R.string.doksho_fd_replace_body, target.getName()));
        final AlertDialog d = DokshoViews.boxDialog(a, box, true);
        LinearLayout row = DokshoViews.buttonRow(a);
        row.addView(DokshoViews.pill(a, word(R.string.doksho_eim_cancel), v -> d.dismiss()));
        row.addView(new View(a), line(dp(12), 1));
        row.addView(DokshoViews.mainPill(a, word(R.string.doksho_fd_replace), true, v -> {
            d.dismiss();
            finish(target);
        }));
        box.addView(row);
        d.show();
        DokshoViews.transparentWindow(d);
    }

    private void finish(File f) {
        TagStore.addUsed(a, dir);
        dialog.dismiss();
        onFile.on(f);
    }

    // ---- views -----------------------------------------------------------------------------------

    /** The surround; when it goes, what works for the dialog in the background stops. */
    @SuppressLint("ViewConstructor")
    private final class Shell extends FrameLayout {
        Shell(Context c) {
            super(c);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            super.onSizeChanged(w, h, oldW, oldH);
            post(FileDialog.this::updateRoom);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (isBrowse()) return; // a page comes back: see close()
            if (session != null) session.close();
            session = null;
            reader.shutdownNow();
        }
    }

    /** How full the storage is. */
    private static final class StorageBar extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private float share;
        private int ink;

        StorageBar(Context c) {
            super(c);
        }

        void set(float share, int ink) {
            this.share = Math.max(0, Math.min(1, share));
            this.ink = ink;
            invalidate();
        }

        @Override
        protected void onDraw(@NonNull android.graphics.Canvas canvas) {
            float r = getHeight() / 2f;
            paint.setColor(DokshoTheme.mix(DokshoViews.ground(), ink, 0.3f));
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, paint);
            paint.setColor(ink);
            canvas.drawRoundRect(0, 0, Math.max(getHeight(), getWidth() * share), getHeight(), r, r, paint);
        }
    }

    /** Rows as pills as wide as the menu; the one in use has the thick frame, bold words and a tick. */
    @SuppressLint("ViewConstructor")
    private final class Menu extends LinearLayout {
        Menu(Context c) {
            super(c);
            setOrientation(VERTICAL);
            setPadding(dp(10), dp(2), dp(10), dp(10));
        }

        void word(@StringRes int res) {
            TextView t = DokshoViews.text(a, a.getString(res), 13, role(DokshoUi.C_DLG_TEXT2), false);
            t.setPadding(dp(6), 0, 0, 0);
            LayoutParams lp = new LayoutParams(MATCH, WRAP);
            lp.topMargin = dp(8);
            addView(t, lp);
        }

        void title(String text) {
            TextView t = DokshoViews.text(a, text, 16, role(DokshoUi.C_DLG_TEXT), true);
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            t.setPadding(dp(6), 0, dp(6), 0);
            LayoutParams lp = new LayoutParams(MATCH, WRAP);
            lp.topMargin = dp(8);
            addView(t, lp);
        }

        View row(int icon, String colour, String text, @Nullable String below, boolean chosen, final Runnable onTap) {
            int ink = role(DokshoUi.C_MENU_TEXT);
            LinearLayout row = new LinearLayout(a);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(42));
            row.setPadding(dp(14), dp(6), dp(14), dp(6));
            row.setBackground(DokshoTheme.pill(a, role(chosen ? DokshoUi.C_DLG_BTN_MAIN : DokshoUi.C_DLG_BTN_FRAME), chosen));
            row.setSelected(chosen);
            row.setOnClickListener(v -> {
                closeOverlay();
                onTap.run();
            });
            row.addView(Look.icon(a, icon, role(colour)), new LayoutParams(dp(22), dp(22)));
            LinearLayout texts = new LinearLayout(a);
            texts.setOrientation(VERTICAL);
            TextView t = DokshoViews.text(a, text, 16, ink, chosen);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            texts.addView(t);
            if (below != null) {
                TextView b = DokshoViews.text(a, below, 12, role(DokshoUi.C_DLG_TEXT2), false);
                b.setSingleLine(true);
                b.setEllipsize(TextUtils.TruncateAt.START);
                texts.addView(b);
            }
            LayoutParams tl = new LayoutParams(0, WRAP, 1f);
            tl.setMarginStart(dp(12));
            row.addView(texts, tl);
            if (chosen) {
                LayoutParams cl = new LayoutParams(dp(20), dp(20));
                cl.setMarginStart(dp(8));
                row.addView(Look.icon(a, R.drawable.doksho_fd_check, ink), cl);
            }
            LayoutParams lp = new LayoutParams(MATCH, WRAP);
            lp.topMargin = dp(8);
            addView(row, lp);
            return row;
        }
    }

    /** The pills of the foot at the right; under each other, the main one last, where one line is too narrow. */
    private final class PillRow extends LinearLayout {
        PillRow(Context c) {
            super(c);
            setGravity(Gravity.END);
            setBaselineAligned(false);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int gap = dp(12);
            int needed = gap * (getChildCount() - 1);
            for (int i = 0; i < getChildCount(); i++) {
                getChildAt(i).measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
                needed += getChildAt(i).getMeasuredWidth();
            }
            boolean stacked = needed > MeasureSpec.getSize(widthSpec);
            int want = stacked ? VERTICAL : HORIZONTAL;
            if (getOrientation() != want) setOrientation(want);
            for (int i = 0; i < getChildCount(); i++) {
                LayoutParams lp = (LayoutParams) getChildAt(i).getLayoutParams();
                lp.height = stacked ? WRAP : MATCH;
                lp.setMarginStart(stacked || i == 0 ? 0 : gap);
                // the child is measured already: without this the new margin would have no effect
                lp.resolveLayoutDirection(getLayoutDirection());
                lp.topMargin = stacked && i > 0 ? dp(8) : 0;
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }
}
