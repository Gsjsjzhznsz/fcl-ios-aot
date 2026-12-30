package android.graphics.drawable;
import android.graphics.Canvas;
public class StateListDrawable extends Drawable {
    private Drawable first;
    public void addState(int[] stateSet, Drawable drawable) { if (first == null) first = drawable; }
    @Override public void draw(Canvas canvas) { if (first != null) { first.setBounds(getBounds()); first.draw(canvas); } }
}
