package com.google.android.material.tabs;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import java.util.ArrayList;
import java.util.List;

public class TabLayout extends android.widget.TabLayout {
    public static final int MODE_SCROLLABLE = 0;
    public static final int MODE_FIXED = 1;
    public static final int GRAVITY_FILL = 0;
    public static final int GRAVITY_CENTER = 1;

    public interface BaseOnTabSelectedListener<T extends Tab> {
        void onTabSelected(T tab);
        void onTabUnselected(T tab);
        void onTabReselected(T tab);
    }
    public interface OnTabSelectedListener extends BaseOnTabSelectedListener<Tab> {}

    public static class Tab {
        private CharSequence text;
        private Object tag;
        private int position;
        private TabLayout parent;
        public Tab setText(CharSequence text) { this.text = text; return this; }
        public Tab setText(int resId) { return this; }
        public CharSequence getText() { return text; }
        public Tab setContentDescription(CharSequence desc) { return this; }
        public Tab setContentDescription(int resId) { return this; }
        public Tab setTag(Object tag) { this.tag = tag; return this; }
        public Object getTag() { return tag; }
        public int getPosition() { return position; }
        public void select() { if (parent != null) parent.selectTab(this); }
    }

    private final List<Tab> tabs = new ArrayList<>();
    private final List<OnTabSelectedListener> listeners = new ArrayList<>();
    private int selectedPos = 0;

    public TabLayout(Context context) { super(context); initBridge(); }
    public TabLayout(Context context, AttributeSet attrs) { super(context, attrs); initBridge(); }
    public TabLayout(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); initBridge(); }

    private void initBridge() {
        setOnTabSelectedListener(idx -> {
            Tab t = getTabAt(idx);
            if (t != null) selectTab(t);
        });
    }

    @Override
    public void addTab(String title, String iconDrawableName) {
        super.addTab(title, iconDrawableName);
        Tab t = newTab();
        t.setText(title);
        t.position = tabs.size();
        tabs.add(t);
    }

    public Tab newTab() {
        Tab t = new Tab();
        t.parent = this;
        return t;
    }
    public void addTab(Tab tab) {
        if (tab == null) return;
        tab.position = tabs.size();
        tab.parent = this;
        tabs.add(tab);
        if (super.getTabCount() < tabs.size()) {
            super.addTab(tab.text != null ? tab.text.toString() : "", null);
        }
    }
    public void addTab(Tab tab, boolean setSelected) {
        addTab(tab);
        if (setSelected) selectTab(tab);
    }
    public void removeAllTabs() { tabs.clear(); selectedPos = 0; }
    @Override
    public int getTabCount() { return Math.max(tabs.size(), super.getTabCount()); }
    public Tab getTabAt(int index) {
        int total = getTabCount();
        while (tabs.size() < total) {
            Tab t = newTab();
            t.position = tabs.size();
            tabs.add(t);
        }
        return (index >= 0 && index < tabs.size()) ? tabs.get(index) : null;
    }
    @Override
    public int getSelectedTabPosition() { return selectedPos; }
    public void selectTab(Tab tab) {
        if (tab == null) return;
        Tab prev = getTabAt(selectedPos);
        if (prev != null && prev == tab && selectedPos == tab.position) {
            super.selectTab(tab.position, false);
            for (OnTabSelectedListener l : new ArrayList<>(listeners)) l.onTabReselected(tab);
            return;
        }
        if (prev != null && prev != tab) {
            for (OnTabSelectedListener l : new ArrayList<>(listeners)) l.onTabUnselected(prev);
        }
        selectedPos = tab.position;
        super.selectTab(tab.position, false);
        invalidate();
        for (OnTabSelectedListener l : new ArrayList<>(listeners)) l.onTabSelected(tab);
    }
    public void addOnTabSelectedListener(OnTabSelectedListener l) {
        if (l != null && !listeners.contains(l)) listeners.add(l);
        initBridge();
    }
    public void removeOnTabSelectedListener(OnTabSelectedListener l) { listeners.remove(l); }
    public void setTabTextColors(int normalColor, int selectedColor) {}
    public void setTabTextColors(ColorStateList textColor) {}
    public void setSelectedTabIndicatorColor(int color) {}
    public void setTabRippleColor(ColorStateList color) {}
    public void setTabMode(int mode) {}
    public void setTabGravity(int gravity) {}
    public void setTabIconTint(android.content.res.ColorStateList tint) {}
    public android.content.res.ColorStateList getTabIconTint() { return null; }
    public void setScrollPosition(int position, float positionOffset, boolean updateSelectedText) {}
}
