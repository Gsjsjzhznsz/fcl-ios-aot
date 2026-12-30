package android.view;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
public class Surface {
    public static final int ROTATION_0 = 0;
    public static final int ROTATION_90 = 1;
    public static final int ROTATION_180 = 2;
    public static final int ROTATION_270 = 3;
    public static final int FRAME_RATE_COMPATIBILITY_DEFAULT = 0;
    public static final int FRAME_RATE_COMPATIBILITY_FIXED_SOURCE = 1;
    public static final int CHANGE_FRAME_RATE_ONLY_IF_SEAMLESS = 0;
    public Surface() {}
    public Surface(SurfaceTexture st) {}
    public boolean isValid() { return true; }
    public void release() {}
    public Canvas lockCanvas(Rect inOutDirty) { return new Canvas(); }
    public void unlockCanvasAndPost(Canvas canvas) {}
    public void setFrameRate(float frameRate, int compatibility) {}
    public void setFrameRate(float frameRate, int compatibility, int changeFrameRateStrategy) {}


    public static final int CHANGE_FRAME_RATE_ALWAYS = 1;
    public void clearFrameRate() {}

}
