package android.view;

import android.graphics.Canvas;

/**
 * Native Android ViewRootImpl running inside OpenJDK 17 on iOS.
 * Drives measure() -> layout() -> draw(Canvas) directly onto FCLAndroidSurfaceView.
 */
public final class ViewRootImpl {
    private static ViewRootImpl instance;
    private View rootView;
    private int surfaceWidthDp = 0;
    private int surfaceHeightDp = 0;
    private float density = 2.0f;
    private final Object renderLock = new Object();

    public static native void nRegisterNativeCallbacks();
    public static native String nGetResourceRootPath();

    private ViewRootImpl() {}

    public static synchronized ViewRootImpl getInstance() {
        if (instance == null) {
            instance = new ViewRootImpl();
        }
        return instance;
    }

    public void setView(View view) {
        synchronized (renderLock) {
            this.rootView = view;
        }
        try {
            nRegisterNativeCallbacks();
        } catch (UnsatisfiedLinkError ignored) {}
        performTraversals();
    }

    public static void onSurfaceChangedFromNative(int widthDp, int heightDp, float density) {
        ViewRootImpl vr = getInstance();
        synchronized (vr.renderLock) {
            vr.surfaceWidthDp = widthDp;
            vr.surfaceHeightDp = heightDp;
            vr.density = density > 0 ? density : 2.0f;
        }
        vr.performTraversals();
    }

    public static void dispatchTouchFromNative(int action, float xDp, float yDp) {
        ViewRootImpl vr = getInstance();
        View root;
        synchronized (vr.renderLock) {
            root = vr.rootView;
        }
        if (root != null) {
            MotionEvent ev = new MotionEvent(action, xDp, yDp);
            root.dispatchTouchEvent(ev);
            vr.performTraversals();
        }
    }

    public static void requestGlobalRedraw() {
        getInstance().performTraversals();
    }

    public static void requestGlobalRelayout() {
        getInstance().performTraversals();
    }

    public void performTraversals() {
        synchronized (renderLock) {
            if (rootView == null || surfaceWidthDp <= 0 || surfaceHeightDp <= 0) return;
            int wSpec = View.MeasureSpec.makeMeasureSpec(surfaceWidthDp, View.MeasureSpec.EXACTLY);
            int hSpec = View.MeasureSpec.makeMeasureSpec(surfaceHeightDp, View.MeasureSpec.EXACTLY);
            rootView.measure(wSpec, hSpec);
            rootView.layout(0, 0, surfaceWidthDp, surfaceHeightDp);

            Canvas.nBeginFrame(surfaceWidthDp, surfaceHeightDp, density);
            Canvas canvas = new Canvas();
            rootView.draw(canvas);
            Canvas.nEndFrame();
        }
    }
}
