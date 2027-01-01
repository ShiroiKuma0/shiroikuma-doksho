package shiroikuma.doksho.files;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import shiroikuma.doksho.DokshoFonts;
import shiroikuma.doksho.DokshoTheme;
import shiroikuma.doksho.DokshoUi;
import shiroikuma.doksho.DokshoViews;

/** The house look of the views of the file dialog and the share dialog: every colour is a role of the UI page. */
public final class Look {

    private Look() {
    }

    public static int dp(@NonNull Context c, float v) {
        return DokshoViews.dp(c, v);
    }

    public static GradientDrawable box(@NonNull Context c, int ground, int frame, float widthDp, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(radiusDp * c.getResources().getDisplayMetrics().density);
        g.setColor(ground);
        g.setStroke(Math.max(1, dp(c, widthDp)), frame);
        return g;
    }

    public static void tint(@NonNull ImageView v, int color) {
        v.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
    }

    public static ImageView icon(@NonNull Context c, int res, int color) {
        ImageView v = new ImageView(c);
        v.setImageResource(res);
        tint(v, color);
        return v;
    }

    /** A text as a pill: thin and regular, or — the one in use, the main one — thick and bold. */
    public static void pill(@NonNull TextView v, boolean main, float sidePadDp, float abovePadDp) {
        pill(v, main, sidePadDp, abovePadDp, DokshoUi.i(main ? DokshoUi.C_DLG_BTN_MAIN : DokshoUi.C_DLG_BTN_FRAME));
    }

    public static void pill(@NonNull TextView v, boolean main, float sidePadDp, float abovePadDp, int frame) {
        Context c = v.getContext();
        v.setBackground(DokshoTheme.pill(c, frame, main));
        v.setTextColor(DokshoUi.i(DokshoUi.C_DLG_BTN_TEXT));
        weight(v, main);
        v.setGravity(Gravity.CENTER);
        v.setMaxLines(1);
        v.setPadding(dp(c, sidePadDp), dp(c, abovePadDp), dp(c, sidePadDp), dp(c, abovePadDp));
        v.setSelected(main);
    }

    public static void weight(@NonNull TextView v, boolean bold) {
        int w = DokshoUi.i(DokshoUi.FONT_WEIGHT);
        v.setTypeface(DokshoFonts.at(v.getContext(), DokshoUi.s(DokshoUi.FONT_FAMILY), bold ? Math.max(700, w) : w, false));
    }

    /** The writing mark and the selection in the text's own colour, not the platform's. */
    public static void cursor(@NonNull android.widget.EditText e) {
        int ink = DokshoUi.i(DokshoUi.C_DLG_TEXT);
        e.setHighlightColor((ink & 0x00FFFFFF) | 0x55000000);
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) return;
        for (Drawable d : new Drawable[]{e.getTextCursorDrawable(), e.getTextSelectHandle(),
                e.getTextSelectHandleLeft(), e.getTextSelectHandleRight()}) {
            if (d != null) d.mutate().setTint(ink);
        }
    }

    /** The icon of a pill or label, as tall as its line, in its own colour. */
    public static void startIcon(@NonNull TextView v, int res, int color, float gapDp) {
        Drawable d = DokshoTheme.tinted(v.getContext(), res, color, DokshoTheme.labelIconSize(v));
        v.setCompoundDrawablesRelative(d, null, null, null);
        v.setCompoundDrawablePadding(dp(v.getContext(), gapDp));
    }

    /** Children left to right, onto a new line when the next one does not fit; one gap both ways. */
    public static final class Flow extends ViewGroup {
        private final int gap;

        public Flow(@NonNull Context c, int gap) {
            super(c);
            this.gap = gap;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (v.getVisibility() != GONE) {
                    measureChild(v, MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                }
            }
            setMeasuredDimension(width, place(width, false));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            place(r - l, true);
        }

        private int place(int width, boolean lay) {
            int x = 0;
            int y = 0;
            int high = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (v.getVisibility() == GONE) continue;
                if (x > 0 && x + v.getMeasuredWidth() > width) {
                    x = 0;
                    y += high + gap;
                    high = 0;
                }
                if (lay) v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight());
                x += v.getMeasuredWidth() + gap;
                high = Math.max(high, v.getMeasuredHeight());
            }
            return y + high;
        }
    }
}
