package android.graphics.drawable;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
public class RippleDrawable extends Drawable {
    private final Drawable content;
    public RippleDrawable(ColorStateList color, Drawable content, Drawable mask) { this.content = content; }
    public void setColor(ColorStateList color) {}
    @Override public void draw(Canvas canvas) { if (content != null) { content.setBounds(getBounds()); content.draw(canvas); } }


    public void setRadius(int radius) {}

}
