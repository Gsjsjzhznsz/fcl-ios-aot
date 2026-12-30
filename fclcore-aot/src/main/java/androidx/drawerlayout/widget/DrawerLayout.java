package androidx.drawerlayout.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class DrawerLayout extends ViewGroup {
    public static final int LOCK_MODE_UNLOCKED = 0;
    public static final int LOCK_MODE_LOCKED_CLOSED = 1;
    public static final int LOCK_MODE_LOCKED_OPEN = 2;
    public static final int LOCK_MODE_UNDEFINED = 3;

    public interface DrawerListener {
        void onDrawerSlide(@NonNull View drawerView, float slideOffset);
        void onDrawerOpened(@NonNull View drawerView);
        void onDrawerClosed(@NonNull View drawerView);
        void onDrawerStateChanged(int newState);
    }

    public static abstract class SimpleDrawerListener implements DrawerListener {
        @Override public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {}
        @Override public void onDrawerOpened(@NonNull View drawerView) {}
        @Override public void onDrawerClosed(@NonNull View drawerView) {}
        @Override public void onDrawerStateChanged(int newState) {}
    }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public int gravity = 0;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, int gravity) { super(w, h); this.gravity = gravity; }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }
    }

    private final List<DrawerListener> listeners = new ArrayList<>();
    private boolean open = false;
    private int lockMode = LOCK_MODE_UNLOCKED;

    public DrawerLayout(Context context) { super(context); }
    public DrawerLayout(Context context, AttributeSet attrs) { super(context, attrs); }

    public void setDrawerLockMode(int lockMode) { this.lockMode = lockMode; }
    public void setDrawerLockMode(int lockMode, int edgeGravity) { this.lockMode = lockMode; }
    public void setDrawerLockMode(int lockMode, View drawerView) { this.lockMode = lockMode; }
    public void setScrimColor(int color) {}
    public void addDrawerListener(@NonNull DrawerListener listener) { listeners.add(listener); }
    public void removeDrawerListener(@NonNull DrawerListener listener) { listeners.remove(listener); }
    public boolean isDrawerOpen(int gravity) { return open; }
    public boolean isDrawerOpen(View drawer) { return open; }
    public void openDrawer(int gravity) { open = true; invalidate(); }
    public void openDrawer(View drawer) { open = true; invalidate(); }
    public void openDrawer(View drawer, boolean animate) { open = true; invalidate(); }
    public void closeDrawer(int gravity) { open = false; invalidate(); }
    public void closeDrawer(View drawer) { open = false; invalidate(); }
    public void closeDrawers() { open = false; invalidate(); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() != GONE) {
                c.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.AT_MOST),
                          MeasureSpec.makeMeasureSpec(h, MeasureSpec.AT_MOST));
            }
        }
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l, h = b - t;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() != GONE) {
                if (i == 0) {
                    c.layout(0, 0, w, h);
                } else if (open) {
                    int cw = Math.min(c.getMeasuredWidth() > 0 ? c.getMeasuredWidth() : w / 3, w);
                    c.layout(0, 0, cw, h);
                } else {
                    c.layout(-w, 0, 0, h);
                }
            }
        }
    }


    public void openDrawer(int gravity, boolean animate) { openDrawer(gravity); }
    public void closeDrawer(int gravity, boolean animate) { closeDrawer(gravity); }

}
