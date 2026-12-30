package org.libsdl.app;
import android.content.Context;
import android.view.Surface;
import android.view.SurfaceView;
public class SDLSurface extends SurfaceView {
    private static Surface nativeSurface;
    public SDLSurface(Context context) { super(context); }
    public void surfaceDestroyed() {}
    public void surfaceChanged() {}
    public void surfaceChanged(int format, int width, int height) {}
    public void nativeResize(int width, int height) {}
    public static void setNativeSurface(Surface s) { nativeSurface = s; }
    public static void clearNativeSurface() { nativeSurface = null; }
    public static Surface getNativeSurface() { return nativeSurface; }
}
