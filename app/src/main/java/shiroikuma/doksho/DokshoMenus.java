package shiroikuma.doksho;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.pdf.info.R;

/**
 * Librera's popup menus ({@code MyPopupMenu}) in the black-yellow skill's menu look: every action row an
 * outlined pill spanning the menu, 1.25 dp, its icon inside at the left coloured by what the row does, › when
 * it opens something, red when it deletes; a checkable row plain, 36 dp, with the outlined switch at the right
 * instead of a checkbox; a head row plain with the darker-accent divider above it. Librera's menu items carry
 * no role, so a table keyed by their labels (from the string resources, so any locale) supplies the icon, the
 * role and the ›; a label ending in “…” opens something too.
 */
public final class DokshoMenus {

    private static final int OPENS = 1;

    /** label string → icon, role, flags. */
    private static final Object[][] TABLE = {
            {R.string.share, R.drawable.glyphicons_578_share, DokshoTheme.Role.SHARE, OPENS},
            {R.string.share_as_text, R.drawable.glyphicons_578_share, DokshoTheme.Role.SHARE, OPENS},
            {R.string.share_as_image, R.drawable.glyphicons_38_picture, DokshoTheme.Role.SHARE, OPENS},
            {R.string.copy, R.drawable.glyphicons_614_copy, DokshoTheme.Role.SHARE, 0},
            {R.string.copy_text, R.drawable.glyphicons_614_copy, DokshoTheme.Role.SHARE, 0},
            {R.string.email, R.drawable.glyphicons_151_square_edit, DokshoTheme.Role.MESSAGE, OPENS},
            {R.string.remove_from_favorites, R.drawable.glyphicons_9_heart_empty, DokshoTheme.Role.DELETE, 0},
            {R.string.clear_all, R.drawable.glyphicons_17_bin, DokshoTheme.Role.DELETE, 0},
            {R.string.delete, R.drawable.glyphicons_17_bin, DokshoTheme.Role.DELETE, 0},
            {R.string.remove, R.drawable.glyphicons_17_bin, DokshoTheme.Role.DELETE, 0},
            {R.string.starred, R.drawable.glyphicons_13_heart, DokshoTheme.Role.VIEW, 0},
            {R.string.recent, R.drawable.glyphicons_55_clock, DokshoTheme.Role.VIEW, 0},
            {R.string.playlists, R.drawable.glyphicons_160_playlist, DokshoTheme.Role.VIEW, OPENS},
            {R.string.go_to_the_folder, R.drawable.glyphicons_145_folder_open, DokshoTheme.Role.VIEW, OPENS},
            {R.string.create_folder, R.drawable.glyphicons_146_folder_plus, DokshoTheme.Role.VIEW, OPENS},
            {R.string.new_file_txt, R.drawable.glyphicons_37_file, DokshoTheme.Role.VIEW, OPENS},
            {R.string.internal_storage, R.drawable.ic_lf_storage, DokshoTheme.Role.VIEW, 0},
            {R.string.sync, R.drawable.glyphicons_761_sync, DokshoTheme.Role.CONNECT, 0},
            {R.string.add_resource, R.drawable.glyphicons_631_circle_plus, DokshoTheme.Role.CONNECT, OPENS},
            {R.string.google_drive, 0, DokshoTheme.Role.CONNECT, OPENS},
            {R.string.dropbox, 0, DokshoTheme.Role.CONNECT, OPENS},
            {R.string.one_drive, 0, DokshoTheme.Role.CONNECT, OPENS},
            {R.string.profile, R.drawable.glyphicons_4_user, DokshoTheme.Role.CONTACT, OPENS},
            {R.string.close, R.drawable.glyphicons_599_menu_close, DokshoTheme.Role.BLOCK, 0},
            {R.string.cancel, R.drawable.glyphicons_599_menu_close, DokshoTheme.Role.BLOCK, 0},
            {R.string.open_with, R.drawable.glyphicons_589_book_open, DokshoTheme.Role.VIEW, OPENS},
            {R.string.send_file, R.drawable.glyphicons_578_share, DokshoTheme.Role.SHARE, OPENS},
            {R.string.file_info, R.drawable.glyphicons_636_circle_info, DokshoTheme.Role.VIEW, OPENS},
            {R.string.edit, R.drawable.glyphicons_151_square_edit, DokshoTheme.Role.VIEW, OPENS},
            {R.string.add_tags, R.drawable.glyphicons_66_tag, DokshoTheme.Role.VIEW, OPENS},
            {R.string.add_to_playlist, R.drawable.glyphicons_160_playlist, DokshoTheme.Role.VIEW, OPENS},
            {R.string.add_to_library, R.drawable.glyphicons_631_circle_plus, DokshoTheme.Role.VIEW, 0},
            {R.string.remove_from_library, R.drawable.glyphicons_632_circle_minus, DokshoTheme.Role.DELETE, 0},
            {R.string.delete_reading_progress, R.drawable.glyphicons_82_refresh, DokshoTheme.Role.DELETE, 0},
            {R.string.sync_book, R.drawable.glyphicons_761_sync, DokshoTheme.Role.CONNECT, 0},
            {R.string.upload_to_cloud, R.drawable.glyphicons_545_cloud_upload, DokshoTheme.Role.CONNECT, OPENS},
            {R.string.fast_reading, R.drawable.glyphicons_175_play, DokshoTheme.Role.VIEW, OPENS},
            {R.string.make_text_reflow, R.drawable.glyphicons_114_paragraph_justify, DokshoTheme.Role.VIEW, 0},
            {R.string.library, R.drawable.glyphicons_422_book_library, DokshoTheme.Role.VIEW, 0},
            {R.string.move, R.drawable.glyphicons_487_exchange, DokshoTheme.Role.VIEW, OPENS},
            {R.string.paste, R.drawable.glyphicons_614_copy, DokshoTheme.Role.SHARE, 0},
    };

    private DokshoMenus() {
    }

    @Nullable
    private static Object[] find(@NonNull Context c, @Nullable String label) {
        if (label == null || label.isEmpty()) return null;
        String l = label.trim();
        for (Object[] row : TABLE) {
            if (l.equalsIgnoreCase(c.getString((Integer) row[0]))) return row;
        }
        return null;
    }

    /** The icon a row shows: its own, else the table's, else 0 (a pure choice). */
    public static int iconFor(@NonNull Context c, @Nullable String label, int iconRes) {
        if (iconRes != 0) return iconRes;
        Object[] row = find(c, label);
        return row == null ? 0 : (Integer) row[1];
    }

    @NonNull
    public static DokshoTheme.Role roleFor(@NonNull Context c, @Nullable String label, int iconRes) {
        Object[] row = find(c, label);
        if (row != null) return (DokshoTheme.Role) row[2];
        if (iconRes == R.drawable.glyphicons_17_bin) return DokshoTheme.Role.DELETE;
        if (iconRes == R.drawable.glyphicons_578_share || iconRes == R.drawable.glyphicons_614_copy) {
            return DokshoTheme.Role.SHARE;
        }
        if (iconRes == R.drawable.glyphicons_761_sync || iconRes == R.drawable.glyphicons_basic_86_reload
                || iconRes == R.drawable.gdrive || iconRes == R.drawable.dropbox || iconRes == R.drawable.onedrive
                || iconRes == R.drawable.ic_lf_storage_add) {
            return DokshoTheme.Role.CONNECT;
        }
        return DokshoTheme.Role.VIEW;
    }

    /** Whether Librera's label {@code label} names a row that opens something (the table's flag). */
    public static boolean opensByLabel(@NonNull Context c, @Nullable String label) {
        Object[] row = find(c, label);
        return row != null && ((Integer) row[3] & OPENS) != 0;
    }

    private static boolean opens(@NonNull Context c, @Nullable String label) {
        if (label == null) return false;
        String l = label.trim();
        if (l.endsWith("…") || l.endsWith("...")) return true;
        Object[] row = find(c, label);
        return row != null && ((Integer) row[3] & OPENS) != 0;
    }

    private static int dp(Context c, float v) {
        return Math.round(DokshoUi.dp(c, v));
    }

    /**
     * Restyles one populated row of {@code item_dict_line}. {@code anyIcon}: some row of the menu has an icon,
     * so every row keeps the icon column; {@code keepColours}: the icon is a picture (a logo) left untinted.
     */
    public static void decorate(@NonNull View row, @Nullable String label, int iconRes, boolean title,
                                boolean checkbox, boolean anyIcon, boolean keepColours, boolean first) {
        if (!(row instanceof LinearLayout) || !DokshoUi.skin()) return;
        Context c = row.getContext();
        row.setTag(DokshoViews.NO_SKIN);
        int ink = DokshoUi.i(DokshoUi.C_MENU_TEXT);
        TextView text = row.findViewById(R.id.text1);
        CheckBox box = row.findViewById(R.id.checkbox1);
        ImageView image = row.findViewById(R.id.image1);
        TextView chevron = row.findViewById(R.id.type1);

        int icon = title || checkbox ? iconRes : iconFor(c, label, iconRes);
        DokshoTheme.Role role = roleFor(c, label, icon);
        boolean destructive = role == DokshoTheme.Role.DELETE && !title && !checkbox;
        int rowInk = destructive ? role.color() : ink;

        ViewGroup.LayoutParams lp = row.getLayoutParams();
        int height = checkbox ? dp(c, 36) : title ? ViewGroup.LayoutParams.WRAP_CONTENT : dp(c, 48);
        if (lp == null) {
            row.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
        } else {
            lp.height = height;
        }

        // the icon column: 14 dp inside the pill, which stands 8 dp in from the menu's sides
        LinearLayout.LayoutParams ilp = (LinearLayout.LayoutParams) image.getLayoutParams();
        ilp.width = dp(c, 22);
        ilp.height = dp(c, 22);
        ilp.leftMargin = 0;
        ilp.rightMargin = dp(c, 12);
        image.setLayoutParams(ilp);
        View letter = row.findViewById(R.id.profileLetter);
        if (letter != null && letter.getVisibility() == View.VISIBLE) {
            image.setVisibility(View.GONE); // a profile's letter disc stands in the icon column
        } else if (icon != 0) {
            image.setVisibility(View.VISIBLE);
            image.setImageResource(icon);
            if (keepColours) {
                image.clearColorFilter();
            } else {
                image.setImageTintList(null);
                image.setColorFilter(role.color(), PorterDuff.Mode.SRC_IN);
            }
        } else {
            image.setVisibility(anyIcon ? View.INVISIBLE : View.GONE);
        }
        image.setTag(DokshoViews.NO_SKIN);

        LinearLayout.LayoutParams tlp = (LinearLayout.LayoutParams) text.getLayoutParams();
        tlp.width = 0;
        tlp.weight = 1;
        tlp.leftMargin = 0;
        text.setLayoutParams(tlp);
        text.setMinWidth(0);
        text.setMinimumWidth(0);
        text.setTextColor(rowInk);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);

        chevron.setVisibility(View.GONE);
        int side = dp(c, 8), inside = dp(c, 14);
        if (row.getForeground() != null) {
            // upstream's grey line under a row that parts it from the next group: the clear divider instead
            LayerDrawable under = new LayerDrawable(new Drawable[]{new ColorDrawable(DokshoUi.i(DokshoUi.C_MENU_DIVIDER))});
            under.setLayerGravity(0, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
            under.setLayerHeight(0, Math.max(1, dp(c, 1)));
            under.setLayerInset(0, side, 0, side, 0);
            row.setForeground(under);
        }
        if (title) {
            row.setBackground(first ? null : topRule(c, DokshoUi.i(DokshoUi.C_MENU_DIVIDER), side));
            row.setPadding(side + inside, dp(c, 8), side + inside, dp(c, 4));
            return;
        }
        if (checkbox) {
            // plain, no pill: icon and label lined up with the pills' contents, the switch's right edge on theirs
            row.setBackground(null);
            row.setPadding(side + inside, 0, side + dp(c, 6), 0);
            LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) box.getLayoutParams();
            blp.width = 0;
            blp.weight = 1;
            blp.leftMargin = 0;
            box.setLayoutParams(blp);
            box.setMinWidth(0);
            box.setMinimumWidth(0);
            box.setButtonTintList(null);
            box.setButtonDrawable(DokshoTheme.switchButton(c, true));
            box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); // the switch at the row's right end
            box.setTextDirection(View.TEXT_DIRECTION_LTR);
            box.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
            box.setTextColor(ink);
            box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            box.setBackground(null);
            box.setTag(DokshoViews.NO_SKIN);
            return;
        }
        // an action row: the full-width pill, 1.25 dp (a menu has no main action)
        int frame = destructive ? rowInk : DokshoUi.i(DokshoUi.C_MENU_FRAME);
        row.setBackground(new InsetDrawable(DokshoTheme.pill(c, frame, false), side, dp(c, 3), side, dp(c, 3)));
        row.setPadding(side + inside, 0, side + dp(c, 12), 0);
        text.setTypeface(text.getTypeface(), Typeface.NORMAL);
        if (opens(c, label)) {
            chevron.setVisibility(View.VISIBLE);
            chevron.setText("›");
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            chevron.setTextColor(rowInk);
            chevron.setIncludeFontPadding(false);
        }
    }

    /**
     * A row of choices made on the row itself (upstream 10.2: page layout, rotation, page effect, …): no pill
     * around the row; each choice an outlined chip, the taken one with the thick frame — never filled.
     */
    public static void decorateChoices(@NonNull View row, @NonNull ViewGroup choices) {
        if (!DokshoUi.skin()) return;
        Context c = row.getContext();
        row.setTag(DokshoViews.NO_SKIN);
        row.setBackground(null);
        int side = dp(c, 8);
        row.setPadding(side, dp(c, 3), side, dp(c, 3));
        int ink = DokshoUi.i(DokshoUi.C_MENU_TEXT);
        int frame = DokshoUi.i(DokshoUi.C_MENU_FRAME);
        for (int i = 0; i < choices.getChildCount(); i++) {
            View chip = choices.getChildAt(i);
            boolean taken = chip.isSelected();
            if (chip instanceof TextView) {
                ((TextView) chip).setTextColor(ink);
                ((TextView) chip).setTypeface(null, taken ? Typeface.BOLD : Typeface.NORMAL);
            } else if (chip instanceof ImageView) {
                ((ImageView) chip).setImageTintList(null);
                ((ImageView) chip).setColorFilter(ink, PorterDuff.Mode.SRC_IN);
            }
            int m = dp(c, 2);
            chip.setBackground(new InsetDrawable(DokshoTheme.pill(c, taken ? frame : DokshoUi.i(DokshoUi.C_MENU_DIVIDER), taken), m, m, m, m));
            chip.setTag(DokshoViews.NO_SKIN);
            if (android.os.Build.VERSION.SDK_INT >= 30) DokshoSkin.tooltip(chip); // the walker skips this row
        }
    }

    /** A slider row of a menu: no pill, lined up with the pills' contents. Rows come back recycled. */
    public static void decorateSeek(@NonNull View row, boolean shown) {
        if (!DokshoUi.skin()) return;
        Context c = row.getContext();
        row.setTag(DokshoViews.NO_SKIN);
        row.setBackground(null);
        int side = dp(c, 8) + dp(c, 14);
        row.setPadding(side, 0, side, shown ? dp(c, 4) : 0);
    }

    /** The colour of a menu's slider while the skin is on. */
    public static int seekTint(int fallback) {
        return DokshoUi.skin() ? DokshoUi.i(DokshoUi.C_SLIDER) : fallback;
    }

    private static int dialogListId = -1;

    /** A row of a stock AlertDialog item list ({@code setItems}): is {@code t} one? */
    public static boolean isDialogItem(@NonNull TextView t) {
        if (t.getId() != android.R.id.text1 || !(t.getParent() instanceof android.widget.ListView)) return false;
        if (dialogListId == -1) {
            dialogListId = android.content.res.Resources.getSystem().getIdentifier("select_dialog_listview", "id", "android");
        }
        return ((View) t.getParent()).getId() == dialogListId;
    }

    /**
     * A row of an AlertDialog's action list (the book's long-press list, …) — a list of actions, so it reads
     * as a menu: the full-width pill, the role-coloured icon at its left, › when it opens something, red when
     * it deletes. Rows without a table entry (choices, names) keep the pill without an icon.
     */
    public static void decorateDialogItem(@NonNull TextView t) {
        if (!DokshoUi.skin()) return;
        String label = t.getText() == null ? "" : t.getText().toString();
        String stamp = DokshoUi.stamp() + "|" + label;
        if (stamp.equals(t.getTag(R.id.doksho_skin_box))) return;
        Context c = t.getContext();
        int icon = iconFor(c, label, 0);
        DokshoTheme.Role role = roleFor(c, label, icon);
        int ink = role == DokshoTheme.Role.DELETE ? role.color() : DokshoUi.i(DokshoUi.C_MENU_TEXT);
        int side = dp(c, 8), inside = dp(c, 14);
        int frame = role == DokshoTheme.Role.DELETE ? ink : DokshoUi.i(DokshoUi.C_MENU_FRAME);
        t.setBackground(new InsetDrawable(DokshoTheme.pill(c, frame, false), side, dp(c, 3), side, dp(c, 3)));
        t.setPadding(side + inside, dp(c, 12), side + dp(c, 14), dp(c, 12));
        t.setMinHeight(dp(c, 48));
        t.setTextColor(ink);
        Drawable start = null;
        if (icon != 0) {
            start = c.getDrawable(icon);
            if (start != null) {
                start = start.mutate();
                start.setTintList(null);
                start.setColorFilter(role.color(), PorterDuff.Mode.SRC_IN);
                start.setBounds(0, 0, dp(c, 22), dp(c, 22));
            }
        }
        Drawable end = opens(c, label) ? new Chevron(ink, dp(c, 8), dp(c, 2)) : null;
        t.setCompoundDrawablePadding(dp(c, 12));
        t.setCompoundDrawablesRelative(start, null, end, null);
        t.setTag(R.id.doksho_skin_box, stamp);
    }

    /** A › drawn as two strokes, for rows whose › is a drawable. */
    static final class Chevron extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Chevron(int color, int size, int stroke) {
            this.size = size;
            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            setBounds(0, 0, size, size * 2);
        }

        @Override
        public void draw(@NonNull android.graphics.Canvas canvas) {
            android.graphics.Rect b = getBounds();
            float x0 = b.left + size * 0.25f, x1 = b.right - size * 0.25f;
            float y0 = b.top + size * 0.3f, ym = b.exactCenterY(), y1 = b.bottom - size * 0.3f;
            canvas.drawLine(x0, y0, x1, ym, paint);
            canvas.drawLine(x1, ym, x0, y1, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size * 2;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable android.graphics.ColorFilter cf) {
            paint.setColorFilter(cf);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** A clear 1 dp darker-accent line along the top, its ends on the pills' edges. */
    private static Drawable topRule(Context c, int color, int side) {
        LayerDrawable ld = new LayerDrawable(new Drawable[]{new ColorDrawable(color)});
        ld.setLayerGravity(0, Gravity.TOP | Gravity.FILL_HORIZONTAL);
        ld.setLayerHeight(0, Math.max(1, dp(c, 1)));
        ld.setLayerInset(0, side, 0, side, 0);
        return ld;
    }

    /** Switches off the list's own rectangular press highlight: the pill carries the ripple. */
    public static void afterShow(@NonNull ListPopupWindow p) {
        if (!DokshoUi.skin() || p.getListView() == null) return;
        p.getListView().setSelector(new ColorDrawable(Color.TRANSPARENT));
        p.getListView().setDivider(null);
    }

    /**
     * A menu never scrolls while the screen has room: a popup is given only the larger of the room above and
     * below its anchor, so a long menu is shifted up by what is missing below and may use the whole height.
     */
    public static void fitOffset(@NonNull ListPopupWindow p, @NonNull View anchor, int rows) {
        if (!DokshoUi.skin()) return;
        Context c = anchor.getContext();
        int needed = rows * dp(c, 48) + dp(c, 16);
        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int screen = anchor.getRootView().getHeight();
        int below = screen - (loc[1] + anchor.getHeight());
        int above = loc[1];
        if (needed <= below || needed <= above || needed >= screen) return;
        p.setVerticalOffset(-Math.min(needed - below, loc[1] + anchor.getHeight()));
    }
}
