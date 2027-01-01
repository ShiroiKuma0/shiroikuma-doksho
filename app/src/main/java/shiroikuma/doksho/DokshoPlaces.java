package shiroikuma.doksho;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.android.utils.JsonDB;
import com.foobnix.android.utils.StringDB;
import com.foobnix.model.AppProfile;
import com.foobnix.pdf.info.Android6;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.info.widget.PrefDialogs;
import com.foobnix.ui2.MainTabs2;
import com.foobnix.work.SearchAllBooksWorker;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The library's directories and the storages of the Directories tab, chosen in our own file dialog (白い熊,
 * 2026-12-31): with the All files access a new one is a real path. What was handed over through Android's
 * picker before stays in {@code BookCSS.pathSAF} as it is, with its grant; the ones chosen here are kept
 * beside it, in {@code BookCSS.dokshoPlaces} (a JSON list, as a path may hold the comma pathSAF divides by).
 * Without the access Android's picker answers as before.
 */
public final class DokshoPlaces {

    private DokshoPlaces() {
    }

    /** Chooses a directory for the library. False when Android's picker has to do it. */
    public static boolean addToLibrary(@NonNull Activity a) {
        return choose(a, R.string.doksho_fd_for_library, path -> {
            if (!PrefDialogs.addSearchPath(a, path)) return;
            // Always, even when an older address stands for the same directory: a path on this list is
            // one 白い熊 chose, which the next start does not widen to Download.
            remember(path);
            if (a instanceof MainTabs2) {
                ((MainTabs2) a).onLibraryDirectoryAdded();
            } else {
                AppProfile.save(a);
                SearchAllBooksWorker.run(a);
            }
        });
    }

    /** Chooses a storage for the menu of the Directories tab and shows it. False when Android's picker has to do it. */
    public static boolean addStorage(@NonNull Activity a, @NonNull Consumer<String> show) {
        return choose(a, R.string.doksho_fd_for_storage, path -> {
            if (!isHandedOver(path)) remember(path);
            show.accept(path);
        });
    }

    private static boolean choose(Activity a, int purpose, Consumer<String> then) {
        if (!Android6.canWrite(a) || !DokshoFileDialog.hasAccess(a)) return false;
        DokshoFileDialog.directory(a, purpose, null, uri -> {
            String path = plain(uri);
            if (path != null) then.accept(path);
        });
        return true;
    }

    @Nullable
    private static String plain(@NonNull Uri uri) {
        return "file".equals(uri.getScheme()) && uri.getPath() != null
                ? plain(uri.getPath(), Environment.getExternalStorageDirectory().getPath()) : null;
    }

    /** The one spelling of a path of the phone's own storage. */
    static String plain(@NonNull String path, @NonNull String own) {
        for (String other : new String[]{"/sdcard", "/storage/self/primary"}) {
            if (path.equals(other) || path.startsWith(other + "/")) return own + path.substring(other.length());
        }
        return path;
    }

    // ---- what was chosen -------------------------------------------------------------------------

    private static void remember(String path) {
        String kept = BookCSS.get().dokshoPlaces;
        if (!JsonDB.contains(kept, path)) BookCSS.get().dokshoPlaces = JsonDB.add(kept, path);
    }

    public static void forget(@NonNull String path) {
        BookCSS.get().dokshoPlaces = JsonDB.remove(BookCSS.get().dokshoPlaces, path);
    }

    private static boolean isHandedOver(String path) {
        for (String saf : StringDB.asList(BookCSS.get().pathSAF)) if (path.equals(ExtUtils.getBookKey(saf))) return true;
        return false;
    }

    /** For the menu of the Directories tab: those that are not in it as an address of Android's picker already. */
    @NonNull
    public static List<String> storages() {
        List<String> out = new ArrayList<>();
        for (String path : JsonDB.get(BookCSS.get().dokshoPlaces)) if (!isHandedOver(path)) out.add(path);
        return out;
    }

    // ---- the library -----------------------------------------------------------------------------

    /** The directory is in the library already, under this address or the other kind of it. */
    public static boolean isSame(@NonNull String a, @Nullable String b) {
        return b != null && ExtUtils.getBookKey(a).equals(ExtUtils.getBookKey(b));
    }

    /** Those of the library's directories that were chosen here: they stay as they are when the settings are read. */
    @NonNull
    public static List<String> chosen(@NonNull List<String> library, @Nullable String places) {
        List<String> out = new ArrayList<>(library);
        out.retainAll(JsonDB.get(places));
        return out;
    }

    @NonNull
    public static List<String> without(@NonNull List<String> library, @NonNull List<String> chosen) {
        List<String> out = new ArrayList<>(library);
        out.removeAll(chosen);
        return out;
    }

    @NonNull
    public static List<String> with(@NonNull List<String> library, @NonNull List<String> chosen) {
        List<String> out = new ArrayList<>(library);
        for (String path : chosen) if (!out.contains(path)) out.add(path);
        return out;
    }

    /**
     * Whether an address of Android's picker needs no scan of its own, because a path of the library is the
     * same directory or holds it: every book in it would be found twice, once in each form.
     */
    public static boolean isCovered(@NonNull Context c, @NonNull String saf, @NonNull List<String> library) {
        if (!Android6.canWrite(c)) return false;
        String at = ExtUtils.getBookKey(saf);
        if (ExtUtils.isExteralSD(at)) return false; // of a provider without paths
        for (String path : library) {
            if (path != null && !ExtUtils.isExteralSD(path) && holds(path, at) && new File(at).canRead() && isWalked(path, at)) return true;
        }
        return false;
    }

    /** The scan of {@code directory} comes to {@code path}: it passes over hidden directories and those with a .nomedia. */
    static boolean isWalked(@NonNull String directory, @NonNull String path) {
        File top = new File(directory);
        for (File f = new File(path); f != null && !f.equals(top); f = f.getParentFile()) {
            if (f.isHidden() || new File(f, ".nomedia").isFile() || f.getPath().endsWith("/Android/data")) return false;
        }
        return true;
    }

    static boolean holds(@NonNull String directory, @NonNull String path) {
        return path.equals(directory) || path.startsWith(directory.endsWith("/") ? directory : directory + "/");
    }
}
