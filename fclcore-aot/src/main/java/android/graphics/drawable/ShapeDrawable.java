package android.graphics.drawable;
import android.graphics.*;
import android.graphics.drawable.shapes.Shape;
public class ShapeDrawable extends Drawable {
    private final Paint paint = new Paint();
    public ShapeDrawable() {}
    public ShapeDrawable(Shape s) {}
    public Paint getPaint() { return paint; }
    public void setIntrinsicWidth(int w) {}
    public void setIntrinsicHeight(int h) {}
    @Override public void draw(Canvas canvas) {}
}
