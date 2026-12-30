package android.graphics.drawable;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
public class BitmapDrawable extends Drawable {
    private final Bitmap bitmap;
    public BitmapDrawable(Bitmap bitmap) { this.bitmap = bitmap; }
    public BitmapDrawable(Resources res, Bitmap bitmap) { this.bitmap = bitmap; }
    public BitmapDrawable(Resources res, String filepath) { this.bitmap = null; }
    private final android.graphics.Paint paint = new android.graphics.Paint();
    public Bitmap getBitmap() { return bitmap; }
    public android.graphics.Paint getPaint() { return paint; }
    public void setFilterBitmap(boolean filter) { paint.setFilterBitmap(filter); }
    public boolean isFilterBitmap() { return paint.isFilterBitmap(); }
    @Override public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (canvas != null && bitmap != null) canvas.drawBitmap(bitmap, null, b, null);
    }
    @Override public int getIntrinsicWidth() { return bitmap != null ? bitmap.getWidth() : -1; }
    @Override public int getIntrinsicHeight() { return bitmap != null ? bitmap.getHeight() : -1; }
}
