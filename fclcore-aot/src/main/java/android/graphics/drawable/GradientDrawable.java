package android.graphics.drawable;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Rect;
public class GradientDrawable extends Drawable {
    public static final int RECTANGLE = 0;
    public static final int OVAL = 1;
    public static final int LINE = 2;
    public static final int RING = 3;
    public enum Orientation { TOP_BOTTOM, TR_BL, RIGHT_LEFT, BR_TL, BOTTOM_TOP, BL_TR, LEFT_RIGHT, TL_BR }

    private int color = 0;
    private int strokeWidth = 0;
    private int strokeColor = 0;
    private float mCornerRadius = 0f;
    private float[] cornerRadii;
    private int shape = RECTANGLE;

    public GradientDrawable() {}
    public GradientDrawable(Orientation orientation, int[] colors) {
        if (colors != null && colors.length > 0) this.color = colors[0];
    }
    public void setShape(int shape) { this.shape = shape; }
    public void setColor(int argb) { this.color = argb; invalidateSelf(); }
    public void setColor(ColorStateList csl) { if (csl != null) this.color = csl.getDefaultColor(); invalidateSelf(); }
    public int getColorValue() { return color; }
    @Override public void setTint(int tintColor) { super.setTint(tintColor); this.color = tintColor; invalidateSelf(); }
    @Override public void setTintList(ColorStateList tint) { super.setTintList(tint); if (tint != null) this.color = tint.getDefaultColor(); invalidateSelf(); }
    public void setStroke(int width, int color) { this.strokeWidth = width; this.strokeColor = color; invalidateSelf(); }
    public void setStroke(int width, ColorStateList csl) { this.strokeWidth = width; if (csl != null) this.strokeColor = csl.getDefaultColor(); invalidateSelf(); }
    public void setCornerRadius(float radius) { this.mCornerRadius = radius; invalidateSelf(); }
    public float getCornerRadius() { return mCornerRadius; }
    public float getCornerRadiusValue() { return mCornerRadius; }
    public float[] getCornerRadii() { return cornerRadii; }
    public void setCornerRadii(float[] radii) { this.cornerRadii = radii; if (radii != null && radii.length > 0) this.mCornerRadius = radii[0]; invalidateSelf(); }
    public void setGradientType(int type) {}
    public void setOrientation(Orientation o) {}
    public void setColors(int[] colors) { if (colors != null && colors.length > 0) this.color = colors[0]; }
    public void setSize(int w, int h) {}
    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (canvas != null && !b.isEmpty()) {
            if ((color >>> 24) != 0) canvas.drawRoundRect(b.left, b.top, b.right, b.bottom, mCornerRadius, mCornerRadius, color);
            if (strokeWidth > 0 && (strokeColor >>> 24) != 0) canvas.strokeRoundRect(b.left, b.top, b.right, b.bottom, mCornerRadius, mCornerRadius, strokeColor, strokeWidth);
        }
    }

    public int getShape() { return shape; }
}
