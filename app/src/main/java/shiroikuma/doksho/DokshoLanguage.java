package shiroikuma.doksho;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.model.AppProfile;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.widget.DialogTranslateFromTo;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static shiroikuma.doksho.DokshoViews.dp;

/**
 * The app's language — the first section of the UI page and its picker (black-yellow skill, the dialog of
 * 2026-11-27): 日本語 and English as two pills that never scroll, under them one framed box that scrolls
 * with "System default" and the other languages by their own names, each with its flag, its country and
 * its tag; the current one in the thick pill.
 *
 * There is one stored value, Librera's own {@code AppState.appLang}, which its Preferences button sets
 * too and which {@code MyContextWrapper} applies to every activity. The list is written once, here:
 * every language Librera ships is translated above four fifths of its strings (measured 2026-11-29 on
 * 10.2.22), one row per language ("iw" is "he"), both Chinese scripts. Flags:
 * {@code shiroikuma/gen-flags.py}.
 */
public final class DokshoLanguage {

    /** Librera's code, the country its flag, country line and shown tag take, the flag. */
    private static final Object[][] LANGS = {
            {"ja", "JP", R.drawable.doksho_flag_jp}, {"en", "US", R.drawable.doksho_flag_us},
            {"ar", "EG", R.drawable.doksho_flag_eg}, {"be", "BY", R.drawable.doksho_flag_by},
            {"bg", "BG", R.drawable.doksho_flag_bg}, {"ca", "ES", R.drawable.doksho_flag_es},
            {"cs", "CZ", R.drawable.doksho_flag_cz}, {"de", "DE", R.drawable.doksho_flag_de},
            {"el", "GR", R.drawable.doksho_flag_gr}, {"es", "ES", R.drawable.doksho_flag_es},
            {"eu", "ES", R.drawable.doksho_flag_es}, {"fa", "IR", R.drawable.doksho_flag_ir},
            {"fi", "FI", R.drawable.doksho_flag_fi}, {"fr", "FR", R.drawable.doksho_flag_fr},
            {"ga", "IE", R.drawable.doksho_flag_ie}, {"gl", "ES", R.drawable.doksho_flag_es},
            {"he", "IL", R.drawable.doksho_flag_il}, {"hi", "IN", R.drawable.doksho_flag_in},
            {"hu", "HU", R.drawable.doksho_flag_hu}, {"id", "ID", R.drawable.doksho_flag_id},
            {"it", "IT", R.drawable.doksho_flag_it}, {"kk", "KZ", R.drawable.doksho_flag_kz},
            {"ko", "KR", R.drawable.doksho_flag_kr}, {"la", "VA", R.drawable.doksho_flag_va},
            {"lt", "LT", R.drawable.doksho_flag_lt}, {"ml", "IN", R.drawable.doksho_flag_in},
            {"nl", "NL", R.drawable.doksho_flag_nl}, {"no", "NO", R.drawable.doksho_flag_no},
            {"pl", "PL", R.drawable.doksho_flag_pl}, {"pt", "PT", R.drawable.doksho_flag_pt},
            {"ro", "RO", R.drawable.doksho_flag_ro}, {"ru", "RU", R.drawable.doksho_flag_ru},
            {"sc", "IT", R.drawable.doksho_flag_it}, {"sk", "SK", R.drawable.doksho_flag_sk},
            {"sv", "SE", R.drawable.doksho_flag_se}, {"sw", "TZ", R.drawable.doksho_flag_tz},
            {"ta", "IN", R.drawable.doksho_flag_in}, {"th", "TH", R.drawable.doksho_flag_th},
            {"tr", "TR", R.drawable.doksho_flag_tr}, {"uk", "UA", R.drawable.doksho_flag_ua},
            {"vi", "VN", R.drawable.doksho_flag_vn},
            {DialogTranslateFromTo.CHINESE_SIMPLE, "CN", R.drawable.doksho_flag_cn},
            {DialogTranslateFromTo.CHINESE_TRADITIOANAL, "TW", R.drawable.doksho_flag_tw},
    };

    private static final int GLOBE = R.drawable.glyphicons_417_globe;

    private DokshoLanguage() {
    }

    /** One line of the picker. */
    private static final class Entry {
        final String code;      // what is stored: Librera's code, or MY_SYSTEM_LANG
        final String name;      // in its own language
        final String region;    // in its own language; empty for "System default"
        final String tag;       // shown only, e.g. cs-CZ
        final int flag;         // 0: the globe

        Entry(String code, String name, String region, String tag, int flag) {
            this.code = code;
            this.name = name;
            this.region = region;
            this.tag = tag;
            this.flag = flag;
        }
    }

    /** The stored code, with the old Hebrew code read as the new one. */
    @NonNull
    public static String current() {
        String c = AppState.get().appLang;
        if (c == null || c.isEmpty()) return AppState.MY_SYSTEM_LANG;
        return "iw".equals(c) ? "he" : c;
    }

    /** What the row of the UI page shows: the current language in its own name. */
    @NonNull
    public static String currentLabel(@NonNull Context c) {
        return entry(c, current()).name;
    }

    private static Locale locale(String code) {
        if (DialogTranslateFromTo.CHINESE_SIMPLE.equals(code)) return Locale.SIMPLIFIED_CHINESE;
        if (DialogTranslateFromTo.CHINESE_TRADITIOANAL.equals(code)) return Locale.TRADITIONAL_CHINESE;
        return new Locale(code);
    }

    private static String cap(String s, Locale l) {
        return s == null || s.isEmpty() ? "" : s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }

    @NonNull
    private static Entry entry(@NonNull Context c, @NonNull String code) {
        if (AppState.MY_SYSTEM_LANG.equals(code)) {
            return new Entry(code, c.getString(R.string.doksho_ui_lang_system), "", "", 0);
        }
        for (Object[] row : LANGS) {
            if (!row[0].equals(code)) continue;
            String cc = (String) row[1];
            Locale own = locale(code);
            String lang = own.getLanguage();
            String name;
            if (DialogTranslateFromTo.CHINESE_SIMPLE.equals(code)) {
                name = "简体中文";
            } else if (DialogTranslateFromTo.CHINESE_TRADITIOANAL.equals(code)) {
                name = "繁體中文";
            } else {
                name = cap(own.getDisplayLanguage(own), own);
                if (name.isEmpty() || name.equalsIgnoreCase(lang)) name = DialogTranslateFromTo.getLanuageByCode(code);
            }
            String region = new Locale(lang, cc).getDisplayCountry(own);
            return new Entry(code, name, region, lang + "-" + cc, (Integer) row[2]);
        }
        // a language chosen earlier that is not listed: it stays in force and is shown, with the globe
        String name = DialogTranslateFromTo.getLanuageByCode(code);
        return new Entry(code, name == null || name.isEmpty() ? code : name, "", code, 0);
    }

    /**
     * A context in the app's language, for an activity of ours (Librera's activities get theirs from
     * {@code MyContextWrapper}, which also applies Librera's font scale — our pages have their own sizes).
     */
    @NonNull
    public static Context wrap(@NonNull Context base) {
        try {
            AppProfile.init(base);
            String code = current();
            if (AppState.MY_SYSTEM_LANG.equals(code)) return base;
            android.content.res.Configuration conf = new android.content.res.Configuration(base.getResources().getConfiguration());
            conf.setLocale(locale(code));
            return base.createConfigurationContext(conf);
        } catch (Exception e) {
            return base;
        }
    }

    /** Stores the choice the way Librera's own picker does; the caller restarts what is on screen. */
    public static void set(@NonNull Activity a, @NonNull String code) {
        AppState.get().appLang = code;
        if (AppState.MY_SYSTEM_LANG.equals(code)) com.foobnix.sys.TempHolder.get().forseAppLang = true;
        AppProfile.save(a);
    }

    /** The picker. {@code onChosen} runs after a new language is stored. */
    public static void show(@NonNull final Activity a, @NonNull final Runnable onChosen) {
        final String cur = current();
        final int ink = DokshoUi.i(DokshoUi.C_DLG_TEXT);

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(a, 16), dp(a, 14), dp(a, 16), dp(a, 14));
        box.setBackground(DokshoViews.panelBackground(a));
        box.setTag(DokshoViews.NO_SKIN);

        TextView head = DokshoViews.text(a, a.getString(R.string.doksho_ui_sec_language), 18, ink, true);
        int hs = DokshoTheme.labelIconSize(head);
        head.setCompoundDrawablePadding(hs / 2);
        head.setCompoundDrawablesRelative(DokshoTheme.tinted(a, GLOBE, DokshoUi.i(DokshoUi.C_SEC_WORDS), hs), null, null, null);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(a, 4), 0, 0, dp(a, 8));
        box.addView(head);

        final AlertDialog dialog = DokshoViews.boxDialog(a, box, true);

        // the pinned pair, outside the scrolling box: 日本語, then English
        box.addView(line(a, entry(a, "ja"), cur, true, dialog, onChosen));
        box.addView(line(a, entry(a, "en"), cur, true, dialog, onChosen));

        // the box: "System default" first, then the rest by their own names
        List<Entry> rest = new ArrayList<>();
        boolean listed = AppState.MY_SYSTEM_LANG.equals(cur);
        for (Object[] row : LANGS) {
            String code = (String) row[0];
            if (code.equals(cur)) listed = true;
            if (!"ja".equals(code) && !"en".equals(code)) rest.add(entry(a, code));
        }
        final Collator collator = Collator.getInstance(Locale.ROOT);
        Collections.sort(rest, (x, y) -> {
            int r = collator.compare(x.name, y.name);
            return r != 0 ? r : x.tag.compareTo(y.tag);
        });
        rest.add(0, entry(a, AppState.MY_SYSTEM_LANG));
        if (!listed) rest.add(entry(a, cur));

        final LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setTag(DokshoViews.NO_SKIN);
        View currentRow = null;
        for (int i = 0; i < rest.size(); i++) {
            Entry e = rest.get(i);
            boolean isCur = e.code.equals(cur);
            if (i > 0 && !isCur && !rest.get(i - 1).code.equals(cur)) {
                View hair = new View(a);
                hair.setBackgroundColor(DokshoUi.i(DokshoUi.C_MENU_DIVIDER));
                LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                hp.leftMargin = dp(a, 10);
                hp.rightMargin = dp(a, 10);
                list.addView(hair, hp);
            }
            View row = line(a, e, cur, false, dialog, onChosen);
            if (isCur) currentRow = row;
            list.addView(row);
        }
        final ScrollView scroll = new ScrollView(a);
        scroll.setTag(DokshoViews.NO_SKIN);
        scroll.setBackground(DokshoViews.boxBackground(a, DokshoUi.i(DokshoUi.C_DLG_BORDER)));
        scroll.setPadding(dp(a, 3), dp(a, 4), dp(a, 3), dp(a, 4));
        scroll.setClipToPadding(true);
        scroll.addView(list);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round(a.getResources().getDisplayMetrics().heightPixels * 0.42f));
        sp.topMargin = dp(a, 8);
        box.addView(scroll, sp);
        if (currentRow != null) {
            final View target = currentRow;
            scroll.post(() -> scroll.scrollTo(0, Math.max(0, target.getTop() - dp(a, 40))));
        }

        LinearLayout buttons = DokshoViews.buttonRow(a);
        buttons.addView(DokshoViews.pill(a, a.getString(R.string.doksho_eim_cancel), v -> dialog.dismiss()));
        box.addView(buttons);
        dialog.show();
        DokshoViews.transparentWindow(dialog);
    }

    /**
     * One language: the selection mark, the flag, its name in its own language over its country, the tag at
     * the right. {@code pinned}: always a pill — thick when current, thin otherwise; in the box a row is
     * plain unless it is the current one.
     */
    private static View line(final Activity a, final Entry e, String cur, boolean pinned, final AlertDialog dialog,
                             final Runnable onChosen) {
        final boolean isCur = e.code.equals(cur);
        int ink = DokshoUi.i(DokshoUi.C_DLG_TEXT);
        int dim = DokshoUi.i(DokshoUi.C_DLG_TEXT2);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(DokshoViews.NO_SKIN);
        row.setPadding(dp(a, 12), dp(a, 7), dp(a, 14), dp(a, 7));
        row.setClickable(true);
        if (pinned || isCur) {
            int frame = DokshoUi.i(isCur ? DokshoUi.C_DLG_BTN_MAIN : DokshoUi.C_DLG_BTN_FRAME);
            row.setBackground(DokshoTheme.pill(a, frame, isCur));
        } else {
            row.setBackgroundResource(android.R.drawable.list_selector_background);
        }

        row.addView(new Mark(a, isCur), new LinearLayout.LayoutParams(dp(a, 18), dp(a, 18)));

        ImageView flag = new ImageView(a);
        flag.setTag(DokshoViews.NO_SKIN);
        if (e.flag != 0) {
            flag.setImageResource(e.flag);
        } else {
            flag.setImageDrawable(DokshoTheme.tinted(a, GLOBE, DokshoUi.i(DokshoUi.C_SEC_WORDS), dp(a, 24)));
            flag.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        }
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(dp(a, 34), dp(a, 32));
        fp.leftMargin = dp(a, 10);
        fp.rightMargin = dp(a, 12);
        row.addView(flag, fp);

        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = DokshoViews.text(a, e.name, 16, ink, isCur);
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(name);
        if (!e.region.isEmpty()) {
            TextView region = DokshoViews.text(a, e.region, 12, dim, false);
            region.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            texts.addView(region);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!e.tag.isEmpty()) {
            TextView tag = DokshoViews.text(a, e.tag, 12, dim, false);
            tag.setTypeface(Typeface.MONOSPACE);
            tag.setGravity(Gravity.END);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            tp.leftMargin = dp(a, 8);
            row.addView(tag, tp);
        }

        row.setOnClickListener(v -> {
            dialog.dismiss();
            if (isCur) return;
            set(a, e.code);
            onChosen.run();
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(a, pinned ? 3 : isCur ? 2 : 0);
        lp.bottomMargin = dp(a, pinned ? 3 : isCur ? 2 : 0);
        row.setLayoutParams(lp);
        // the names keep to the left side also where the language reads right to left
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        return row;
    }

    /** The selection mark: a ring — the accent with a dot on the current one, the switch-off yellow elsewhere. */
    private static final class Mark extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean on;

        Mark(Context c, boolean on) {
            super(c);
            this.on = on;
            setTag(DokshoViews.NO_SKIN);
        }

        @Override
        protected void onDraw(@Nullable Canvas canvas) {
            if (canvas == null) return;
            float d = getResources().getDisplayMetrics().density;
            float cx = getWidth() / 2f, cy = getHeight() / 2f, stroke = 2 * d;
            float r = Math.min(cx, cy) - stroke / 2f;
            paint.setColor(DokshoUi.i(on ? DokshoUi.C_SWITCH_ON : DokshoUi.C_SWITCH_OFF));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            canvas.drawCircle(cx, cy, r, paint);
            if (on) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy, r * 0.5f, paint);
            }
        }
    }
}
