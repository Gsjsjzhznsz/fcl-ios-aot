package android.graphics.drawable;
import android.content.res.ColorStateList;
import android.graphics.*;
public abstract class Drawable {
    public interface Callback {
        void invalidateDrawable(Drawable who);
        void scheduleDrawable(Drawable who, Runnable what, long when);
        void unscheduleDrawable(Drawable who, Runnable what);
    }
    private Rect bounds = new Rect();
    private int alpha = 255;
    private int tintColor = 0;
    public abstract void draw(Canvas canvas);
    public void setAlpha(int alpha) { this.alpha = alpha; }
    public int getAlpha() { return alpha; }
    public void setColorFilter(ColorFilter cf) { this.mColorFilter = cf; }
    public void setColorFilter(int color, PorterDuff.Mode mode) {}
    public void clearColorFilter() {}
    public void setTint(int tintColor) { this.tintColor = tintColor; }
    public void setTintList(ColorStateList tint) { if (tint != null) this.tintColor = tint.getDefaultColor(); }
    public void setTintMode(PorterDuff.Mode tintMode) {}
    public int getTintColor() { return tintColor; }
    public void setBounds(int l, int t, int r, int b) { bounds.set(l, t, r, b); }
    public void setBounds(Rect bounds) { this.bounds.set(bounds); }
    public Rect getBounds() { return bounds; }
    public int getIntrinsicWidth() { return -1; }
    public int getIntrinsicHeight() { return -1; }
    public int getOpacity() { return -3; }
    public Drawable mutate() { return this; }
    public void invalidateSelf() {}
    public boolean setState(int[] stateSet) { return false; }
    public void setCallback(Callback cb) {}


    public static abstract class ConstantState {
        public abstract Drawable newDrawable();
        public Drawable newDrawable(android.content.res.Resources res) { return newDrawable(); }
    }
    public ConstantState getConstantState() {
        final Drawable self = this;
        return new ConstantState() { @Override public Drawable newDrawable() { return self; } };
    }



    private int level = 0;
    public int getLevel() { return level; }
    public boolean setLevel(int level) { this.level = level; return true; }



    private ColorFilter mColorFilter;
    public ColorFilter getColorFilter() { return mColorFilter; }



    protected void onBoundsChange(android.graphics.Rect bounds) {}

}
