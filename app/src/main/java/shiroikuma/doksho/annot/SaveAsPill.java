package shiroikuma.doksho.annot;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.wrapper.DocumentController;
import com.foobnix.pdf.info.wrapper.MagicHelper;
import com.foobnix.sys.VerticalModeController;

import org.ebookdroid.BookType;
import org.ebookdroid.ui.viewer.ViewerActivityController;

import java.io.File;

import shiroikuma.doksho.DokshoOrigin;
import shiroikuma.doksho.DokshoViews;

/**
 * The Save as pill in the reader's top bar (Scroll mode, PDFs): centred in the gap between the
 * middle row of icons and the close button. For a PDF another app sent — which lives only in
 * Librera's copy until it is saved somewhere — it is the main action (thick frame, bold); for a
 * PDF already on the device a plain pill. Tap: {@link SaveOnClose#saveAsNow}, the book stays open.
 */
public final class SaveAsPill {

    private SaveAsPill() {
    }

    /** Called once the book has loaded; idempotent. */
    public static void install(@NonNull Activity a, @Nullable View close, @Nullable DocumentController dc) {
        if (close == null || !(close.getParent() instanceof RelativeLayout)) return;
        if (!(dc instanceof VerticalModeController)) return;
        File book = dc.getCurrentBook();
        if (book == null || !BookType.PDF.is(book.getPath())) return;
        RelativeLayout bar = (RelativeLayout) close.getParent();
        if (bar.findViewById(R.id.doksho_save_as_pill) != null) return;
        View icons = bar.getChildAt(0); // the centred row of icons
        if (icons == null || icons == close) return;
        if (icons.getId() == View.NO_ID) icons.setId(View.generateViewId());

        boolean copy = DokshoOrigin.of(a, book) != null;
        int ink = MagicHelper.getTextOrIconColor();
        float density = a.getResources().getDisplayMetrics().density;

        Button pill = new Button(a);
        pill.setId(R.id.doksho_save_as_pill);
        pill.setText(R.string.doksho_save_as);
        pill.setAllCaps(false);
        pill.setSingleLine(true);
        pill.setTextColor(ink);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        pill.setTypeface(Typeface.DEFAULT, copy ? Typeface.BOLD : Typeface.NORMAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setStroke(Math.max(1, Math.round((copy ? 3f : 1.25f) * density)), ink);
        bg.setCornerRadius(50 * density);
        pill.setBackground(new RippleDrawable(ColorStateList.valueOf((ink & 0x00FFFFFF) | 0x33000000), bg, null));
        pill.setStateListAnimator(null);
        pill.setMinWidth(0);
        pill.setMinimumWidth(0);
        pill.setMinHeight(0);
        pill.setMinimumHeight(0);
        int h = Math.round(16 * density);
        int v = Math.round(6 * density);
        pill.setPadding(h, v, h, v);
        pill.setTag(DokshoViews.NO_SKIN);
        pill.setOnClickListener(x -> {
            ViewerActivityController ctr = ((VerticalModeController) dc).getActivityController();
            if (ctr != null) SaveOnClose.saveAsNow(a, book, ctr.getDecodeService());
        });

        FrameLayout gap = new FrameLayout(a);
        gap.setTag(DokshoViews.NO_SKIN);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.addRule(RelativeLayout.RIGHT_OF, icons.getId());
        lp.addRule(RelativeLayout.LEFT_OF, close.getId());
        lp.addRule(RelativeLayout.CENTER_VERTICAL);
        gap.addView(pill, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        bar.addView(gap, lp);
    }
}
