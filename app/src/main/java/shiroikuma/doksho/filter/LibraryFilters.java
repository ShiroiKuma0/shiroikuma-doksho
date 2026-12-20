package shiroikuma.doksho.filter;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.foobnix.android.utils.LOG;
import com.foobnix.dao2.FileMeta;
import com.foobnix.dao2.FileMetaDao;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.foobnix.pdf.info.view.MyPopupMenu;
import com.foobnix.ui2.AppDB;
import com.foobnix.ui2.AppDB.SEARCH_IN;
import com.foobnix.ui2.AppDB.SORT_BY;
import com.foobnix.ui2.MainTabs2;
import com.foobnix.ui2.adapter.FileMetaAdapter;
import com.foobnix.ui2.fragment.SearchFragment2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import shiroikuma.doksho.DokshoUi;
import shiroikuma.doksho.DokshoViews;

/**
 * shiroikuma-doksho (白い熊, 2026-12-20): the filter look of the black-yellow skill on the Library tab
 * ({@link SearchFragment2}), as the comparison picture of that day showed it (1.2 / 1.3).
 *
 * <ul>
 * <li>The field: Librera's own search field (its autocomplete and its ✕ kept), the count
 * “<b>found</b> / total” in it, the clear-all ✕ and the ⋮ — which now holds the view modes and
 * “Update library”, the sync and list/grid buttons that stood beside the field.</li>
 * <li>The share bar: the books by format (every book has exactly one); a tap narrows to it.</li>
 * <li>The fold-under: Format (with counts), Search in (Librera's {@code @author …} prefixes as
 * chips), Sort by (tap the chosen order again to turn it round). No 族 — the screen lists books.</li>
 * </ul>
 *
 * <p>Four one-line hooks in {@code SearchFragment2}: {@link #install} at the end of
 * {@code onCreateView}, {@link #restyle} at the end of {@code onTintChanged}, {@link #narrow} in
 * {@code prepareLibrary} (background thread) and {@link #shown} at the end of
 * {@code populateDataInUI}.
 */
public final class LibraryFilters {
    private LibraryFilters() {
    }

    /** The screen key — stored (order, pins, chosen format): never rename. */
    public static final String SCREEN = "library";
    static final String GROUP_SEARCH = "search";
    static final String GROUP_SORT = "sort";
    private static final String SEARCH_PATH = "path";

    /** Books per format in the whole library, as the last query counted them (format → count). */
    private static volatile Map<String, Integer> sCounts = new HashMap<>();

    // ---------------------------------------------------------------- set-up

    /** Puts the head in place of Librera's filter line. */
    public static void install(@NonNull SearchFragment2 fragment, @NonNull View root) {
        try {
            Activity a = fragment.getActivity();
            View filterLayout = root.findViewById(R.id.filterLayout);
            View field = root.findViewById(R.id.filterLine);
            if (a == null || filterLayout == null || field == null || !(root instanceof ViewGroup)) return;
            View fieldBox = (View) field.getParent();
            View menu = root.findViewById(R.id.menu2);
            ViewGroup column = (ViewGroup) filterLayout.getParent();

            FilterHead head = new FilterHead(a, SCREEN);
            head.setTag(DokshoViews.NO_SKIN);
            head.setId(R.id.doksho_fl_head);
            if (menu != null) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        menu.getLayoutParams().width, menu.getLayoutParams().height);
                lp.rightMargin = FilterStyle.dp(a, 4);
                ((ViewGroup) menu.getParent()).removeView(menu);
                menu.setLayoutParams(lp);
                head.addStartView(menu);
            }
            ((ViewGroup) fieldBox.getParent()).removeView(fieldBox);
            head.setField(fieldBox);
            LinearLayout.LayoutParams fieldLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            fieldBox.setLayoutParams(fieldLp);
            View count = root.findViewById(R.id.countBooks);
            if (count != null) count.setVisibility(View.GONE);
            column.addView(head, column.indexOfChild(filterLayout), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            filterLayout.setVisibility(View.GONE);

            head.setOverflow(v -> overflow(fragment, root, v));
            head.setListener(new Listener(fragment, root));
            // The field's own ✕ empties the text only — a “search in” prefix stays.
            View clean = root.findViewById(R.id.cleanFilter);
            if (clean != null) {
                clean.setOnClickListener(v -> {
                    EditText et = field(root);
                    if (et == null) return;
                    SEARCH_IN in = searchIn(et.getText().toString());
                    et.setText(in == null ? "" : in.getDotPrefix() + " ");
                    et.setSelection(et.getText().length());
                    requery(fragment, root);
                });
            }
            RecyclerView list = root.findViewById(R.id.recyclerView);
            if (list != null) head.attachScrolling(list);
            restyle(root);
            update(fragment, root, -1);
        } catch (Exception e) {
            LOG.e(e);
        }
    }

    /** Librera repaints its filter line on every tint change; the field is ours again after it. */
    public static void restyle(@Nullable View root) {
        if (root == null) return;
        Context c = root.getContext();
        View field = root.findViewById(R.id.filterLine);
        if (field instanceof TextView) {
            TextView t = (TextView) field;
            t.setBackground(new ColorDrawable(0));
            t.setTextColor(FilterStyle.color(c, FilterStyle.FIELD_TEXT));
            t.setHintTextColor(FilterStyle.color(c, FilterStyle.FIELD_HINT));
            t.setPadding(FilterStyle.dp(c, 12), 0, FilterStyle.dp(c, 60), 0);
        }
        int ink = FilterStyle.color(c, FilterStyle.FIELD_TEXT);
        for (int id : new int[]{R.id.cleanFilter, R.id.myAutoCompleteImage}) {
            View v = root.findViewById(id);
            if (v instanceof ImageView) ((ImageView) v).setColorFilter(ink);
        }
        View menu = root.findViewById(R.id.menu2);
        if (menu instanceof ImageView) {
            ((ImageView) menu).setColorFilter(FilterStyle.color(c, FilterStyle.BASE));
            menu.setBackground(null);
        }
        View countBooks = root.findViewById(R.id.countBooks);
        if (countBooks != null) countBooks.setVisibility(View.GONE);
    }

    // ---------------------------------------------------------------- the list (background)

    /**
     * Counts the books of each format and keeps those of the chosen one. Runs on the library's
     * worker thread, before Librera groups the list into series or titles.
     */
    @NonNull
    public static List<FileMeta> narrow(@NonNull List<FileMeta> books, @NonNull String text) {
        try {
            Context c = com.foobnix.LibreraApp.context;
            boolean whole = text.trim().isEmpty() && AppState.get().sortBy != SORT_BY.RECENT_TIME.getIndex();
            sCounts = whole ? count(books) : dbCounts();
            String chosen = c == null ? null : FilterLookPrefs.state(c, SCREEN);
            if (chosen == null) return books;
            List<FileMeta> out = new ArrayList<>(books.size());
            for (FileMeta m : books) {
                if (chosen.equals(format(m))) out.add(m);
            }
            return out;
        } catch (Exception e) {
            LOG.e(e);
            return books;
        }
    }

    @NonNull
    static String format(@NonNull FileMeta m) {
        String e = m.getExt();
        return e == null ? "" : e.trim().toLowerCase(Locale.ROOT);
    }

    @NonNull
    private static Map<String, Integer> count(@NonNull List<FileMeta> books) {
        Map<String, Integer> out = new HashMap<>();
        for (FileMeta m : books) {
            String f = format(m);
            if (f.isEmpty()) continue;
            Integer n = out.get(f);
            out.put(f, n == null ? 1 : n + 1);
        }
        return out;
    }

    /** The whole library's formats, straight from the database — when the list is a search. */
    @NonNull
    private static Map<String, Integer> dbCounts() {
        Map<String, Integer> out = new HashMap<>();
        FileMetaDao dao = AppDB.get().getDao();
        if (dao == null) return out;
        String ext = FileMetaDao.Properties.Ext.columnName;
        String sql = "SELECT lower(" + ext + "), COUNT(*) FROM " + FileMetaDao.TABLENAME
                + " WHERE " + FileMetaDao.Properties.IsSearchBook.columnName + "=1";
        if (AppState.get().isHideReadBook) {
            String p = FileMetaDao.Properties.IsRecentProgress.columnName;
            sql += " AND (" + p + " IS NULL OR " + p + "<>1.0)";
        }
        sql += " GROUP BY lower(" + ext + ")";
        try (Cursor cur = dao.getDatabase().rawQuery(sql, null)) {
            while (cur.moveToNext()) {
                String f = cur.getString(0);
                if (f == null || f.trim().isEmpty()) continue;
                out.put(f.trim(), cur.getInt(1));
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- the head (main thread)

    /** After Librera has shown a new list. */
    public static void shown(@NonNull SearchFragment2 fragment, @Nullable List<FileMeta> items) {
        View root = fragment.getView();
        if (root == null) return;
        int found = -1;
        if (items != null) {
            found = 0;
            for (FileMeta m : items) {
                Integer t = m.getCusType();
                if (t == null || t == FileMetaAdapter.DISPLAY_TYPE_FILE) found++;
            }
        }
        update(fragment, root, found);
    }

    private static boolean bookMode() {
        return Arrays.asList(AppState.MODE_GRID, AppState.MODE_COVERS, AppState.MODE_LIST, AppState.MODE_LIST_COMPACT)
                .contains(AppState.get().libraryMode);
    }

    private static void update(@NonNull SearchFragment2 fragment, @NonNull View root, int found) {
        FilterHead head = root.findViewById(R.id.doksho_fl_head);
        if (head == null) return;
        Context c = root.getContext();
        boolean books = bookMode();
        head.setFiltersShown(books);
        if (!books) {
            FilterModel m = new FilterModel();
            head.setModel(m);
            return;
        }
        head.setModel(model(c, root, found));
    }

    @NonNull
    private static FilterModel model(@NonNull Context c, @NonNull View root, int found) {
        FilterModel m = new FilterModel();
        Map<String, Integer> counts = sCounts;
        List<Map.Entry<String, Integer>> fmts = new ArrayList<>(counts.entrySet());
        Collections.sort(fmts, (x, y) -> y.getValue() != x.getValue().intValue()
                ? y.getValue() - x.getValue() : x.getKey().compareTo(y.getKey()));
        String chosen = FilterLookPrefs.state(c, SCREEN);
        boolean chosenSeen = false;
        int total = 0;
        for (Map.Entry<String, Integer> e : fmts) {
            m.states.add(new FilterModel.State(e.getKey(), e.getKey().toUpperCase(Locale.ROOT),
                    R.drawable.doksho_fl_book, formatColor(c, e.getKey()), e.getValue()));
            total += e.getValue();
            if (e.getKey().equals(chosen)) chosenSeen = true;
        }
        if (chosen != null && !chosenSeen) {
            m.states.add(new FilterModel.State(chosen, chosen.toUpperCase(Locale.ROOT), R.drawable.doksho_fl_book,
                    formatColor(c, chosen), 0));
        }
        m.chosenState = chosen;
        m.allColor = FilterStyle.color(c, FilterStyle.BASE);
        m.found = found;
        m.total = total > 0 ? total : -1;

        EditText et = field(root);
        String text = et == null ? "" : et.getText().toString();
        SEARCH_IN in = searchIn(text);
        String rest = in == null ? text.trim() : text.substring(in.getDotPrefix().length()).trim();
        m.queryOn = !rest.isEmpty();

        // Search in
        FilterModel.Group search = new FilterModel.Group(GROUP_SEARCH, c.getString(R.string.doksho_fl_group_search),
                R.drawable.doksho_fl_search, FilterStyle.section(c, DokshoUi.C_SEC_WORDS));
        int words = FilterStyle.section(c, DokshoUi.C_SEC_WORDS);
        FilterModel.Chip path = new FilterModel.Chip(SEARCH_PATH, c.getString(R.string.doksho_fl_search_title_path),
                R.drawable.doksho_fl_search, words);
        path.help = c.getString(R.string.doksho_fl_search_path_help);
        path.on(in == null);
        path.movable = false;
        path.pinnable = false;
        search.add(path);
        for (SEARCH_IN s : SEARCH_IN.values()) {
            if (s == SEARCH_IN.PATH) continue;
            String label = c.getString(searchLabel(s));
            FilterModel.Chip ch = new FilterModel.Chip(s.name().toLowerCase(Locale.ROOT), label,
                    R.drawable.doksho_fl_search, words).on(s == in);
            ch.help = c.getString(R.string.doksho_fl_search_help, label);
            search.add(ch);
        }
        // A single choice like the sort: its default (title and path) is lit but never a token.
        search.sort = true;
        search.defaultChip = SEARCH_PATH;
        m.groups.add(search);

        // Sort by
        int base = FilterStyle.color(c, FilterStyle.BASE);
        FilterModel.Group sort = new FilterModel.Group(GROUP_SORT, c.getString(R.string.doksho_fl_group_sort),
                R.drawable.glyphicons_476_sort_attributes, base);
        sort.sort = true;
        sort.defaultChip = SORT_BY.DATA.name().toLowerCase(Locale.ROOT);
        boolean asc = AppState.get().isSortAsc;
        sort.reversed = asc;
        String arrow = asc ? " ↑" : " ↓";
        for (SORT_BY s : SORT_BY.values()) {
            String label = c.getString(s.getResName());
            FilterModel.Chip ch = new FilterModel.Chip(s.name().toLowerCase(Locale.ROOT), label,
                    R.drawable.glyphicons_476_sort_attributes, base).on(AppState.get().sortBy == s.getIndex());
            if (ch.on != FilterModel.Chip.OFF) {
                ch.chipLabel = label + arrow;
                ch.tokenLabel = label + arrow;
            }
            ch.help = c.getString(R.string.doksho_fl_sort_help, label);
            sort.add(ch);
        }
        m.groups.add(sort);

        // Pinned while nothing is on: the two largest formats, and searching by author.
        for (int i = 0; i < Math.min(2, fmts.size()); i++) {
            m.defaultPins.add(FilterLookPrefs.pin(FilterHead.GROUP_STATE, fmts.get(i).getKey()));
        }
        m.defaultPins.add(FilterLookPrefs.pin(GROUP_SEARCH, SEARCH_IN.AUTHOR.name().toLowerCase(Locale.ROOT)));
        return m;
    }

    private static int searchLabel(@NonNull SEARCH_IN s) {
        switch (s) {
            case SERIES:
                return R.string.serie;
            case GENRE:
                return R.string.genre;
            case AUTHOR:
                return R.string.author;
            case TAGS:
                return R.string.my_tags;
            case KEYWRODS:
                return R.string.keywords;
            case LANGUAGES:
                return R.string.language;
            case YEAR:
                return R.string.publication_date;
            case PUBLISHER:
                return R.string.publisher;
            default:
                return R.string.doksho_fl_search_title_path;
        }
    }

    /** A format's colour: the common formats keep one each; the rest take the base colour. */
    private static int formatColor(@NonNull Context c, @NonNull String fmt) {
        switch (fmt) {
            case "epub":
                return FilterStyle.color(c, FilterStyle.GREEN);
            case "pdf":
                return FilterStyle.color(c, FilterStyle.BLUE);
            case "djvu":
            case "djv":
                return FilterStyle.color(c, FilterStyle.ORANGE);
            case "fb2":
            case "fbz":
                return FilterStyle.color(c, FilterStyle.LIGHT_BLUE);
            case "mobi":
            case "azw":
            case "azw3":
                return FilterStyle.color(c, FilterStyle.ROSE);
            case "cbz":
            case "cbr":
                return FilterStyle.color(c, FilterStyle.VIOLET);
            default:
                return FilterStyle.color(c, FilterStyle.BASE);
        }
    }

    @Nullable
    private static EditText field(@NonNull View root) {
        View v = root.findViewById(R.id.filterLine);
        return v instanceof EditText ? (EditText) v : null;
    }

    /** The “search in” prefix the text starts with, or null for title and path. */
    @Nullable
    private static SEARCH_IN searchIn(@NonNull String text) {
        for (SEARCH_IN s : SEARCH_IN.values()) {
            if (s != SEARCH_IN.PATH && text.startsWith(s.getDotPrefix())) return s;
        }
        return null;
    }

    private static void requery(@NonNull SearchFragment2 fragment, @NonNull View root) {
        RecyclerView list = root.findViewById(R.id.recyclerView);
        if (list != null) list.scrollToPosition(0);
        fragment.searchAndOrderAsync();
    }

    /** The search text with {@code in} as its prefix (null: none), the words kept. */
    private static void setSearchIn(@NonNull SearchFragment2 fragment, @NonNull View root, @Nullable SEARCH_IN in) {
        EditText et = field(root);
        if (et == null) return;
        String text = et.getText().toString();
        SEARCH_IN now = searchIn(text);
        String rest = now == null ? text.trim() : text.substring(now.getDotPrefix().length()).trim();
        String next = in == null ? rest : in.getDotPrefix() + " " + rest;
        et.setText(next);
        et.setSelection(next.length());
        requery(fragment, root);
    }

    private static final class Listener implements FilterHead.Listener {
        private final SearchFragment2 mFragment;
        private final View mRoot;

        Listener(@NonNull SearchFragment2 fragment, @NonNull View root) {
            mFragment = fragment;
            mRoot = root;
        }

        @Override
        public void onClearAll() {
            Context c = mRoot.getContext();
            FilterLookPrefs.setState(c, SCREEN, null);
            AppState.get().sortBy = SORT_BY.DATA.getIndex();
            AppState.get().isSortAsc = false;
            EditText et = field(mRoot);
            if (et != null) et.setText("");
            requery(mFragment, mRoot);
        }

        @Override
        public void onState(@Nullable String stateId) {
            FilterLookPrefs.setState(mRoot.getContext(), SCREEN, stateId);
            requery(mFragment, mRoot);
        }

        @Override
        public void onChip(@NonNull FilterModel.Group group, @NonNull FilterModel.Chip chip) {
            if (GROUP_SEARCH.equals(group.id)) {
                SEARCH_IN in = SEARCH_PATH.equals(chip.id) ? null : SEARCH_IN.valueOf(chip.id.toUpperCase(Locale.ROOT));
                if (chip.on != FilterModel.Chip.OFF) in = null; // the chosen one again: back to title and path
                setSearchIn(mFragment, mRoot, in);
            } else if (GROUP_SORT.equals(group.id)) {
                SORT_BY s = SORT_BY.valueOf(chip.id.toUpperCase(Locale.ROOT));
                if (AppState.get().sortBy == s.getIndex()) {
                    AppState.get().isSortAsc = !AppState.get().isSortAsc;
                } else {
                    AppState.get().sortBy = s.getIndex();
                    AppState.get().isSortAsc = false;
                }
                requery(mFragment, mRoot);
            }
        }

        @Override
        public void onTokenRemoved(@NonNull FilterModel.Group group, @NonNull FilterModel.Chip chip) {
            if (GROUP_SEARCH.equals(group.id)) {
                setSearchIn(mFragment, mRoot, null);
            } else if (GROUP_SORT.equals(group.id)) {
                AppState.get().sortBy = SORT_BY.DATA.getIndex();
                AppState.get().isSortAsc = false;
                requery(mFragment, mRoot);
            }
        }
    }

    // ---------------------------------------------------------------- the ⋮

    /** The view modes (as Librera's list / grid button offered them) and “Update library”. */
    private static void overflow(@NonNull SearchFragment2 fragment, @NonNull View root, @NonNull View anchor) {
        Activity a = fragment.getActivity();
        if (a == null) return;
        MyPopupMenu p = new MyPopupMenu(a, anchor);
        final int[] names = {R.string.list, R.string.compact, R.string.grid, R.string.cover, R.string.author,
                R.string.genre, R.string.serie, R.string.keywords, R.string.language, R.string.my_tags,
                R.string.publisher, R.string.publication_date};
        final int[] icons = {R.drawable.my_glyphicons_114_paragraph_justify, R.drawable.my_glyphicons_114_justify_compact,
                R.drawable.glyphicons_157_thumbnails, R.drawable.glyphicons_158_thumbnails_small,
                R.drawable.glyphicons_4_user, R.drawable.glyphicons_66_tag, R.drawable.glyphicons_115_list,
                R.drawable.glyphicons_67_tags, R.drawable.glyphicons_417_globe, R.drawable.glyphicons_67_tags,
                R.drawable.glyphicons_451_hand_like, R.drawable.glyphicons_589_book_open};
        final int[] modes = {AppState.MODE_LIST, AppState.MODE_LIST_COMPACT, AppState.MODE_GRID, AppState.MODE_COVERS,
                AppState.MODE_AUTHORS, AppState.MODE_GENRE, AppState.MODE_SERIES, AppState.MODE_KEYWORDS,
                AppState.MODE_LANGUAGES, AppState.MODE_USER_TAGS, AppState.MODE_PUBLISHER,
                AppState.MODE_PUBLICATION_DATE};
        for (int i = 0; i < names.length; i++) {
            final int mode = modes[i];
            MyPopupMenu.Menu item = p.getMenu().add(names[i]).setIcon(icons[i]);
            if (AppState.get().libraryMode == mode) item.setIconSmall(TintUtil.SORT_CURRENT_ICON);
            item.setOnMenuItemClickListener(x -> {
                AppState.get().libraryMode = mode;
                boolean byBooks = mode == AppState.MODE_LIST || mode == AppState.MODE_LIST_COMPACT
                        || mode == AppState.MODE_GRID || mode == AppState.MODE_COVERS;
                if (!byBooks) {
                    EditText et = field(root);
                    if (et != null) et.setText("");
                }
                fragment.onGridList();
                fragment.searchAndOrderAsync();
                return false;
            });
        }
        p.getMenu().add(R.string.update_library).setIcon(R.drawable.glyphicons_82_refresh)
                .setOnMenuItemClickListener(x -> {
                    if (a instanceof MainTabs2) ((MainTabs2) a).showLibraryFolders();
                    return false;
                });
        p.show();
    }
}
