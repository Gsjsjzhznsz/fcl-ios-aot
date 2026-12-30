package android.graphics.drawable;
import android.graphics.Canvas;
public class LayerDrawable extends Drawable {
    private final Drawable[] layers;
    public LayerDrawable(Drawable[] layers) { this.layers = layers != null ? layers : new Drawable[0]; }
    public Drawable getDrawable(int index) { return layers[index]; }
    public int getNumberOfLayers() { return layers.length; }
    @Override public void draw(Canvas canvas) { for (Drawable d : layers) if (d != null) { d.setBounds(getBounds()); d.draw(canvas); } }
}
