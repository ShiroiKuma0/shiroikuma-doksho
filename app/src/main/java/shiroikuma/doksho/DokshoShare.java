package shiroikuma.doksho;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.pdf.info.AppsConfig;

import shiroikuma.doksho.share.SharePanel;

/**
 * The one way anything is shared from the app: our own dialog ({@link SharePanel}), never the system's
 * sheet. Upstream's call sites hand over what they gave to {@code Intent.createChooser}.
 */
public final class DokshoShare {

    private DokshoShare() {
    }

    /** @param title the title of the system's sheet, where that one has to stand in */
    public static void start(@NonNull Context c, @NonNull Intent send, @Nullable CharSequence title) {
        Activity a = activityOf(c);
        if (a != null && AppsConfig.IS_DOKSHO) {
            SharePanel.show(a, send);
            return;
        }
        Intent sheet = Intent.createChooser(send, title);
        if (a == null) sheet.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        c.startActivity(sheet);
    }

    @Nullable
    private static Activity activityOf(@Nullable Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }
}
