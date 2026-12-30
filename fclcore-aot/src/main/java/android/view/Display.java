package android.view;
import android.graphics.Point;
import android.util.DisplayMetrics;
public class Display {
    public static final int DEFAULT_DISPLAY = 0;
    public static class Mode {
        public int getModeId() { return 1; }
        public int getPhysicalWidth() { return 1194; }
        public int getPhysicalHeight() { return 834; }
        public float getRefreshRate() { return 60f; }
    }
    public int getRotation() { return Surface.ROTATION_0; }
    public float getRefreshRate() { return 60f; }
    public Mode getMode() { return new Mode(); }
    public Mode[] getSupportedModes() { return new Mode[] { new Mode() }; }
    public void getMetrics(DisplayMetrics outMetrics) {
        if (outMetrics != null) { outMetrics.widthPixels = 1194; outMetrics.heightPixels = 834; outMetrics.density = 2f; }
    }
    public void getRealMetrics(DisplayMetrics outMetrics) { getMetrics(outMetrics); }
    public void getSize(Point outSize) { if (outSize != null) { outSize.x = 1194; outSize.y = 834; } }
    public void getRealSize(Point outSize) { getSize(outSize); }


    public int getDisplayId() { return DEFAULT_DISPLAY; }

}
