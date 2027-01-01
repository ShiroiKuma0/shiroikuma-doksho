package shiroikuma.doksho.annot;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.android.utils.LOG;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.R;
import com.foobnix.sys.TempHolder;

import org.ebookdroid.core.DecodeService;
import org.ebookdroid.core.DecodeServiceBase;
import org.ebookdroid.core.codec.CodecDocument;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import shiroikuma.doksho.DokshoFileDialog;
import shiroikuma.doksho.DokshoOrigin;
import shiroikuma.doksho.DokshoViews;

/**
 * Closing a PDF with unsaved edits (Scroll mode, {@code VerticalModeController}). Save writes them
 * into the original:
 * <ul>
 *   <li>the book is a real file — into that file (an incremental append, see {@code DokshoPdf.save});</li>
 *   <li>the book is Librera's copy of something another app sent ({@link DokshoOrigin}) — into the
 *       copy, which is then written back through the sending app's URI. If that app lent it
 *       read-only, the save goes on to Save as.</li>
 * </ul>
 * Save as asks for a directory and a name, starting in the original's directory (or the last one
 * used, for a book that had none); the original stays as it was. Don't save closes; Back stays in
 * the book. With Librera's "save automatically" on, Save happens without asking.
 */
public final class SaveOnClose {

    private static final String PREFS = "doksho_save";
    private static final String LAST_DIR = "last_dir";

    private final Activity a;
    private final File book;
    private final DecodeServiceBase ds;
    private final Runnable close;
    @Nullable
    private final DokshoOrigin.Origin origin;
    private final Handler ui = new Handler(Looper.getMainLooper());
    /** The edits are already in the book file (written there before a write-back failed). */
    private boolean inBook;
    /** Started from the reader's Save as pill: the book stays open, there is no close to run. */
    private boolean stay;

    private SaveOnClose(Activity a, File book, DecodeServiceBase ds, Runnable close) {
        this.a = a;
        this.book = book;
        this.ds = ds;
        this.close = close;
        this.origin = DokshoOrigin.of(a, book);
    }

    /** @return false when it cannot handle this document (the caller keeps Librera's flow) */
    public static boolean ask(@NonNull Activity a, @NonNull File book, @Nullable DecodeService ds, @NonNull Runnable close) {
        if (!(ds instanceof DecodeServiceBase)) return false;
        SaveOnClose s = new SaveOnClose(a, book, (DecodeServiceBase) ds, close);
        if (AppState.get().isSaveAnnotatationsAutomatically) s.save();
        else s.dialog();
        return true;
    }

    /**
     * The reader's Save as pill: a copy of the book, with whatever edits it has, written where 白い熊
     * picks; the book stays open. Mostly for a PDF another app sent, which lives only in Librera's
     * copy until it is saved somewhere.
     */
    public static void saveAsNow(@NonNull Activity a, @NonNull File book, @Nullable DecodeService ds) {
        if (!(ds instanceof DecodeServiceBase)) return;
        SaveOnClose s = new SaveOnClose(a, book, (DecodeServiceBase) ds, () -> { });
        s.stay = true;
        s.saveAs();
    }

    private String where() {
        if (origin == null) return book.getAbsolutePath();
        String app = origin.app.isEmpty() ? a.getString(R.string.doksho_save_other_app) : origin.app;
        return a.getString(R.string.doksho_save_from_app, origin.name, app);
    }

    private void dialog() {
        LinearLayout box = DokshoViews.infoBox(a, a.getString(R.string.doksho_save_title),
                a.getString(R.string.doksho_save_body, where()));
        final AlertDialog d = DokshoViews.boxDialog(a, box, true);
        LinearLayout buttons = DokshoViews.buttonRow(a);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        buttons.addView(DokshoViews.deletePill(a, a.getString(R.string.doksho_save_discard), v -> {
            d.dismiss();
            close.run();
        }));
        buttons.addView(new View(a), new LinearLayout.LayoutParams(0, 0, 1f));
        buttons.addView(DokshoViews.pill(a, a.getString(R.string.doksho_save_as), v -> {
            d.dismiss();
            saveAs();
        }));
        View gap = new View(a);
        buttons.addView(gap, new LinearLayout.LayoutParams(DokshoViews.dp(a, 10), 0));
        buttons.addView(DokshoViews.mainPill(a, a.getString(R.string.doksho_save), false, v -> {
            d.dismiss();
            save();
        }));
        box.addView(buttons);
        d.show();
        DokshoViews.transparentWindow(d);
    }

    // ---- Save ------------------------------------------------------------------------------------

    private void save() {
        final AlertDialog progress = progress();
        saveInto(book, ok -> {
            if (!ok) {
                progress.dismiss();
                failed(a.getString(R.string.doksho_save_failed, book.getAbsolutePath()));
                return;
            }
            inBook = true;
            if (origin == null) {
                progress.dismiss();
                DokshoViews.toast(a, a.getString(R.string.doksho_save_done, book.getAbsolutePath()));
                close.run();
                return;
            }
            // the copy holds the edits: write it back to where it came from
            new Thread(() -> {
                String err = null;
                try (InputStream in = new FileInputStream(book);
                     OutputStream out = openForWrite(a, origin)) {
                    copy(in, out);
                } catch (Exception e) {
                    LOG.e(e);
                    err = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                }
                final String error = err;
                ui.post(() -> {
                    progress.dismiss();
                    if (error == null) {
                        DokshoViews.toast(a, a.getString(R.string.doksho_save_done, origin.name));
                        close.run();
                    } else {
                        String app = origin.app.isEmpty() ? a.getString(R.string.doksho_save_other_app) : origin.app;
                        DokshoViews.showInfo(a, a.getString(R.string.doksho_save_title),
                                a.getString(R.string.doksho_save_read_only, app), true, this::saveAs);
                    }
                });
            }, "doksho-save-back").start();
        });
    }

    private static OutputStream openForWrite(Context c, DokshoOrigin.Origin o) throws IOException {
        OutputStream out;
        try {
            out = c.getContentResolver().openOutputStream(o.uri, "wt");
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            out = c.getContentResolver().openOutputStream(o.uri, "w");
        }
        if (out == null) throw new IOException("no output stream");
        return out;
    }

    // ---- Save as ---------------------------------------------------------------------------------

    private File startDir() {
        if (origin == null && book.getParentFile() != null) return book.getParentFile();
        String last = a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(LAST_DIR, null);
        if (last != null && new File(last).isDirectory()) return new File(last);
        return DokshoFileDialog.downloads();
    }

    private void saveAs() {
        String name = origin != null ? origin.name : book.getName();
        if (!name.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) name = name + ".pdf";
        final String asked = name;
        // the dialog itself asks before a file that is there is replaced
        DokshoFileDialog.save(a, R.string.doksho_fd_for_pdf, startDir(), name, "pdf", "application/pdf", uri -> {
            if (!"file".equals(uri.getScheme()) || uri.getPath() == null) {
                saveAs(uri, asked);
                return;
            }
            File target = new File(uri.getPath());
            if (target.getAbsolutePath().equals(book.getAbsolutePath())) save();
            else saveAs(target);
        });
    }

    /** Into a document of Android's own picker (no All files access): written whole in the cache, then copied out. */
    private void saveAs(final Uri uri, final String name) {
        final AlertDialog progress = progress();
        final File staged = new File(a.getCacheDir(), "doksho-save-as.pdf");
        new Thread(() -> {
            final boolean copied = copyFile(book, staged);
            ui.post(() -> {
                if (!copied) {
                    progress.dismiss();
                    failed(a.getString(R.string.doksho_save_failed, name));
                } else if (inBook || !ds.hasAnnotationChanges()) {
                    copyOut(staged, uri, name, progress);
                } else {
                    saveInto(staged, saved -> {
                        if (saved) {
                            copyOut(staged, uri, name, progress);
                        } else {
                            progress.dismiss();
                            failed(a.getString(R.string.doksho_save_failed, name));
                        }
                    });
                }
            });
        }, "doksho-save-as").start();
    }

    private static boolean copyFile(File from, File to) {
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(to)) {
            copy(in, out);
            return true;
        } catch (IOException e) {
            LOG.e(e);
            return false;
        }
    }

    private void copyOut(final File staged, final Uri uri, final String name, final AlertDialog progress) {
        new Thread(() -> {
            boolean written = false;
            try (InputStream in = new FileInputStream(staged);
                 OutputStream out = a.getContentResolver().openOutputStream(uri, "w")) {
                if (out != null) {
                    copy(in, out);
                    written = true;
                }
            } catch (Exception e) {
                LOG.e(e);
            }
            //noinspection ResultOfMethodCallIgnored
            staged.delete();
            final boolean ok = written;
            ui.post(() -> {
                progress.dismiss();
                if (ok) {
                    DokshoViews.toast(a, a.getString(R.string.doksho_save_done, name));
                    close.run();
                } else {
                    failed(a.getString(R.string.doksho_save_failed, name));
                }
            });
        }, "doksho-save-out").start();
    }

    private void saveAs(final File target) {
        final AlertDialog progress = progress();
        new Thread(() -> {
            final boolean ok = copyFile(book, target);
            ui.post(() -> {
                if (!ok) {
                    progress.dismiss();
                    failed(a.getString(R.string.doksho_save_failed, target.getAbsolutePath()));
                    return;
                }
                if (target.getParentFile() != null) {
                    a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                            .putString(LAST_DIR, target.getParentFile().getAbsolutePath()).apply();
                }
                if (inBook || !ds.hasAnnotationChanges()) {
                    // the copy already carried the edits, or there were none
                    progress.dismiss();
                    DokshoViews.toast(a, a.getString(R.string.doksho_save_done, target.getAbsolutePath()));
                    close.run();
                    return;
                }
                // the original's bytes are in place: the edits append to them
                saveInto(target, saved -> {
                    progress.dismiss();
                    if (saved) {
                        DokshoViews.toast(a, a.getString(R.string.doksho_save_done, target.getAbsolutePath()));
                        close.run();
                    } else {
                        //noinspection ResultOfMethodCallIgnored
                        target.delete();
                        failed(a.getString(R.string.doksho_save_failed, target.getAbsolutePath()));
                    }
                });
            });
        }, "doksho-save-as").start();
    }

    // ---- plumbing --------------------------------------------------------------------------------

    private interface Saved {
        void on(boolean ok);
    }

    /** The open document's edits into a file holding the bytes it was opened from. */
    private void saveInto(final File file, final Saved done) {
        ds.runEdit(() -> {
            boolean ok = false;
            TempHolder.lock.lock();
            try {
                CodecDocument d = ds.getCodecDocument();
                if (d != null && !d.isRecycled()) ok = DokshoPdf.save(d.getDocumentHandle(), file.getAbsolutePath());
            } catch (Throwable e) {
                LOG.e(e);
            } finally {
                TempHolder.lock.unlock();
            }
            final boolean r = ok;
            ui.post(() -> done.on(r));
        });
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[256 * 1024];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush();
    }

    private AlertDialog progress() {
        LinearLayout box = DokshoViews.infoBox(a, a.getString(R.string.doksho_save_saving), where());
        AlertDialog d = DokshoViews.boxDialog(a, box, false);
        d.show();
        DokshoViews.transparentWindow(d);
        return d;
    }

    /** A failure: say so, then ask again (the edits are still in the open book). */
    private void failed(String msg) {
        DokshoViews.showInfo(a, a.getString(R.string.doksho_save_title), msg, true, stay ? this::saveAs : this::dialog);
    }
}
