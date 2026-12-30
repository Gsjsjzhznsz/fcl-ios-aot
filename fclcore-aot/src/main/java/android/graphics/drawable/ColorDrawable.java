package android.graphics.drawable;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
public class ColorDrawable extends Drawable {
    private int color;
    public ColorDrawable() { this(0); }
    public ColorDrawable(int color) { this.color = color; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; invalidateSelf(); }
    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (canvas != null && !b.isEmpty() && (color >>> 24) != 0) {
            canvas.drawRoundRect(b.left, b.top, b.right, b.bottom, 0f, 0f, color);
        }
    }
}
