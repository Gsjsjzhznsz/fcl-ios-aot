package android.opengl;
import android.content.Context;
import android.util.AttributeSet;
import android.view.SurfaceView;
public class GLSurfaceView extends SurfaceView {
    public static final int RENDERMODE_WHEN_DIRTY = 0, RENDERMODE_CONTINUOUSLY = 1;
    public interface Renderer {
        void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl, javax.microedition.khronos.egl.EGLConfig config);
        void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl, int width, int height);
        void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl);
    }
    public GLSurfaceView(Context c) { super(c); }
    public GLSurfaceView(Context c, AttributeSet a) { super(c, a); }
    public void setEGLContextClientVersion(int v) {}
    public void setEGLConfigChooser(int r, int g, int b, int a, int d, int s) {}
    public void setRenderer(Renderer r) {}
    public void setRenderMode(int m) {}
    public void requestRender() {}
    public void queueEvent(Runnable r) {}
    public void onResume() {}
    public void onPause() {}
}
