package shiroikuma.doksho;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.util.SparseArray;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.foobnix.pdf.info.R;

/**
 * Icons for the buttons of Librera's own Preferences page (black-yellow skill: every row that does something
 * carries an icon coloured by what it does). Upstream's layouts stay untouched: the skin's walker hands each
 * button here, and a table keyed by the button's id supplies the icon and the role. Where upstream already
 * drew a mark inside the button, that mark is kept and only takes the role's colour.
 */
public final class DokshoRowIcons {

    private static final class Entry {
        final int icon;
        final DokshoTheme.Role role;

        Entry(int icon, DokshoTheme.Role role) {
            this.icon = icon;
            this.role = role;
        }
    }

    private static final SparseArray<Entry> TABLE = new SparseArray<>();

    private static void put(int id, int icon, DokshoTheme.Role role) {
        TABLE.put(id, new Entry(icon, role));
    }

    static {
        DokshoTheme.Role view = DokshoTheme.Role.VIEW, connect = DokshoTheme.Role.CONNECT,
                share = DokshoTheme.Role.SHARE, block = DokshoTheme.Role.BLOCK, contact = DokshoTheme.Role.CONTACT;
        put(R.id.onUpdateLibrary, R.drawable.glyphicons_82_refresh, connect);
        put(R.id.onSyncLibrary, R.drawable.glyphicons_761_sync, connect);
        put(R.id.syncNow, R.drawable.glyphicons_761_sync, connect);
        put(R.id.moreLybraryettings, R.drawable.glyphicons_137_cogwheel, view);
        put(R.id.tapPositionTop, R.drawable.glyphicons_696_header, view);
        put(R.id.fullscreen, R.drawable.glyphicons_216_fullscreen, view);
        put(R.id.screenOrientation, R.drawable.glyphicons_82_refresh, view);
        put(R.id.appLang, R.drawable.glyphicons_417_globe, view);
        put(R.id.appFontScale, R.drawable.glyphicons_106_text_height, view);
        put(R.id.themeColor, R.drawable.glyphicons_809_drop_plus, view);
        put(R.id.linksColor, R.drawable.glyphicons_809_drop_plus, view);
        put(R.id.coverRadius, R.drawable.glyphicons_298_circle_empty, view);
        put(R.id.onBlueFilter, R.drawable.glyphicons_231_moon, view);
        put(R.id.onContrast, R.drawable.glyphicons_92_contrast, view);
        put(R.id.appPassword, R.drawable.glyphicons_217_lock, block);
        put(R.id.docSearch, R.drawable.glyphicons_144_database_search, view);
        put(R.id.docConverter, R.drawable.glyphicons_487_exchange, share);
        put(R.id.newFile, R.drawable.glyphicons_37_file, view);
        put(R.id.columsCount, R.drawable.glyphicons_159_thumbnails_list, view);
        put(R.id.columsDefaul, R.drawable.glyphicons_159_thumbnails_list, view);
        put(R.id.tabsDefaul, R.drawable.glyphicons_696_header, view);
        put(R.id.tabsApply, R.drawable.glyphicons_696_header, view);
        put(R.id.widgetForRecent, R.drawable.glyphicons_159_thumbnails_list, view);
        put(R.id.widgetLayout, R.drawable.glyphicons_159_thumbnails_list, view);
        put(R.id.widgetItemsCount, R.drawable.glyphicons_159_thumbnails_list, view);
        put(R.id.importButton, R.drawable.glyphicons_399_import, share);
        put(R.id.exportButton, R.drawable.glyphicons_301_square_upload, share);
        put(R.id.rootFolder, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.fontFolder, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.downloadFolder, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.syncPath, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.backupFolder, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.ttsFolder, R.drawable.glyphicons_145_folder_open, view);
        put(R.id.signIn, R.drawable.glyphicons_4_user, contact);
        put(R.id.onProfile, R.drawable.glyphicons_4_user, contact);
        put(R.id.whatIsNew, R.drawable.glyphicons_636_circle_info, view);
        put(R.id.libraryLicenses, R.drawable.glyphicons_636_circle_info, view);
        put(R.id.openWeb, R.drawable.glyphicons_417_globe, view);
        put(R.id.openWiki, R.drawable.glyphicons_417_globe, view);
        // upstream 10.2
        put(R.id.openChangelog, R.drawable.glyphicons_55_clock, view);
        put(R.id.pageEffect, R.drawable.glyphicons_589_book_open, view);
        put(R.id.restoreCatalogs, R.drawable.glyphicons_82_refresh, connect);
    }

    private DokshoRowIcons() {
    }

    /** Whether the button {@code t} has an entry — its icon is then ours to colour, not the walker's. */
    public static boolean has(@NonNull TextView t) {
        return t.getId() != android.view.View.NO_ID && TABLE.get(t.getId()) != null;
    }

    /**
     * Gives {@code t} its icon — sized by its label, set once, so a layout pass is not answered with another —
     * and colours the icon, ours or upstream's, by the row's role.
     */
    public static void apply(@NonNull TextView t) {
        Entry e = TABLE.get(t.getId());
        if (e == null) return;
        Drawable[] cur = t.getCompoundDrawablesRelative();
        Drawable start = cur[0];
        if (start == null) {
            int size = DokshoTheme.labelIconSize(t);
            start = DokshoTheme.firstLine(DokshoTheme.tinted(t.getContext(), e.icon, e.role.color(), size), t);
            if (start == null) return;
            t.setCompoundDrawablePadding(size / 2);
            t.setCompoundDrawablesRelative(start, cur[1], cur[2], cur[3]);
        } else if (!(start instanceof android.graphics.drawable.BitmapDrawable) || start.getColorFilter() != null) {
            start.setColorFilter(e.role.color(), PorterDuff.Mode.SRC_IN);
        }
        // a › upstream ends the button with keeps the label's colour
        if (cur[2] != null) cur[2].setColorFilter(t.getCurrentTextColor(), PorterDuff.Mode.SRC_IN);
    }
}
