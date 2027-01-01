package shiroikuma.doksho;

import android.app.Activity;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.foobnix.StringResponse;
import com.foobnix.android.utils.LOG;
import com.foobnix.dao2.FileMeta;
import com.foobnix.model.AppData;
import com.foobnix.model.AppState;
import com.foobnix.pdf.SlidingTabLayout;
import com.foobnix.pdf.info.Android6;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.R;
import com.foobnix.android.utils.StringDB;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.info.view.AlertDialogs;
import com.foobnix.pdf.info.widget.ShareDialog;
import com.foobnix.pdf.info.wrapper.DocumentController;
import com.foobnix.sys.TempHolder;
import com.foobnix.ui2.AppDB;
import com.foobnix.ui2.MainTabs2;
import com.foobnix.ui2.adapter.DefaultListeners;
import com.foobnix.ui2.adapter.FileMetaAdapter;
import com.foobnix.ui2.fragment.BrowseFragment2;

import org.ebookdroid.droids.FolderContext;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import shiroikuma.doksho.files.FileDialog;

/**
 * The Directories tab in the form of our file dialog ({@link FileDialog.Mode#BROWSE}; 白い熊, 2027-01-01: “It
 * should use our interface, modified for the functionalities here”). It stands over Librera's own list, which
 * comes forward only for what has no path: without the All files access, and for an address of a provider
 * that was added through Android's picker.
 */
public final class DokshoBrowse {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;

    private final BrowseFragment2 tab;
    private final Activity a;
    private final View librera;
    private final FrameLayout page;
    private final FileMetaAdapter books = new FileMetaAdapter();
    @Nullable
    private FileDialog ours;
    private int stamp;

    public DokshoBrowse(@NonNull BrowseFragment2 tab, @NonNull View librera) {
        this.tab = tab;
        this.a = tab.requireActivity();
        this.librera = librera;
        page = new FrameLayout(a);
        page.setBackgroundColor(DokshoViews.ground());
        page.addView(librera, new FrameLayout.LayoutParams(MATCH, MATCH));
        // Librera's menu of a book tells its list that the book is gone
        books.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onChanged() {
                refresh();
            }
        });
        final ViewTreeObserver.OnPreDrawListener room = () -> {
            keepClear();
            return true;
        };
        page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View v) {
                v.getViewTreeObserver().addOnPreDrawListener(room);
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(room);
            }
        });
    }

    @NonNull
    public View view() {
        return page;
    }

    public boolean isShown() {
        return ours != null && ours.view().getVisibility() == View.VISIBLE;
    }

    /** Shows the directory in our form; false where Librera's own list has to. */
    public boolean shows(@Nullable String path) {
        File at = directory(path);
        if (at == null) {
            if (ours != null) ours.view().setVisibility(View.GONE);
            librera.setVisibility(View.VISIBLE);
            return false;
        }
        librera.setVisibility(View.GONE);
        if (ours == null || stamp != DokshoUi.stamp()) {
            build(at);
        } else {
            ours.view().setVisibility(View.VISIBLE);
            ours.go(at);
        }
        return true;
    }

    private void build(File at) {
        if (ours != null) {
            ours.close();
            page.removeView(ours.view());
        }
        stamp = DokshoUi.stamp();
        page.setBackgroundColor(DokshoViews.ground());
        ours = new FileDialog(a, at, new Tab());
        page.addView(ours.view(), new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    /** The directory a path or an address stands for, the nearest one above it that is there; null without one. */
    @Nullable
    private File directory(@Nullable String path) {
        if (path == null || !Android6.canWrite(a) || !DokshoFileDialog.hasAccess(a)) return null;
        if (ExtUtils.isExteralSD(path)) path = ExtUtils.getSafTreePath(path);
        if (path == null || !path.startsWith("/")) return null;
        File f = new File(path);
        while (f != null && !f.isDirectory()) f = f.getParentFile();
        return f == null || f.getPath().equals("/") && !path.equals("/") ? Environment.getExternalStorageDirectory() : f;
    }

    /** Reads the list again; false while Librera's own is shown. */
    public boolean refresh() {
        if (!isShown()) return false;
        ours.refresh();
        return true;
    }

    /** The page comes forward again: with the access granted meanwhile, or in other colours. */
    public boolean again() {
        if (isShown() && stamp == DokshoUi.stamp()) return refresh();
        return shows(AppState.get().displayPath);
    }

    public boolean back() {
        return ours != null && ours.back();
    }

    public void close() {
        if (ours != null) ours.close();
    }

    /** The main screen runs under the system's bars and under its own tabs: the page keeps clear of both. */
    private void keepClear() {
        WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(page);
        boolean keyboard = insets != null && insets.isVisible(WindowInsetsCompat.Type.ime());
        if (ours != null) ours.setKeyboard(keyboard);
        if (!(a instanceof MainTabs2)) return;
        Insets bars = DocumentController.keptClearOf(a, insets);
        int top = bars.top;
        if (!SlidingTabLayout.isFloating()) {
            View strip = a.findViewById(R.id.imageParent1);
            top = strip == null ? 0 : strip.getHeight();
        }
        int bottom = SlidingTabLayout.floatingSpace() + bars.bottom;
        if (keyboard) bottom = Math.max(bottom, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom);
        if (page.getPaddingTop() != top || page.getPaddingBottom() != bottom) page.setPadding(0, top, 0, bottom);
    }

    // ---- what is the tab's own -------------------------------------------------------------------

    private final class Tab implements FileDialog.Browser {

        @Override
        public void onAt(@NonNull File dir) {
            AppState.get().displayPath = dir.getPath();
            BookCSS.get().dirLastPath = dir.getPath();
        }

        @Override
        public void onBook(@NonNull File book) {
            DefaultListeners.getOnItemClickListener(a).onResultRecive(new FileMeta(book.getPath()));
        }

        @Override
        public void onBookMenu(@NonNull File book) {
            DefaultListeners.onLongClickChooser(a, books).onResultRecive(new FileMeta(book.getPath()));
        }

        @Override
        public void onFavourite(@NonNull File file, boolean now) {
            FileMeta meta = AppDB.get().getOrCreate(file.getPath());
            if (file.isDirectory()) meta.setCusType(FileMetaAdapter.DISPLAY_TYPE_DIRECTORY);
            meta.setPathTxt(file.getName());
            meta.setIsStar(!now); // Librera's own turns it round
            DefaultListeners.getOnStarClick(a).onResultRecive(meta, null);
        }

        @NonNull
        @Override
        public Set<String> favourites() {
            try {
                return AppData.get().getFavoritePaths();
            } catch (RuntimeException e) {
                LOG.e(e);
                return Collections.emptySet();
            }
        }

        @NonNull
        @Override
        public Set<String> readBooks() {
            Set<String> out = new HashSet<>();
            if (isHidingRead()) for (FileMeta m : AppDB.get().getAllWithProgress()) out.add(m.getPath());
            return out;
        }

        @Override
        public boolean isShown(@NonNull File file) {
            return ExtUtils.isBrowseSupported(file.getName());
        }

        @Override
        public boolean isPasting() {
            return TempHolder.get().copyFromPath != null;
        }

        @Override
        public void onPaste(@NonNull File dir) {
            ShareDialog.dirLongPress(a, dir.getPath(), DokshoBrowse.this::refresh);
        }

        @Override
        public void onDelete(@NonNull File dir) {
            tab.deleteFolderPopup(a, dir.getPath());
        }

        @Override
        public void onNewText(@NonNull File dir) {
            AlertDialogs.editFileTxt(a, null, dir, new StringResponse() {
                @Override
                public boolean onResultRecive(String string) {
                    refresh();
                    return false;
                }
            });
        }

        @Override
        public void onAsBook(@NonNull File dir, @NonNull List<File> pictures) {
            List<FileMeta> all = new ArrayList<>();
            for (File f : pictures) all.add(new FileMeta(f.getPath()));
            ExtUtils.showDocumentWithoutDialog2(a, FolderContext.genarateXML(all, dir.getPath(), true));
        }

        @Override
        public boolean isHidingRead() {
            return AppState.get().isHideReadBook;
        }

        @Override
        public void setHidingRead(boolean hide) {
            AppState.get().isHideReadBook = hide;
            TempHolder.listHash++;
        }

        @Override
        public boolean isAllShown() {
            return AppState.get().isDisplayAllFilesInFolder;
        }

        @Override
        public void setAllShown(boolean all) {
            AppState.get().isDisplayAllFilesInFolder = all;
        }

        @Override
        public void onAddStorage() {
            DokshoPlaces.addStorage(a, this::onStorage);
        }

        @NonNull
        @Override
        public List<String[]> storages() {
            List<String[]> out = new ArrayList<>();
            for (String saf : new LinkedHashSet<>(StringDB.asList(BookCSS.get().pathSAF))) {
                if (saf == null || saf.isEmpty()) continue;
                String path = ExtUtils.getSafTreePath(saf);
                try {
                    out.add(new String[]{path != null ? name(path) : DocumentsContract.getTreeDocumentId(Uri.parse(saf)), saf});
                } catch (RuntimeException e) {
                    LOG.e(e); // no address of a tree
                }
            }
            for (String path : DokshoPlaces.storages()) out.add(new String[]{name(path), path});
            return out;
        }

        private String name(String path) {
            String own = Environment.getExternalStorageDirectory().getPath();
            return path.startsWith(own + "/") ? path.substring(own.length() + 1) : path;
        }

        @Override
        public void onStorage(@NonNull String address) {
            tab.displayAnyPath(address);
        }

        @Override
        public void onForget(@NonNull String address) {
            if (ExtUtils.isExteralSD(address)) {
                StringDB.delete(BookCSS.get().pathSAF, address, db -> BookCSS.get().pathSAF = db);
            } else {
                DokshoPlaces.forget(address);
            }
        }
    }
}
