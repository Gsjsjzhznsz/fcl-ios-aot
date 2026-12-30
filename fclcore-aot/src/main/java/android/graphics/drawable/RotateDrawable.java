package android.graphics.drawable;
import android.graphics.Canvas;
public class RotateDrawable extends Drawable {
    private Drawable drawable;
    public void setDrawable(Drawable d) { this.drawable = d; }
    public Drawable getDrawable() { return drawable; }
    @Override public void draw(Canvas canvas) { if (drawable != null) drawable.draw(canvas); }
}
