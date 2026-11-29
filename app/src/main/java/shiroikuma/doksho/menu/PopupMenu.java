package shiroikuma.doksho.menu;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.util.TypedValue;
import android.view.ActionProvider;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foobnix.pdf.info.AppsConfig;

import java.util.ArrayList;
import java.util.List;

import shiroikuma.doksho.DokshoMenus;
import shiroikuma.doksho.DokshoTheme;
import shiroikuma.doksho.DokshoUi;
import shiroikuma.doksho.DokshoViews;

/**
 * A drop-in for {@code android.widget.PopupMenu} at upstream's call sites — the import line is the whole
 * change there — that shows the menu in the black-yellow menu look: every action row a full-width outlined
 * pill with its role-coloured icon and a › when it opens something, red when it deletes; a checkable row
 * among actions plain, 36 dp, with the outlined switch; a menu with no icon at all (numbers, languages,
 * fonts, a current-value choice) stays a pure choice list of plain rows with a ✓ on the chosen one; the
 * clear darker-accent divider between groups; and the popup shifted up before it scrolls.
 *
 * <p>With the skin off, or in another flavour, it is the platform's own popup: the recorded items are
 * replayed into a real one.
 */
public class PopupMenu {

    public interface OnMenuItemClickListener {
        boolean onMenuItemClick(MenuItem item);
    }

    public interface OnDismissListener {
        void onDismiss(PopupMenu menu);
    }

    private final Context context;
    private final View anchor;
    private final Items menu = new Items();
    private OnMenuItemClickListener onClick;
    private OnDismissListener onDismiss;
    private ListPopupWindow window;
    private android.widget.PopupMenu stock;

    public PopupMenu(@NonNull Context context, @NonNull View anchor) {
        this.context = context;
        this.anchor = anchor;
    }

    public PopupMenu(@NonNull Context context, @NonNull View anchor, int gravity) {
        this(context, anchor);
    }

    @NonNull
    public Menu getMenu() {
        return menu;
    }

    public void setOnMenuItemClickListener(@Nullable OnMenuItemClickListener l) {
        onClick = l;
    }

    public void setOnDismissListener(@Nullable OnDismissListener l) {
        onDismiss = l;
    }

    public void dismiss() {
        if (window != null) window.dismiss();
        if (stock != null) stock.dismiss();
    }

    public void show() {
        if (!AppsConfig.IS_DOKSHO || !DokshoUi.skin()) {
            showStock();
            return;
        }
        final List<Item> rows = new ArrayList<>();
        for (Item it : menu.items) {
            if (it.visible) rows.add(it);
        }
        if (rows.isEmpty()) return;

        // a menu with no icon anywhere is a list of choices, not of actions
        boolean anyIcon = false;
        for (Item it : rows) {
            if (iconOf(it) != null) {
                anyIcon = true;
                break;
            }
        }
        final boolean actions = anyIcon;

        final ListPopupWindow p = new ListPopupWindow(context);
        window = p;
        p.setModal(true);
        p.setAnchorView(anchor);
        // the menu's panel: the dialog ground, frame and corners, whatever the context's theme would give
        p.setBackgroundDrawable(DokshoViews.panelBackground(context));
        BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return rows.size();
            }

            @Override
            public Object getItem(int position) {
                return rows.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public boolean isEnabled(int position) {
                return rows.get(position).enabled;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                Item it = rows.get(position);
                boolean newGroup = position > 0 && rows.get(position - 1).group != it.group;
                return row(it, actions, newGroup);
            }
        };
        p.setAdapter(adapter);
        p.setOnItemClickListener((parent, view, position, id) -> {
            Item it = rows.get(position);
            if (!it.enabled) return;
            p.dismiss();
            it.invoke(onClick);
        });
        p.setOnDismissListener(() -> {
            if (onDismiss != null) onDismiss.onDismiss(PopupMenu.this);
        });

        int widest = 0, total = dp(16);
        int unbounded = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        for (int i = 0; i < rows.size(); i++) {
            View v = adapter.getView(i, null, null);
            v.measure(unbounded, unbounded);
            widest = Math.max(widest, v.getMeasuredWidth());
            total += v.getMeasuredHeight();
        }
        int screenW = context.getResources().getDisplayMetrics().widthPixels;
        p.setWidth(Math.min(Math.max(widest + dp(8), dp(160)), screenW - dp(24)));

        // never scroll while the screen has room: shift the popup up by what is missing below the anchor
        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int screenH = anchor.getRootView().getHeight();
        int below = screenH - (loc[1] + anchor.getHeight());
        if (total > below && total > loc[1] && total < screenH) {
            p.setVerticalOffset(-Math.min(total - below, loc[1] + anchor.getHeight()));
        }
        try {
            p.show();
            if (p.getListView() != null) {
                p.getListView().setSelector(new ColorDrawable(Color.TRANSPARENT));
                p.getListView().setDivider(null);
            }
        } catch (Exception ignored) {
            // the anchor left its window: nothing to show the menu on
        }
    }

    private void showStock() {
        stock = new android.widget.PopupMenu(context, anchor);
        for (final Item it : menu.items) {
            MenuItem real = stock.getMenu().add(it.group, it.id, it.order, it.title);
            if (it.icon != null) real.setIcon(it.icon);
            real.setCheckable(it.checkable);
            real.setChecked(it.checked);
            real.setEnabled(it.enabled);
            real.setVisible(it.visible);
            real.setOnMenuItemClickListener(x -> it.invoke(onClick));
        }
        stock.setOnDismissListener(m -> {
            if (onDismiss != null) onDismiss.onDismiss(PopupMenu.this);
        });
        stock.show();
    }

    // ---------------------------------------------------------------------------------------------
    // rows
    // ---------------------------------------------------------------------------------------------

    private int dp(float v) {
        return DokshoViews.dp(context, v);
    }

    private String label(Item it) {
        return it.title == null ? "" : it.title.toString();
    }

    /** The row's icon: its own, else the one Librera's label has in {@link DokshoMenus}' table. */
    @Nullable
    private Drawable iconOf(Item it) {
        if (it.icon != null) return it.icon;
        int res = DokshoMenus.iconFor(context, label(it), 0);
        return res == 0 ? null : context.getDrawable(res);
    }

    private View row(Item it, boolean actions, boolean newGroup) {
        int ink = DokshoUi.i(DokshoUi.C_MENU_TEXT);
        int side = dp(8), inside = dp(14);
        DokshoTheme.Role role = DokshoMenus.roleFor(context, label(it), 0);
        boolean toggle = actions && it.checkable;
        boolean destructive = actions && !toggle && role == DokshoTheme.Role.DELETE;
        int rowInk = destructive ? role.color() : ink;

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(DokshoViews.NO_SKIN);
        row.setMinimumHeight(dp(toggle ? 36 : actions ? 48 : 44));
        row.setAlpha(it.enabled ? 1f : 0.38f);

        if (actions) {
            ImageView image = new ImageView(context);
            image.setTag(DokshoViews.NO_SKIN);
            Drawable icon = iconOf(it);
            if (icon != null) {
                image.setImageDrawable(icon.mutate());
                image.setImageTintList(null);
                image.setColorFilter(role.color(), PorterDuff.Mode.SRC_IN);
            }
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(22), dp(22));
            ilp.rightMargin = dp(12);
            row.addView(image, ilp);
        } else {
            // a choice list: one mark column, a ✓ on the chosen row
            TextView mark = new TextView(context);
            mark.setTag(DokshoViews.NO_SKIN);
            mark.setText(it.checked ? "✓" : "");
            mark.setTextColor(DokshoUi.i(DokshoUi.C_CHECK));
            mark.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            mark.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            mark.setGravity(Gravity.CENTER);
            boolean anyChecked = false;
            for (Item other : menu.items) anyChecked |= other.checked;
            if (anyChecked) {
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(22), ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.rightMargin = dp(8);
                row.addView(mark, mlp);
            }
        }

        TextView text = new TextView(context);
        text.setTag(DokshoViews.NO_SKIN);
        text.setText(it.title);
        text.setTextColor(rowInk);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        text.setSingleLine(true);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Drawable rule = newGroup ? topRule(side) : null;
        if (toggle) {
            Switch sw = new Switch(context);
            sw.setTag(DokshoViews.NO_SKIN);
            sw.setChecked(it.checked);
            sw.setClickable(false);
            sw.setFocusable(false);
            DokshoTheme.outlinedSwitch(sw, true);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.leftMargin = dp(8);
            row.addView(sw, slp);
            row.setBackground(rule);
            row.setPadding(side + inside, 0, side, 0);
        } else if (actions) {
            if (opens(it)) {
                TextView chevron = new TextView(context);
                chevron.setTag(DokshoViews.NO_SKIN);
                chevron.setText("›");
                chevron.setTextColor(rowInk);
                chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                chevron.setIncludeFontPadding(false);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.leftMargin = dp(10);
                row.addView(chevron, clp);
            }
            int frame = destructive ? rowInk : DokshoUi.i(DokshoUi.C_MENU_FRAME);
            Drawable pill = new InsetDrawable(DokshoTheme.pill(context, frame, false), side, dp(3), side, dp(3));
            row.setBackground(rule == null ? pill
                    : new android.graphics.drawable.LayerDrawable(new Drawable[]{pill, rule}));
            row.setPadding(side + inside, 0, side + dp(12), 0);
        } else {
            row.setBackground(rule == null ? ripple(ink)
                    : new android.graphics.drawable.LayerDrawable(new Drawable[]{ripple(ink), rule}));
            row.setPadding(side + inside, 0, side + inside, 0);
        }
        return row;
    }

    private boolean opens(Item it) {
        String l = label(it).trim();
        return l.endsWith("…") || l.endsWith("...") || DokshoMenus.opensByLabel(context, l);
    }

    private Drawable ripple(int ink) {
        return new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf((ink & 0x00FFFFFF) | 0x4D000000), null, new ColorDrawable(Color.WHITE));
    }

    /** The clear 1 dp darker-accent line between two groups, its ends on the pills' edges. */
    private Drawable topRule(int side) {
        android.graphics.drawable.LayerDrawable ld = new android.graphics.drawable.LayerDrawable(
                new Drawable[]{new ColorDrawable(DokshoUi.i(DokshoUi.C_MENU_DIVIDER))});
        ld.setLayerGravity(0, Gravity.TOP | Gravity.FILL_HORIZONTAL);
        ld.setLayerHeight(0, Math.max(1, dp(1)));
        ld.setLayerInset(0, side, 0, side, 0);
        return ld;
    }

    // ---------------------------------------------------------------------------------------------
    // the recorded menu
    // ---------------------------------------------------------------------------------------------

    private final class Items implements Menu {
        final List<Item> items = new ArrayList<>();

        @Override
        public MenuItem add(CharSequence title) {
            return add(0, 0, 0, title);
        }

        @Override
        public MenuItem add(int titleRes) {
            return add(0, 0, 0, context.getString(titleRes));
        }

        @Override
        public MenuItem add(int groupId, int itemId, int order, CharSequence title) {
            Item it = new Item(groupId, itemId, order, title);
            items.add(it);
            return it;
        }

        @Override
        public MenuItem add(int groupId, int itemId, int order, int titleRes) {
            return add(groupId, itemId, order, context.getString(titleRes));
        }

        @Override
        public SubMenu addSubMenu(CharSequence title) {
            throw new UnsupportedOperationException("no submenus in this popup");
        }

        @Override
        public SubMenu addSubMenu(int titleRes) {
            throw new UnsupportedOperationException("no submenus in this popup");
        }

        @Override
        public SubMenu addSubMenu(int groupId, int itemId, int order, CharSequence title) {
            throw new UnsupportedOperationException("no submenus in this popup");
        }

        @Override
        public SubMenu addSubMenu(int groupId, int itemId, int order, int titleRes) {
            throw new UnsupportedOperationException("no submenus in this popup");
        }

        @Override
        public int addIntentOptions(int groupId, int itemId, int order, ComponentName caller, Intent[] specifics,
                                    Intent intent, int flags, MenuItem[] outSpecificItems) {
            return 0;
        }

        @Override
        public void removeItem(int id) {
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).id == id) items.remove(i);
            }
        }

        @Override
        public void removeGroup(int groupId) {
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).group == groupId) items.remove(i);
            }
        }

        @Override
        public void clear() {
            items.clear();
        }

        @Override
        public void setGroupCheckable(int group, boolean checkable, boolean exclusive) {
            for (Item it : items) {
                if (it.group == group) it.checkable = checkable;
            }
        }

        @Override
        public void setGroupVisible(int group, boolean visible) {
            for (Item it : items) {
                if (it.group == group) it.visible = visible;
            }
        }

        @Override
        public void setGroupEnabled(int group, boolean enabled) {
            for (Item it : items) {
                if (it.group == group) it.enabled = enabled;
            }
        }

        @Override
        public boolean hasVisibleItems() {
            for (Item it : items) {
                if (it.visible) return true;
            }
            return false;
        }

        @Override
        public MenuItem findItem(int id) {
            for (Item it : items) {
                if (it.id == id) return it;
            }
            return null;
        }

        @Override
        public int size() {
            return items.size();
        }

        @Override
        public MenuItem getItem(int index) {
            return items.get(index);
        }

        @Override
        public void close() {
            dismiss();
        }

        @Override
        public boolean performShortcut(int keyCode, KeyEvent event, int flags) {
            return false;
        }

        @Override
        public boolean isShortcutKey(int keyCode, KeyEvent event) {
            return false;
        }

        @Override
        public boolean performIdentifierAction(int id, int flags) {
            MenuItem it = findItem(id);
            return it != null && ((Item) it).invoke(onClick);
        }

        @Override
        public void setQwertyMode(boolean isQwerty) {
        }
    }

    private final class Item implements MenuItem {
        final int group;
        final int id;
        final int order;
        CharSequence title;
        Drawable icon;
        boolean checkable;
        boolean checked;
        boolean enabled = true;
        boolean visible = true;
        MenuItem.OnMenuItemClickListener listener;

        Item(int group, int id, int order, CharSequence title) {
            this.group = group;
            this.id = id;
            this.order = order;
            this.title = title;
        }

        boolean invoke(@Nullable PopupMenu.OnMenuItemClickListener menuListener) {
            if (listener != null && listener.onMenuItemClick(this)) return true;
            return menuListener != null && menuListener.onMenuItemClick(this);
        }

        @Override
        public int getItemId() {
            return id;
        }

        @Override
        public int getGroupId() {
            return group;
        }

        @Override
        public int getOrder() {
            return order;
        }

        @Override
        public MenuItem setTitle(CharSequence title) {
            this.title = title;
            return this;
        }

        @Override
        public MenuItem setTitle(int title) {
            this.title = context.getString(title);
            return this;
        }

        @Override
        public CharSequence getTitle() {
            return title;
        }

        @Override
        public MenuItem setTitleCondensed(CharSequence title) {
            return this;
        }

        @Override
        public CharSequence getTitleCondensed() {
            return title;
        }

        @Override
        public MenuItem setIcon(Drawable icon) {
            this.icon = icon;
            return this;
        }

        @Override
        public MenuItem setIcon(int iconRes) {
            this.icon = iconRes == 0 ? null : context.getDrawable(iconRes);
            return this;
        }

        @Override
        public Drawable getIcon() {
            return icon;
        }

        @Override
        public MenuItem setIntent(Intent intent) {
            return this;
        }

        @Override
        public Intent getIntent() {
            return null;
        }

        @Override
        public MenuItem setShortcut(char numericChar, char alphaChar) {
            return this;
        }

        @Override
        public MenuItem setNumericShortcut(char numericChar) {
            return this;
        }

        @Override
        public char getNumericShortcut() {
            return 0;
        }

        @Override
        public MenuItem setAlphabeticShortcut(char alphaChar) {
            return this;
        }

        @Override
        public char getAlphabeticShortcut() {
            return 0;
        }

        @Override
        public MenuItem setCheckable(boolean checkable) {
            this.checkable = checkable;
            return this;
        }

        @Override
        public boolean isCheckable() {
            return checkable;
        }

        @Override
        public MenuItem setChecked(boolean checked) {
            this.checked = checked;
            return this;
        }

        @Override
        public boolean isChecked() {
            return checked;
        }

        @Override
        public MenuItem setVisible(boolean visible) {
            this.visible = visible;
            return this;
        }

        @Override
        public boolean isVisible() {
            return visible;
        }

        @Override
        public MenuItem setEnabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        @Override
        public boolean isEnabled() {
            return enabled;
        }

        @Override
        public boolean hasSubMenu() {
            return false;
        }

        @Override
        public SubMenu getSubMenu() {
            return null;
        }

        @Override
        public MenuItem setOnMenuItemClickListener(MenuItem.OnMenuItemClickListener menuItemClickListener) {
            this.listener = menuItemClickListener;
            return this;
        }

        @Override
        public ContextMenu.ContextMenuInfo getMenuInfo() {
            return null;
        }

        @Override
        public void setShowAsAction(int actionEnum) {
        }

        @Override
        public MenuItem setShowAsActionFlags(int actionEnum) {
            return this;
        }

        @Override
        public MenuItem setActionView(View view) {
            return this;
        }

        @Override
        public MenuItem setActionView(int resId) {
            return this;
        }

        @Override
        public View getActionView() {
            return null;
        }

        @Override
        public MenuItem setActionProvider(ActionProvider actionProvider) {
            return this;
        }

        @Override
        public ActionProvider getActionProvider() {
            return null;
        }

        @Override
        public boolean expandActionView() {
            return false;
        }

        @Override
        public boolean collapseActionView() {
            return false;
        }

        @Override
        public boolean isActionViewExpanded() {
            return false;
        }

        @Override
        public MenuItem setOnActionExpandListener(OnActionExpandListener listener) {
            return this;
        }
    }
}
