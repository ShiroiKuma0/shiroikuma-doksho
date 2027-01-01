package shiroikuma.doksho;

import android.app.Activity;
import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.HandlerThread;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.FileProvider;
import androidx.documentfile.provider.DocumentFile;

import com.foobnix.pdf.info.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * 白い熊 読書 UI → Diagnostics. Every diagnostic behind its own switch, all off by default — off
 * means nothing is watched and nothing is written. The same contract as 白い熊 地図's Diagnostics.
 *
 * <p>Files go to “/sdcard/Android/data/shiroikuma.doksho/files/diag/” (readable with adb), one per
 * kind per day, never “.log” (EMUI's nightly clean-up deletes those as junk):
 * <ul>
 *   <li>{@code doksho-diag_<day>.txt} — screen leaks, marks, switches turned on and off;</li>
 *   <li>{@code doksho-crash_<day>.txt} — every uncaught exception with its stack, screen and book;</li>
 *   <li>{@code doksho-heap_<day>_<HH-mm-ss>.hprof} — a heap dump on the day's first leak (the release
 *       build is not debuggable, so {@code am dumpheap} is refused; the app may dump itself).</li>
 * </ul>
 *
 * <p>Leaks: every destroyed screen is held weakly; {@link #CHECK_MS} later the heap is collected and a
 * screen still reachable is written down, with how many destroyed screens are still alive. Only class
 * names and strings are kept — this watcher must never be the thing that leaks.
 */
public final class DokshoDiag {

    private static final String PREFS = "doksho_diag";
    public static final String DIR = "diag";
    static final String P_DIAG = "doksho-diag_";
    static final String P_CRASH = "doksho-crash_";
    static final String P_HEAP = "doksho-heap_";
    private static final String KEY_KEEP_DAYS = "keep_days";
    private static final String CHANNEL = "doksho_diag";
    private static final int NOTIFICATION_ID = 0x0D1A6;
    public static final String ACTION_MARK = "shiroikuma.doksho.action.DIAG_MARK";
    public static final String ACTION_ALL_OFF = "shiroikuma.doksho.action.DIAG_ALL_OFF";
    /** A day's text file stops growing here, so a runaway logger cannot fill the phone. */
    private static final long DAY_CAP = 16L * 1024 * 1024;
    static final long CHECK_MS = 10_000;

    public enum Kind {
        LEAKS("leaks", R.string.doksho_diag_leaks, R.string.doksho_diag_leaks_desc),
        HEAP("heap", R.string.doksho_diag_heap, R.string.doksho_diag_heap_desc),
        CRASHES("crashes", R.string.doksho_diag_crashes, R.string.doksho_diag_crashes_desc);

        public final String key;
        public final int titleRes;
        public final int descRes;

        Kind(String key, int titleRes, int descRes) {
            this.key = key;
            this.titleRes = titleRes;
            this.descRes = descRes;
        }
    }

    private static final boolean[] on = new boolean[Kind.values().length];
    private static volatile boolean anyOn;
    private static volatile Context app;
    private static int marks;
    private static Handler worker;

    /** A destroyed screen, held weakly. */
    private static final class Gone {
        final WeakReference<Activity> ref;
        final String name;
        final long at;
        boolean reported;

        Gone(Activity a) {
            ref = new WeakReference<>(a);
            name = a.getClass().getName();
            at = System.currentTimeMillis();
        }
    }

    private static final List<Gone> gone = new ArrayList<>();
    /** What was on screen last, for a crash line: names only. */
    private static volatile String lastScreen = "";
    private static volatile String lastBook = "";

    private DokshoDiag() {
    }

    /** Load the switches, watch the screens, catch crashes. Once, from {@code LibreraApp.onCreate}. */
    public static void init(@NonNull Application application) {
        app = application.getApplicationContext();
        SharedPreferences p = prefs(app);
        for (Kind k : Kind.values()) on[k.ordinal()] = p.getBoolean(k.key, false);
        updateAny();
        HandlerThread t = new HandlerThread("doksho-diag");
        t.start();
        worker = new Handler(t.getLooper());
        worker.post(() -> {
            migrate(app);
            cleanup(app);
        });
        updateNotification(app);

        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity a, @Nullable Bundle b) {
            }

            @Override
            public void onActivityStarted(@NonNull Activity a) {
            }

            @Override
            public void onActivityResumed(@NonNull Activity a) {
                lastScreen = a.getClass().getSimpleName();
                Uri data = a.getIntent() == null ? null : a.getIntent().getData();
                lastBook = data == null ? "" : String.valueOf(data);
            }

            @Override
            public void onActivityPaused(@NonNull Activity a) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity a) {
                if (!isOn(Kind.LEAKS)) return;
                synchronized (gone) {
                    gone.add(new Gone(a));
                }
                worker.postDelayed(DokshoDiag::checkLeaks, CHECK_MS);
            }
        });
    }

    /** Wraps the handler upstream installed, so a crash is written before Librera's own goes on. */
    public static void installCrashHandler() {
        final Thread.UncaughtExceptionHandler next = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            try {
                if (isOn(Kind.CRASHES)) writeCrash(thread, e);
            } catch (Throwable ignored) {
                // the crash goes on to upstream's handler regardless
            }
            if (next != null) next.uncaughtException(thread, e);
        });
    }

    public static boolean isOn(@NonNull Kind k) {
        return on[k.ordinal()];
    }

    public static boolean isAnyOn() {
        return anyOn;
    }

    public static void set(@NonNull Context c, @NonNull Kind k, boolean value) {
        on[k.ordinal()] = value;
        updateAny();
        prefs(c).edit().putBoolean(k.key, value).apply();
        updateNotification(c);
        line("diag " + k.key + (value ? " on, " + version(c) : " off"), true);
    }

    private static void updateAny() {
        boolean any = false;
        for (boolean b : on) any |= b;
        anyOn = any;
    }

    private static String version(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }

    // ---- leaks -----------------------------------------------------------------------------------

    private static void checkLeaks() {
        if (!isOn(Kind.LEAKS)) {
            synchronized (gone) {
                gone.clear();
            }
            return;
        }
        Runtime.getRuntime().gc();
        System.runFinalization();
        Runtime.getRuntime().gc();
        long now = System.currentTimeMillis();
        List<String> leaked = new ArrayList<>();
        int alive = 0;
        synchronized (gone) {
            for (Iterator<Gone> it = gone.iterator(); it.hasNext(); ) {
                Gone g = it.next();
                if (g.ref.get() == null) {
                    if (g.reported) line("freed " + g.name + " after " + (now - g.at) / 1000 + " s", false);
                    it.remove();
                    continue;
                }
                alive++;
                if (!g.reported && now - g.at >= CHECK_MS) {
                    g.reported = true;
                    leaked.add(g.name + " (closed " + clock(g.at) + ")");
                }
            }
        }
        if (leaked.isEmpty()) return;
        for (String s : leaked) {
            line("leak " + s + " — still held " + CHECK_MS / 1000 + " s after it closed; closed screens alive: " + alive,
                    false);
        }
        if (isOn(Kind.HEAP)) heapDumpOncePerDay();
    }

    private static void heapDumpOncePerDay() {
        File d = dir(app);
        if (d == null) return;
        String prefix = P_HEAP + day(System.currentTimeMillis());
        File[] today = d.listFiles((x, n) -> n.startsWith(prefix));
        if (today != null && today.length > 0) return;
        File f = new File(d, prefix + "_" + new SimpleDateFormat("HH-mm-ss", Locale.US).format(new Date()) + ".hprof");
        try {
            line("heap dump → " + f.getName(), false);
            Debug.dumpHprofData(f.getAbsolutePath());
            line("heap dump done, " + humanSize(f.length()), false);
        } catch (Throwable e) {
            line("heap dump failed: " + e, false);
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    // ---- crashes ---------------------------------------------------------------------------------

    private static void writeCrash(Thread thread, Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        long now = System.currentTimeMillis();
        String text = "==== " + clock(now) + " crash in thread " + thread.getName() + ", " + version(app) + "\n"
                + "screen: " + lastScreen + "\n"
                + (lastBook.isEmpty() ? "" : "book: " + lastBook + "\n")
                + sw + "\n";
        append(new File(dir(app), P_CRASH + day(now) + ".txt"), text);
        line("crash " + e.getClass().getName() + " — see " + P_CRASH + day(now) + ".txt", true);
    }

    // ---- writing ---------------------------------------------------------------------------------

    /** One line in the day's diag file; {@code always} writes it even with every switch off. */
    static void line(@NonNull String text, boolean always) {
        if (!always && !anyOn) return;
        Context c = app;
        File d = c == null ? null : dir(c);
        if (d == null) return;
        long now = System.currentTimeMillis();
        append(new File(d, P_DIAG + day(now) + ".txt"), clock(now) + " " + text + "\n");
    }

    /** Opened, appended and closed each time — a file deleted meanwhile is simply made anew. */
    private static synchronized void append(@Nullable File f, @NonNull String text) {
        if (f == null || f.length() > DAY_CAP) return;
        try (OutputStream out = new FileOutputStream(f, true)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
            // nowhere to write: diagnostics never break the app
        }
    }

    private static String day(long t) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(t));
    }

    private static String clock(long t) {
        return new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date(t));
    }

    @Nullable
    public static File dir(@Nullable Context c) {
        Context ctx = c != null ? c : app;
        File base = ctx == null ? null : ctx.getExternalFilesDir(null);
        if (base == null) return null;
        File d = new File(base, DIR);
        return d.isDirectory() || d.mkdirs() ? d : null;
    }

    private static SharedPreferences prefs(@NonNull Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** No diag file is ever “.log”: rename any that are (from an older build or by hand). */
    private static void migrate(@NonNull Context c) {
        File d = dir(c);
        File[] old = d == null ? null : d.listFiles((x, n) -> n.endsWith(".log"));
        if (old == null) return;
        for (File f : old) {
            File to = new File(d, f.getName().substring(0, f.getName().length() - 4) + ".txt");
            if (!to.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.renameTo(to);
            }
        }
    }

    // ---- what is stored --------------------------------------------------------------------------

    @NonNull
    public static List<File> files(@NonNull Context c) {
        File d = dir(c);
        File[] all = d == null ? null : d.listFiles(File::isFile);
        List<File> list = all == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(all));
        list.sort((a, b) -> a.getName().compareTo(b.getName()));
        return list;
    }

    public static final class Summary {
        public int files;
        public long bytes;
        public String firstDay;
        public String lastDay;
        /** kind → {files, bytes}; kind → day → {first, last} time of change. */
        public final TreeMap<String, long[]> kinds = new TreeMap<>();
        public final TreeMap<String, TreeMap<String, long[]>> days = new TreeMap<>();
    }

    @NonNull
    public static Summary summarize(@NonNull Context c) {
        Summary s = new Summary();
        for (File f : files(c)) {
            s.files++;
            s.bytes += f.length();
            String day = dayOf(f.getName());
            if (day != null) {
                if (s.firstDay == null || day.compareTo(s.firstDay) < 0) s.firstDay = day;
                if (s.lastDay == null || day.compareTo(s.lastDay) > 0) s.lastDay = day;
            }
            String kind = kindOf(f.getName());
            long[] k = s.kinds.get(kind);
            if (k == null) s.kinds.put(kind, new long[]{1, f.length()});
            else {
                k[0]++;
                k[1] += f.length();
            }
            if (day != null) {
                TreeMap<String, long[]> perDay = s.days.get(kind);
                if (perDay == null) s.days.put(kind, perDay = new TreeMap<>());
                long t = f.lastModified();
                long[] span = perDay.get(day);
                if (span == null) perDay.put(day, new long[]{t, t});
                else {
                    span[0] = Math.min(span[0], t);
                    span[1] = Math.max(span[1], t);
                }
            }
        }
        return s;
    }

    @NonNull
    static String kindOf(@NonNull String name) {
        if (name.startsWith(P_DIAG)) return "diag";
        if (name.startsWith(P_CRASH)) return "crash";
        if (name.startsWith(P_HEAP)) return "heap";
        return "other";
    }

    @Nullable
    private static String dayOf(@NonNull String name) {
        int us = name.indexOf('_');
        return us >= 0 && name.length() >= us + 11 ? name.substring(us + 1, us + 11) : null;
    }

    @NonNull
    public static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.ROOT, "%.1f KB", bytes / 1024f);
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024f * 1024f));
    }

    // ---- keeping, marking, the notification ------------------------------------------------------

    public static int getKeepDays(@NonNull Context c) {
        return prefs(c).getInt(KEY_KEEP_DAYS, 0);
    }

    public static void setKeepDays(@NonNull Context c, int days) {
        prefs(c).edit().putInt(KEY_KEEP_DAYS, Math.max(0, days)).apply();
    }

    /** Deletes the files of days older than the kept ones; 0 days keeps everything. */
    public static int cleanup(@NonNull Context c) {
        int keep = getKeepDays(c);
        if (keep <= 0) return 0;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -(keep - 1));
        String oldestKept = day(cal.getTimeInMillis());
        int n = 0;
        for (File f : files(c)) {
            String day = dayOf(f.getName());
            if (day != null && day.compareTo(oldestKept) < 0 && f.delete()) n++;
        }
        return n;
    }

    /** Runs {@link #cleanup} off the main thread (leaving the page). */
    public static void cleanupLater(@NonNull Context c) {
        final Context a = c.getApplicationContext();
        if (worker != null) worker.post(() -> cleanup(a));
    }

    /** A numbered marker: “something happened here”. Returns its number, 0 when nothing records. */
    public static int mark(@NonNull String from) {
        if (!anyOn) return 0;
        int n = ++marks;
        line("mark #" + n + " from " + from, true);
        return n;
    }

    /** While any switch is on, an ongoing notification says so, with Mark and Turn all off. */
    public static void updateNotification(@NonNull Context context) {
        Context c = context.getApplicationContext();
        try {
            NotificationManagerCompat nm = NotificationManagerCompat.from(c);
            if (!anyOn) {
                nm.cancel(NOTIFICATION_ID);
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(new NotificationChannel(CHANNEL,
                        c.getString(R.string.doksho_diag_channel), NotificationManager.IMPORTANCE_LOW));
            }
            StringBuilder which = new StringBuilder();
            for (Kind k : Kind.values()) {
                if (on[k.ordinal()]) which.append(which.length() > 0 ? ", " : "").append(c.getString(k.titleRes));
            }
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
            NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL)
                    .setSmallIcon(R.drawable.ic_notification_librera)
                    .setContentTitle(c.getString(R.string.doksho_diag_recording))
                    .setContentText(which)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(which))
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setPriority(NotificationCompat.PRIORITY_LOW)
                    .addAction(0, c.getString(R.string.doksho_diag_mark), PendingIntent.getBroadcast(c, 1,
                            new Intent(ACTION_MARK).setClass(c, DokshoDiagReceiver.class), flags))
                    .addAction(0, c.getString(R.string.doksho_diag_all_off), PendingIntent.getBroadcast(c, 2,
                            new Intent(ACTION_ALL_OFF).setClass(c, DokshoDiagReceiver.class), flags));
            Intent open = new Intent(c, DokshoUiActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            b.setContentIntent(PendingIntent.getActivity(c, 3, open, flags));
            nm.notify(NOTIFICATION_ID, b.build());
        } catch (Exception ignored) {
            // no notification permission: recording goes on regardless
        }
    }

    public static void allOff(@NonNull Context c) {
        line("diag all off from the notification", true);
        SharedPreferences.Editor e = prefs(c).edit();
        for (Kind k : Kind.values()) {
            on[k.ordinal()] = false;
            e.putBoolean(k.key, false);
        }
        e.apply();
        updateAny();
        updateNotification(c);
    }

    // ---- share, export, purge --------------------------------------------------------------------

    @Nullable
    public static Intent shareIntent(@NonNull Context c) {
        ArrayList<Uri> uris = new ArrayList<>();
        for (File f : files(c)) uris.add(FileProvider.getUriForFile(c, c.getPackageName() + ".provider", f));
        if (uris.isEmpty()) return null;
        Intent send = new Intent(Intent.ACTION_SEND_MULTIPLE)
                .setType("*/*")
                .putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                .putExtra(Intent.EXTRA_SUBJECT, Doksho.NAME + " diagnostics")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return send;
    }

    /**
     * Copies every diag file into a new “<yyyy-MM-dd_HH-mm-ss>_doksho-diag” subdirectory of the
     * chosen directory; returns its name.
     */
    @NonNull
    public static String export(@NonNull Context c, @NonNull Uri chosen) throws Exception {
        String name = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date()) + "_doksho-diag";
        byte[] buf = new byte[256 * 1024];
        if (!"file".equals(chosen.getScheme()) || chosen.getPath() == null) return exportToTree(c, chosen, name, buf);
        File root = new File(chosen.getPath());
        if (!root.isDirectory() || !root.canWrite()) throw new IllegalStateException(c.getString(R.string.doksho_diag_export_not_writable));
        File sub = new File(root, name);
        if (!sub.mkdirs()) throw new IllegalStateException(c.getString(R.string.doksho_diag_export_not_writable));
        for (File f : files(c)) {
            try (InputStream in = new FileInputStream(f);
                 OutputStream os = new FileOutputStream(new File(sub, f.getName()))) {
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
        }
        return name;
    }

    /** The same into a directory of Android's own picker, which answers when the All files access is missing. */
    private static String exportToTree(Context c, Uri tree, String name, byte[] buf) throws Exception {
        DocumentFile root = DocumentFile.fromTreeUri(c, tree);
        DocumentFile sub = root == null || !root.canWrite() ? null : root.createDirectory(name);
        if (sub == null) throw new IllegalStateException(c.getString(R.string.doksho_diag_export_not_writable));
        for (File f : files(c)) {
            DocumentFile out = sub.createFile("application/octet-stream", f.getName());
            if (out == null) throw new IllegalStateException(f.getName());
            try (InputStream in = new FileInputStream(f);
                 OutputStream os = c.getContentResolver().openOutputStream(out.getUri())) {
                if (os == null) throw new IllegalStateException(f.getName());
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
        }
        return name;
    }

    /** Deletes every diag file; returns how many went. */
    public static int purge(@NonNull Context c) {
        int n = 0;
        for (File f : files(c)) if (f.delete()) n++;
        return n;
    }
}
