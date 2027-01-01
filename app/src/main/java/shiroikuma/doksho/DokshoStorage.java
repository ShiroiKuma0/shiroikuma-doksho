package shiroikuma.doksho;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.OpenerActivity;
import com.foobnix.android.utils.LOG;
import com.foobnix.librerax.LibreraXActivity;
import com.foobnix.pdf.info.R;
import com.foobnix.tts.TTSActivity;
import com.foobnix.ui2.CloudrailActivity;
import com.foobnix.ui2.MainTabs2;
import com.foobnix.zipmanager.SendReceiveActivity;

import shiroikuma.doksho.files.SystemPicker;
import shiroikuma.doksho.share.PickDestination;

/**
 * All files access, checked at every start by hand (black-yellow-theme skill, “All files access is requested
 * at the start”, 白い熊, 2026-12-31): where it is missing, a dialog of ours over the first screen, once per
 * start; “Grant” opens Android's page for this app, as there is no shorter way. After “Not now” Android's
 * picker is the fallback, and the next start asks again. The dialog waits until the screen is free: no other
 * dialog over it, and not on the lock screen.
 *
 * <p>A book another app sends does not get the dialog. {@link OpenerActivity} opens Android's page by itself
 * before it resolves the file (白い熊, 2026-10-05): without the access a PDF in shared storage can be seen but
 * not opened.
 */
public final class DokshoStorage {

    public static final int REQUEST_CODE = 0x5D0C;
    private static final long LOOK_AGAIN_MS = 400;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean processSeen;
    /** This start has not been asked about yet. */
    private static boolean due;
    /** Android's page was opened from the dialog: the answer is looked at on the way back. */
    private static boolean asked;
    @Nullable
    private static Activity front;

    private DokshoStorage() {
    }

    public static boolean granted() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager();
    }

    /** Opens the system's All files access page; {@code forResult} reports back to the activity. */
    public static boolean request(@NonNull Activity a, boolean forResult) {
        return !granted() && openPage(a, forResult);
    }

    /** The page with the switch, whether it is on or off. */
    static boolean openPage(@NonNull Activity a, boolean forResult) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false;
        Intent page = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.fromParts("package", a.getPackageName(), null));
        for (Intent i : new Intent[]{page, new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)}) {
            try {
                if (forResult) a.startActivityForResult(i, REQUEST_CODE);
                else a.startActivity(i);
                return true;
            } catch (Exception e) {
                LOG.e(e);
            }
        }
        return false;
    }

    // ---- the start -------------------------------------------------------------------------------

    /** From the launcher, or back into an app the system had closed; never by another app's request. */
    private static boolean isStartByHand(Activity a, @Nullable Bundle saved) {
        if (isEntry(a)) return false;
        if (saved != null) return !processSeen;
        Intent i = a.getIntent();
        // not at the root of its task, the main screen only gives way to the app that is running already
        return a instanceof MainTabs2 && a.isTaskRoot() && i != null && i.hasCategory(Intent.CATEGORY_LAUNCHER);
    }

    /** What other apps open, and what only passes an answer on. */
    private static boolean isEntry(Activity a) {
        return a instanceof OpenerActivity || a instanceof SendReceiveActivity || a instanceof TTSActivity
                || a instanceof CloudrailActivity || a instanceof LibreraXActivity
                || a instanceof SystemPicker || a instanceof PickDestination;
    }

    private static final Runnable LOOK = new Runnable() {
        @Override
        public void run() {
            Activity a = front;
            if (!due || a == null || a.isFinishing()) return;
            if (granted()) {
                due = false;
                return;
            }
            // Without the focus another dialog stands over the screen: ours comes right after it.
            KeyguardManager lock = (KeyguardManager) a.getSystemService(Context.KEYGUARD_SERVICE);
            if (!a.hasWindowFocus() || lock != null && lock.isKeyguardLocked()) {
                MAIN.postDelayed(this, LOOK_AGAIN_MS);
                return;
            }
            due = false;
            ask(a);
        }
    };

    private static void ask(@NonNull final Activity a) {
        LinearLayout box = DokshoViews.infoBox(a, a.getString(R.string.doksho_access_title), a.getString(R.string.doksho_access_why));
        final AlertDialog dialog = DokshoViews.boxDialog(a, box, true);
        LinearLayout buttons = DokshoViews.buttonRow(a);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        buttons.addView(DokshoViews.pill(a, a.getString(R.string.doksho_access_later), v -> dialog.dismiss()));
        buttons.addView(new View(a), new LinearLayout.LayoutParams(0, 0, 1f));
        buttons.addView(DokshoViews.mainPill(a, a.getString(R.string.doksho_access_grant), false, v -> {
            dialog.dismiss();
            asked = openPage(a, false);
        }));
        box.addView(buttons);
        dialog.show();
        DokshoViews.transparentWindow(dialog);
    }

    public static void register(@NonNull Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity a, @Nullable Bundle saved) {
                if (isStartByHand(a, saved)) due = true;
                processSeen = true;
            }

            @Override
            public void onActivityResumed(@NonNull Activity a) {
                if (isEntry(a)) return;
                front = a;
                if (asked) {
                    asked = false;
                    if (granted() && a instanceof MainTabs2) ((MainTabs2) a).onAccessGranted();
                }
                MAIN.removeCallbacks(LOOK);
                if (due) MAIN.postDelayed(LOOK, LOOK_AGAIN_MS);
            }

            @Override
            public void onActivityPaused(@NonNull Activity a) {
                if (front != a) return;
                front = null;
                MAIN.removeCallbacks(LOOK);
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        });
    }
}
