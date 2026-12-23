package shiroikuma.doksho;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.TooltipCompat;

import com.foobnix.pdf.info.AppsConfig;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.view.UnderlineImageView;

/**
 * The toolbar icon of the black-yellow night mode ({@link DokshoNight#blackYellow()}): placed right
 * after the reader's sun / moon button, a copy of its size and look, underlined while the mode is on.
 * A tap switches the mode ({@link DokshoNight#toggleBlackYellow()}) and opens the book again, as the
 * sun / moon button does. That button is hidden unless {@link DokshoUi#NIGHT_SUN_BUTTON} keeps it.
 */
public final class DokshoNightButton {

    private DokshoNightButton() {
    }

    /**
     * @param sun     the reader's sun / moon button, already in its bar
     * @param restart opens the book again in the new mode
     */
    public static void install(@Nullable ImageView sun, @NonNull Runnable restart) {
        if (!AppsConfig.IS_DOKSHO || sun == null || !(sun.getParent() instanceof ViewGroup)) return;
        ViewGroup bar = (ViewGroup) sun.getParent();
        if (bar.findViewById(R.id.doksho_night_by) != null) return;

        UnderlineImageView icon = new UnderlineImageView(sun.getContext(), null);
        icon.setId(R.id.doksho_night_by);
        icon.setImageResource(R.drawable.doksho_night_by);
        icon.setBackgroundResource(R.drawable.bg_round_press);
        icon.setPadding(sun.getPaddingLeft(), sun.getPaddingTop(), sun.getPaddingRight(), sun.getPaddingBottom());
        icon.setScaleType(sun.getScaleType());
        icon.setImageTintList(sun.getImageTintList());
        CharSequence name = sun.getContext().getString(R.string.doksho_night_by);
        icon.setContentDescription(name);
        TooltipCompat.setTooltipText(icon, name);
        icon.underline(DokshoNight.blackYellow());
        icon.setOnClickListener(v -> {
            v.setEnabled(false);
            DokshoNight.toggleBlackYellow();
            restart.run();
        });

        ViewGroup.LayoutParams lp = sun.getLayoutParams();
        ViewGroup.LayoutParams mine;
        if (lp instanceof LinearLayout.LayoutParams) mine = new LinearLayout.LayoutParams((LinearLayout.LayoutParams) lp);
        else if (lp instanceof ViewGroup.MarginLayoutParams) mine = new ViewGroup.MarginLayoutParams((ViewGroup.MarginLayoutParams) lp);
        else mine = new ViewGroup.LayoutParams(lp);
        bar.addView(icon, bar.indexOfChild(sun) + 1, mine);
        if (!DokshoUi.b(DokshoUi.NIGHT_SUN_BUTTON)) sun.setVisibility(View.GONE); // ours alone: day <-> black-yellow
    }
}
