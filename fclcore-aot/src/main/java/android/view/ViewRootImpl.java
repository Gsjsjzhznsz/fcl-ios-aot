package android.view;

import android.graphics.Canvas;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Native Android ViewRootImpl running inside OpenJDK 17 on iOS.
 * Uses dirty-flag + 16ms frame coalescing so rapid property mutations or 120Hz touch moves
 * collapse into a single measure/layout/draw pass (and draw-only passes skip relayout).
 */
public final class ViewRootImpl {
    private static ViewRootImpl instance;
    private View rootView;
    private int surfaceWidthDp = 0;
    private int surfaceHeightDp = 0;
    private float density = 2.0f;
    private final Object renderLock = new Object();

    private final AtomicBoolean needsLayout = new AtomicBoolean(true);
    private final AtomicBoolean needsDraw = new AtomicBoolean(true);
    private final AtomicBoolean frameScheduled = new AtomicBoolean(false);
    private volatile boolean inBatch = false;

    private final ScheduledExecutorService frameScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "FCL-UI-Choreographer");
        t.setDaemon(true);
        return t;
    });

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
            needsLayout.set(true);
            needsDraw.set(true);
        }
        try {
            nRegisterNativeCallbacks();
        } catch (UnsatisfiedLinkError ignored) {}
        scheduleFrame(0);
    }

    public static void beginBatch() {
        getInstance().inBatch = true;
    }

    public static void endBatch(boolean relayout) {
        ViewRootImpl vr = getInstance();
        vr.inBatch = false;
        if (relayout) vr.needsLayout.set(true);
        vr.needsDraw.set(true);
        vr.scheduleFrame(0);
    }

    public static void onSurfaceChangedFromNative(int widthDp, int heightDp, float density) {
        ViewRootImpl vr = getInstance();
        synchronized (vr.renderLock) {
            if (vr.surfaceWidthDp == widthDp && vr.surfaceHeightDp == heightDp
                    && Math.abs(vr.density - density) < 0.01f) {
                return;
            }
            vr.surfaceWidthDp = widthDp;
            vr.surfaceHeightDp = heightDp;
            vr.density = density > 0 ? Math.min(density, 2.0f) : 2.0f;
            vr.needsLayout.set(true);
            vr.needsDraw.set(true);
        }
        vr.scheduleFrame(0);
    }

    public static void dispatchTouchFromNative(int action, float xDp, float yDp) {
        ViewRootImpl vr = getInstance();
        View root;
        synchronized (vr.renderLock) {
            root = vr.rootView;
        }
        if (root != null) {
            vr.inBatch = true;
            try {
                MotionEvent ev = new MotionEvent(action, xDp, yDp);
                root.dispatchTouchEvent(ev);
            } finally {
                vr.inBatch = false;
            }
            if (vr.needsDraw.get() || vr.needsLayout.get()) {
                vr.scheduleFrame(action == MotionEvent.ACTION_MOVE ? 12 : 0);
            }
        }
    }

    public static void requestGlobalRedraw() {
        ViewRootImpl vr = getInstance();
        vr.needsDraw.set(true);
        if (!vr.inBatch) {
            vr.scheduleFrame(12);
        }
    }

    public static void requestGlobalRelayout() {
        ViewRootImpl vr = getInstance();
        vr.needsLayout.set(true);
        vr.needsDraw.set(true);
        if (!vr.inBatch) {
            vr.scheduleFrame(12);
        }
    }

    private void scheduleFrame(long delayMs) {
        if (frameScheduled.compareAndSet(false, true)) {
            frameScheduler.schedule(() -> {
                frameScheduled.set(false);
                performTraversals();
            }, delayMs, TimeUnit.MILLISECONDS);
        }
    }

    public void performTraversals() {
        synchronized (renderLock) {
            if (rootView == null || surfaceWidthDp <= 0 || surfaceHeightDp <= 0) return;
            boolean doLayout = needsLayout.getAndSet(false);
            boolean doDraw = needsDraw.getAndSet(false) || doLayout;
            if (!doDraw) return;

            if (doLayout) {
                int wSpec = View.MeasureSpec.makeMeasureSpec(surfaceWidthDp, View.MeasureSpec.EXACTLY);
                int hSpec = View.MeasureSpec.makeMeasureSpec(surfaceHeightDp, View.MeasureSpec.EXACTLY);
                rootView.measure(wSpec, hSpec);
                rootView.layout(0, 0, surfaceWidthDp, surfaceHeightDp);
            }

            Canvas.nBeginFrame(surfaceWidthDp, surfaceHeightDp, density);
            Canvas canvas = new Canvas();
            rootView.draw(canvas);
            Canvas.nEndFrame();
        }
    }
}
