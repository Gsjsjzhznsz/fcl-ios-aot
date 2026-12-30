package android.view;
import android.content.Context;
import android.graphics.SurfaceTexture;
import android.util.AttributeSet;
public class TextureView extends View {
    public interface SurfaceTextureListener {
        void onSurfaceTextureAvailable(SurfaceTexture surface, int w, int h);
        void onSurfaceTextureSizeChanged(SurfaceTexture surface, int w, int h);
        boolean onSurfaceTextureDestroyed(SurfaceTexture surface);
        void onSurfaceTextureUpdated(SurfaceTexture surface);
    }
    public TextureView(Context context) { super(context); }
    public TextureView(Context context, AttributeSet attrs) { super(context, attrs); }
    public void setSurfaceTextureListener(SurfaceTextureListener l) { this.listener = l; }
    public SurfaceTexture getSurfaceTexture() { return null; }
    public void setOpaque(boolean opaque) { this.opaque = opaque; }


    public boolean isAvailable() { return false; }
    public android.graphics.Bitmap getBitmap() { return null; }
    public android.graphics.Bitmap getBitmap(int width, int height) { return null; }
    public android.graphics.Bitmap getBitmap(android.graphics.Bitmap bitmap) { return bitmap; }



    private boolean opaque = true;
    private SurfaceTextureListener listener;
    public boolean isOpaque() { return opaque; }
    public SurfaceTextureListener getSurfaceTextureListener() { return listener; }

}
