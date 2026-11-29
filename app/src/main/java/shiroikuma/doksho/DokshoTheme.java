package shiroikuma.doksho;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.Switch;

import androidx.annotation.NonNull;

/**
 * The black-yellow skill's shared shapes, drawn from {@link DokshoUi}'s settable roles: the icon role
 * colours, the darker-accent divider, the outlined pill and the outlined switch (a 2 dp round outline with
 * a solid dot — right and accent when on, left and the opaque dim yellow when off; never filled).
 */
public final class DokshoTheme {

    /** What a row does, which colours its icon. */
    public enum Role {
        VIEW(DokshoUi.C_ROLE_VIEW),
        CONNECT(DokshoUi.C_ROLE_CONNECT),
        MESSAGE(DokshoUi.C_ROLE_MESSAGE),
        CONTACT(DokshoUi.C_ROLE_CONTACT),
        SHARE(DokshoUi.C_ROLE_SHARE),
        BLOCK(DokshoUi.C_ROLE_BLOCK),
        DELETE(DokshoUi.C_ROLE_DELETE);

        final String key;

        Role(String key) {
            this.key = key;
        }

        public int color() {
            return DokshoUi.i(key);
        }
    }

    public static final float MAIN_DP = 3f;
    public static final float REGULAR_DP = 1.25f;

    private DokshoTheme() {
    }

    /** A colour {@code f} of the way from {@code from} to {@code to}, opaque. */
    public static int mix(int from, int to, float f) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * f),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * f),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f));
    }

    /** The seven section-icon colours: what kind of thing a section of the UI page is. */
    public enum Sec {
        BASE(DokshoUi.C_SEC_BASE),
        CONTROLS(DokshoUi.C_SEC_CONTROLS),
        WORDS(DokshoUi.C_SEC_WORDS),
        FRAME(DokshoUi.C_SEC_FRAME),
        REACH(DokshoUi.C_SEC_REACH),
        WARNING(DokshoUi.C_SEC_WARNING),
        FLASH(DokshoUi.C_SEC_FLASH);

        public final String key;

        Sec(String key) {
            this.key = key;
        }

        public int color() {
            return DokshoUi.i(key);
        }
    }

    /**
     * An icon as tall as its label's line — 1.25 × the text size, never under 18 dp — tinted {@code color}.
     * Returns the size in pixels; the drawable's bounds are set to it.
     */
    public static int labelIconSize(@NonNull android.widget.TextView label) {
        float min = DokshoUi.dp(label.getContext(), 18);
        return Math.round(Math.max(min, label.getTextSize() * 1.25f));
    }

    @androidx.annotation.Nullable
    public static Drawable tinted(@NonNull Context c, int res, int color, int sizePx) {
        Drawable d = c.getDrawable(res);
        if (d == null) return null;
        d = d.mutate();
        d.setTintList(null);
        d.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
        d.setBounds(0, 0, sizePx, sizePx);
        return d;
    }

    /**
     * The icon of a label, standing on the label's FIRST line: a start drawable is centred on the whole
     * label, so beside a label that wraps it would drift down, away from the words it belongs to.
     */
    @androidx.annotation.Nullable
    public static Drawable firstLine(@androidx.annotation.Nullable Drawable icon, @NonNull final android.widget.TextView label) {
        if (icon == null) return null;
        android.graphics.drawable.DrawableWrapper w = new android.graphics.drawable.DrawableWrapper(icon) {
            @Override
            public void draw(@NonNull android.graphics.Canvas canvas) {
                android.text.Layout l = label.getLayout();
                float dy = 0;
                if (l != null && l.getLineCount() > 1) {
                    int content = label.getHeight() - label.getCompoundPaddingTop() - label.getCompoundPaddingBottom();
                    dy = (l.getLineBottom(0) - l.getLineTop(0) - content) / 2f;
                }
                canvas.save();
                canvas.translate(0, dy);
                super.draw(canvas);
                canvas.restore();
            }
        };
        w.setBounds(icon.getBounds());
        return w;
    }

    /** An outlined pill, transparent inside, with a ripple of its frame colour. */
    @NonNull
    public static Drawable pill(@NonNull Context c, int frame, boolean main) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.TRANSPARENT);
        g.setStroke(Math.max(1, Math.round(DokshoUi.dp(c, main ? MAIN_DP : REGULAR_DP))), frame);
        g.setCornerRadius(DokshoUi.dp(c, 100));
        return new RippleDrawable(ColorStateList.valueOf((frame & 0x00FFFFFF) | 0x4D000000), g, null);
    }

    /** Gives {@code s} the outlined switch (≈ 56 × 28 dp, or {@code small} ≈ 44 × 24 dp for menu rows). */
    public static void outlinedSwitch(@NonNull Switch s, boolean small) {
        Context c = s.getContext();
        int on = DokshoUi.i(DokshoUi.C_SWITCH_ON);
        int off = DokshoUi.i(DokshoUi.C_SWITCH_OFF);
        float h = small ? 22 : 28;
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, track(c, on, h));
        track.addState(new int[]{}, track(c, off, h));
        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, dot(c, on, h));
        thumb.addState(new int[]{}, dot(c, off, h));
        s.setThumbTintList(null);
        s.setTrackTintList(null);
        s.setTrackDrawable(track);
        s.setThumbDrawable(thumb);
        s.setShowText(false);
        s.setSwitchMinWidth(Math.round(DokshoUi.dp(c, small ? 40 : 52)));
        s.setMinHeight(0);
        s.setMinimumHeight(0);
        s.setBackground(null);
        s.setAlpha(s.isEnabled() ? 1f : 0.38f);
    }

    private static Drawable track(Context c, int color, float hDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.TRANSPARENT);
        g.setStroke(Math.max(1, Math.round(DokshoUi.dp(c, 2))), color);
        g.setCornerRadius(DokshoUi.dp(c, 100));
        g.setSize(Math.round(DokshoUi.dp(c, hDp * 2)), Math.round(DokshoUi.dp(c, hDp)));
        return g;
    }

    /** The thumb: a square as tall as the track holding a solid dot of 46 % of that height, centred. */
    private static Drawable dot(Context c, int color, float hDp) {
        int box = Math.round(DokshoUi.dp(c, hDp));
        int d = Math.round(box * 0.46f);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        g.setSize(d, d);
        int inset = (box - d) / 2;
        // a layer inset, not an InsetDrawable: the switch would take that one's insets for the thumb's
        // optical insets and shrink the track by them
        LayerDrawable ld = new LayerDrawable(new Drawable[]{g});
        ld.setLayerSize(0, d, d);
        ld.setLayerInset(0, inset, inset, box - d - inset, box - d - inset);
        return ld;
    }

    /**
     * The outlined switch as a {@code CompoundButton} button drawable, for a checkbox that must look like a
     * switch (Librera's checkable menu rows): track and dot in one drawable, the dot right when checked.
     */
    @NonNull
    public static Drawable switchButton(@NonNull Context c, boolean small) {
        int on = DokshoUi.i(DokshoUi.C_SWITCH_ON);
        int off = DokshoUi.i(DokshoUi.C_SWITCH_OFF);
        float h = small ? 22 : 28;
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_checked}, layered(c, on, h, true));
        s.addState(new int[]{}, layered(c, off, h, false));
        return s;
    }

    private static Drawable layered(Context c, int color, float hDp, boolean right) {
        int hPx = Math.round(DokshoUi.dp(c, hDp));
        int d = Math.round(hPx * 0.46f);
        int inset = (hPx - d) / 2;
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(color);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{track(c, color, hDp), dot});
        ld.setLayerGravity(1, (right ? Gravity.RIGHT : Gravity.LEFT) | Gravity.CENTER_VERTICAL);
        ld.setLayerSize(1, d, d);
        ld.setLayerInset(1, inset, inset, inset, inset);
        return ld;
    }
}
