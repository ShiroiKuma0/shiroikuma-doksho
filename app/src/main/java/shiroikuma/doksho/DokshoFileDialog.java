package shiroikuma.doksho;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.foobnix.pdf.info.R;

import java.io.File;

import shiroikuma.doksho.files.FileDialog;
import shiroikuma.doksho.files.SystemPicker;
import shiroikuma.doksho.files.TagStore;

/**
 * Saving, opening, choosing a directory: every place of the fork that asks for a file goes through
 * here to the one file dialog ({@link FileDialog}, package {@code files}). Without the All files access
 * Android's own picker answers instead, so that no action fails for want of it.
 */
public final class DokshoFileDialog {

    private DokshoFileDialog() {
    }

    /** Where the dialog begins when the place that asks knows nothing better. */
    @NonNull
    public static File downloads() {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
    }

    public static boolean hasAccess(@NonNull Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return DokshoStorage.granted();
        return c.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    /** Opens a file with one of the endings; from Android's picker it comes as a copy in the cache. */
    public static void open(@NonNull Activity a, @StringRes int purpose, @Nullable File start, @NonNull String[] exts,
                            @NonNull FileDialog.OnFile onFile) {
        if (hasAccess(a)) {
            new FileDialog(a, FileDialog.Mode.OPEN, a.getString(purpose), start, null, exts, onFile).show();
        } else {
            SystemPicker.open(a, uri -> SystemPicker.copy(a, uri, new File(a.getCacheDir(), "picked"), onFile));
        }
    }

    /** A file to save into: a file Uri; from Android's picker the Uri of the document it has made. */
    public static void save(@NonNull Activity a, @StringRes int purpose, @Nullable File start, @NonNull String name,
                            @NonNull String ext, @NonNull String mime, @NonNull SystemPicker.OnUri onUri) {
        if (hasAccess(a)) {
            new FileDialog(a, FileDialog.Mode.SAVE, a.getString(purpose), start, name, new String[]{ext},
                    f -> onUri.on(Uri.fromFile(f))).show();
        } else {
            SystemPicker.create(a, mime, name, onUri);
        }
    }

    /** A directory: a file Uri; from Android's picker a tree Uri. */
    public static void directory(@NonNull Activity a, @StringRes int purpose, @Nullable File start,
                                 @NonNull SystemPicker.OnUri onUri) {
        if (hasAccess(a)) {
            new FileDialog(a, FileDialog.Mode.DIRECTORY, a.getString(purpose), start, null, new String[0],
                    f -> onUri.on(Uri.fromFile(f))).show();
        } else {
            SystemPicker.directory(a, onUri);
        }
    }

    // ---- the tag list ----------------------------------------------------------------------------

    /** The tag list's file as the UI page shows it: the path, or “not set”. */
    @NonNull
    public static String tagListSummary(@NonNull Context c) {
        String path = TagStore.path(c);
        return path == null ? c.getString(R.string.doksho_tags_none) : path;
    }

    /** Chooses the tag list (an Org file); {@code done} runs after it is set. */
    public static void pickTagList(@NonNull final Activity a, @NonNull final Runnable done) {
        final FileDialog.OnFile set = f -> {
            TagStore.setPath(a, f.getAbsolutePath());
            done.run();
        };
        if (hasAccess(a)) {
            String now = TagStore.path(a);
            open(a, R.string.doksho_fd_for_tags, now == null ? null : new File(now).getParentFile(), new String[]{"org"}, set);
        } else {
            // the path is kept, so the copy goes where it is not cleared away
            SystemPicker.open(a, uri -> SystemPicker.copy(a, uri, new File(a.getFilesDir(), "tag-list"), set));
        }
    }
}
