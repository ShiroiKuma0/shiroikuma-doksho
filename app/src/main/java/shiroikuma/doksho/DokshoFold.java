package shiroikuma.doksho;

import android.app.Activity;
import android.content.res.Configuration;

import androidx.annotation.NonNull;

import com.foobnix.pdf.info.ExtUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Folding and unfolding the phone while a book is open in Scroll mode. The flavour's manifest says that
 * the reader takes such a change itself, so that Android no longer closes it, and with it an open dialog
 * (Save as, the share dialog) and the edits not yet saved. A PDF is laid out for the new width in place,
 * the way upstream does it when the screen turns. A text book has to be set anew: it is opened again,
 * as Android did it.
 */
public final class DokshoFold {

    /** The screen each activity was opened on: size class, smallest width, density. */
    private static final Map<Activity, int[]> OPENED = new WeakHashMap<>();

    private DokshoFold() {
    }

    static void created(@NonNull Activity a) {
        OPENED.put(a, screen(a.getResources().getConfiguration()));
    }

    private static int[] screen(Configuration c) {
        return new int[]{c.screenLayout, c.smallestScreenWidthDp, c.densityDpi};
    }

    /** Whether the reader is being opened again for the new screen, so that nothing else is to be done. */
    public static boolean reopened(@NonNull Activity a, @NonNull Configuration now) {
        int[] was = OPENED.get(a);
        if (was == null || Arrays.equals(was, screen(now)) || a.isFinishing()) return false;
        if (!ExtUtils.isTextFomat(a.getIntent())) return false;
        a.recreate();
        return true;
    }
}
