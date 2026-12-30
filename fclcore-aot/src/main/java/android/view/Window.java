package android.view;
import android.graphics.drawable.Drawable;
public class Window {
    public static final int FEATURE_NO_TITLE = 1;
    private View decorView = new View(new android.content.Context());
    private WindowManager.LayoutParams attrs = new WindowManager.LayoutParams();
    public Window(View decor) { this.decorView = decor; }
    public View getDecorView() { if (decorView == null) decorView = new View(new android.content.Context()); return decorView; }
    public void setDecorView(View v) { this.decorView = v; }
    public WindowManager.LayoutParams getAttributes() { return attrs; }
    public void setAttributes(WindowManager.LayoutParams a) { this.attrs = a; }
    public void setLayout(int w, int h) { attrs.width = w; attrs.height = h; }
    public void setFlags(int flags, int mask) { attrs.flags = (attrs.flags & ~mask) | (flags & mask); }
    public void addFlags(int flags) { attrs.flags |= flags; }
    public void clearFlags(int flags) { attrs.flags &= ~flags; }
    public void setBackgroundDrawable(Drawable d) {}
    public void setBackgroundDrawableResource(int resId) {}
    public void setSoftInputMode(int mode) {}
    public void setStatusBarColor(int color) {}
    public void setNavigationBarColor(int color) {}
    public void setDecorFitsSystemWindows(boolean fits) {}
    public WindowInsetsController getInsetsController() {
        return new WindowInsetsController() {
            public void hide(int t) {}
            public void show(int t) {}
            public void setSystemBarsBehavior(int b) {}
        };
    }
    public boolean requestFeature(int featureId) { return true; }


    public void setSustainedPerformanceMode(boolean enable) {}



    public WindowManager getWindowManager() { return new WindowManager() { public Display getDefaultDisplay() { return new Display(); } public void addView(View v, ViewGroup.LayoutParams p) {} public void updateViewLayout(View v, ViewGroup.LayoutParams p) {} public void removeView(View v) {} }; }

}
