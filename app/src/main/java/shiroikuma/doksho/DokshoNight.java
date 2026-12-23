package shiroikuma.doksho;

import android.graphics.Color;

import com.foobnix.model.AppState;
import com.foobnix.pdf.info.AppsConfig;

/**
 * The reader's night mode, 白い熊-style: a duotone. Every page pixel is placed by its darkness on the
 * line from the night background to the night text colour — black ink becomes full yellow, white
 * paper full black, and every grey the proportional step between (no threshold, so anti-aliased
 * glyphs stay smooth). A black-and-white book therefore turns entirely into yellow on black.
 *
 * <p>The strength blends it with Librera's own night rendering (a plain inversion): 100 % is the
 * pure duotone, lower keeps some of a colour picture's own hues, 0 leaves Librera's night mode as
 * upstream has it. Colours and strength are set on the 白い熊 読書 UI page ("Reading → Night mode").
 *
 * <p>Hooked into Librera's page pipeline at {@code MagicHelper} (the colours and the recolour pass),
 * {@code MuPdfPage} (render un-inverted, then recolour) and {@code RawBitmap.invert} (no second
 * inversion on top).
 *
 * <p><b>Black-yellow night mode</b> ({@link DokshoUi#NIGHT_BY}, the toolbar icon of
 * {@link DokshoNightButton}) is the same duotone at full strength, with each page's own levels
 * first: the grey of its paper is measured and becomes the white point, its darkest print the black
 * point — a scan on grey paper with grey print turns into pure yellow on pure black as well. The
 * levels come from a small render of the whole page ({@code MuPdfPage}, {@code DjvuPage}), so every
 * tile of a page is recoloured alike.
 */
public final class DokshoNight {

    private static int lutStamp = -1;
    private static final int[] LUT_R = new int[256];
    private static final int[] LUT_G = new int[256];
    private static final int[] LUT_B = new int[256];

    private DokshoNight() {
    }

    /** Set on the rendering thread while a library cover is drawn: covers keep their own colours. */
    private static final ThreadLocal<Boolean> COVER = new ThreadLocal<>();

    public static void coverBegin() {
        COVER.set(Boolean.TRUE);
    }

    public static void coverEnd() {
        COVER.remove();
    }

    /** True while a page is being drawn in our night mode. */
    public static boolean active() {
        return AppsConfig.IS_DOKSHO && !AppState.get().isDayNotInvert
                && (DokshoUi.i(DokshoUi.NIGHT_STRENGTH) > 0 || DokshoUi.b(DokshoUi.NIGHT_BY)) && COVER.get() == null;
    }

    /**
     * Whether Librera's paper picture (its default, laid over every page of Book mode at about a
     * third) is left out: always, unless {@link DokshoUi#PAPER_PICTURE} asks for it - and then still
     * while our night mode is on, on whatever thread: the night paper is its colour.
     */
    public static boolean plainPaper() {
        if (!AppsConfig.IS_DOKSHO) return false;
        if (!DokshoUi.b(DokshoUi.PAPER_PICTURE)) return true; // by day too, unless asked for
        return !AppState.get().isDayNotInvert
                && (DokshoUi.i(DokshoUi.NIGHT_STRENGTH) > 0 || DokshoUi.b(DokshoUi.NIGHT_BY));
    }

    /** True while the night mode is the black-yellow one: full duotone, each page's own levels. */
    public static boolean blackYellow() {
        return AppsConfig.IS_DOKSHO && !AppState.get().isDayNotInvert && DokshoUi.b(DokshoUi.NIGHT_BY);
    }

    /**
     * The toolbar icon. Alone in the bar (Librera's sun / moon button hidden, the default) it switches
     * between day and the black-yellow night mode. Beside the sun / moon button, which then switches
     * day and night, it goes into the black-yellow night mode from day or from the plain night mode
     * and back to the plain night mode from it.
     */
    public static void toggleBlackYellow() {
        boolean on = blackYellow();
        if (DokshoUi.b(DokshoUi.NIGHT_SUN_BUTTON)) {
            DokshoUi.set(DokshoUi.NIGHT_BY, !on);
            AppState.get().isDayNotInvert = false;
        } else {
            if (!on) DokshoUi.set(DokshoUi.NIGHT_BY, true);
            AppState.get().isDayNotInvert = on;
        }
    }

    // ---- levels ----------------------------------------------------------------------------------

    /** Levels as one int: black point in the second byte, white point in the first. */
    public static final int NO_LEVELS = 0x00FF;
    /** The longer side of the small whole-page render the levels are measured on. */
    public static final int MEASURE_SIDE = 256;

    private static volatile int levels = NO_LEVELS;
    private static final java.util.LinkedHashMap<String, Integer> MEASURED =
            new java.util.LinkedHashMap<String, Integer>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, Integer> e) {
                    return size() > 600;
                }
            };
    private static String goodBook;
    private static int goodLevels = NO_LEVELS;

    private static String key(int page) {
        return com.foobnix.model.AppSP.get().lastBookPath + "#" + page;
    }

    /** The levels measured for a page of the open book, or null: render it small and {@link #measured}. */
    public static Integer levelsOf(int page) {
        synchronized (MEASURED) {
            return MEASURED.get(key(page));
        }
    }

    /** Takes the small whole-page render (day colours) of a page and answers its levels. */
    public static int measured(int page, int[] pixels) {
        String book = com.foobnix.model.AppSP.get().lastBookPath;
        int lv = measure(pixels);
        synchronized (MEASURED) {
            if (lv < 0) {
                // no paper to be seen (a full-page picture): as the last page of this book that had some
                lv = book != null && book.equals(goodBook) ? goodLevels : NO_LEVELS;
            } else {
                goodBook = book;
                goodLevels = lv;
            }
            MEASURED.put(key(page), lv);
        }
        return lv;
    }

    /** The levels the next {@link #apply(int[])} uses; set by the page about to be recoloured. */
    public static void levels(int lv) {
        levels = lv;
    }

    /**
     * Paper and print of a page: the paper is the tallest narrow peak of the brightness histogram, the
     * white point just under that peak's grain (paper grain then falls on pure night paper),
     * the black point the darkest print. Answers -1 when no light paper covers a good part of the page.
     */
    static int measure(int[] px) {
        int n = px.length;
        if (n == 0) return -1;
        int[] h = new int[256];
        for (int c : px) {
            h[(((c >> 16) & 0xFF) * 299 + ((c >> 8) & 0xFF) * 587 + (c & 0xFF) * 114) / 1000]++;
        }
        int peak = 255, best = -1;
        for (int i = 0; i < 256; i++) {
            int sum = 0;
            for (int j = Math.max(0, i - 2); j <= Math.min(255, i + 2); j++) sum += h[j];
            if (sum >= best) {
                best = sum;
                peak = i;
            }
        }
        int around = 0;
        for (int j = Math.max(0, peak - 12); j <= Math.min(255, peak + 12); j++) around += h[j];
        if (peak < 128 || around < n * 3 / 10) return -1;
        int top = 0;
        for (int j = Math.max(0, peak - 2); j <= Math.min(255, peak + 2); j++) top = Math.max(top, h[j]);
        // the peak's bright side is paper grain alone (its dark side runs into the blurred print):
        // the white point lies as far below the peak as the grain reaches above it
        int hi = peak;
        while (hi < 255 && hi < peak + 20 && h[hi + 1] > top / 20) hi++;
        int white = Math.max(1, peak - (hi - peak) - 2);
        int black = 0, seen = 0, need = Math.max(3, n / 2000);
        while (black < 255 && (seen += h[black]) < need) black++;
        if (white - black < 64) black = Math.max(0, white - 64);
        return (black << 8) | white;
    }

    public static int text() {
        return DokshoUi.i(DokshoUi.C_NIGHT_TEXT);
    }

    public static int bg() {
        return DokshoUi.i(DokshoUi.C_NIGHT_BG);
    }

    private static synchronized void lut() {
        int stamp = DokshoUi.stamp();
        if (stamp == lutStamp) return;
        int t = text(), b = bg();
        for (int ink = 0; ink < 256; ink++) {
            LUT_R[ink] = Color.red(b) + (Color.red(t) - Color.red(b)) * ink / 255;
            LUT_G[ink] = Color.green(b) + (Color.green(t) - Color.green(b)) * ink / 255;
            LUT_B[ink] = Color.blue(b) + (Color.blue(t) - Color.blue(b)) * ink / 255;
        }
        lutStamp = stamp;
    }

    /** Recolour a rendered (day-coloured, un-inverted) page in place, as the night mode in use does. */
    public static void apply(int[] pixels) {
        if (DokshoUi.b(DokshoUi.NIGHT_BY)) apply(pixels, 100, levels);
        else apply(pixels, DokshoUi.i(DokshoUi.NIGHT_STRENGTH), NO_LEVELS);
    }

    /** Recolour at a strength (percent) with levels ({@link #NO_LEVELS}: black is black, white is white). */
    public static void apply(int[] pixels, int s, int lv) {
        lut();
        int keep = 100 - s;
        int black = (lv >> 8) & 0xFF, white = lv & 0xFF;
        if (white <= black) {
            black = 0;
            white = 255;
        }
        int[] inkOf = new int[256];
        for (int l = 0; l < 256; l++) {
            int v = l <= black ? 0 : l >= white ? 255 : (l - black) * 255 / (white - black);
            inkOf[l] = 255 - v;
        }
        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
            int ink = inkOf[(r * 299 + g * 587 + b * 114) / 1000];
            int dr = LUT_R[ink], dg = LUT_G[ink], db = LUT_B[ink];
            if (keep > 0) {
                // blend with the plain inversion Librera's night mode would show
                dr = (dr * s + (255 - r) * keep) / 100;
                dg = (dg * s + (255 - g) * keep) / 100;
                db = (db * s + (255 - b) * keep) / 100;
            }
            pixels[i] = 0xFF000000 | (dr << 16) | (dg << 8) | db;
        }
    }
}
