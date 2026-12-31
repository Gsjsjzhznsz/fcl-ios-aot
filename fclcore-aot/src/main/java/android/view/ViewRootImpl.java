package android.view;

import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Native Android ViewRootImpl running inside OpenJDK 17 on iOS.
 * Uses dirty-flag + 16ms frame coalescing so rapid property mutations or 120Hz touch moves
 * collapse into a single measure/layout/draw pass (and draw-only passes skip relayout).
 * Also maintains a Dialog overlay stack with Material card framing and post-layout runnable queue.
 */
public final class ViewRootImpl {
    private static final class OverlayEntry {
        final View view;
        final Runnable onBackdropDismiss;
        OverlayEntry(View view, Runnable onBackdropDismiss) {
            this.view = view;
            this.onBackdropDismiss = onBackdropDismiss;
        }
    }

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
    private volatile boolean initialLayoutDone = false;

    private final List<Runnable> pendingPostLayout = new ArrayList<>();
    private final List<OverlayEntry> overlays = new ArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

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

    public static void postWhenLaidOut(Runnable action) {
        if (action == null) return;
        ViewRootImpl vr = getInstance();
        if (vr.initialLayoutDone) {
            vr.mainHandler.post(action);
            return;
        }
        synchronized (vr.pendingPostLayout) {
            if (vr.initialLayoutDone) {
                vr.mainHandler.post(action);
            } else {
                vr.pendingPostLayout.add(action);
            }
        }
    }

    public void pushOverlay(View view, Runnable onBackdropDismiss) {
        if (view == null) return;
        synchronized (renderLock) {
            for (int i = overlays.size() - 1; i >= 0; i--) {
                if (overlays.get(i).view == view) overlays.remove(i);
            }
            overlays.add(new OverlayEntry(view, onBackdropDismiss));
            needsLayout.set(true);
            needsDraw.set(true);
        }
        scheduleFrame(0);
    }

    public void popOverlay(View view) {
        if (view == null) return;
        synchronized (renderLock) {
            for (int i = overlays.size() - 1; i >= 0; i--) {
                if (overlays.get(i).view == view) {
                    overlays.remove(i);
                }
            }
            needsLayout.set(true);
            needsDraw.set(true);
        }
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
        OverlayEntry topOverlay = null;
        synchronized (vr.renderLock) {
            root = vr.rootView;
            if (!vr.overlays.isEmpty()) {
                topOverlay = vr.overlays.get(vr.overlays.size() - 1);
            }
        }
        if (topOverlay != null) {
            View ov = topOverlay.view;
            vr.inBatch = true;
            try {
                if (xDp >= ov.getLeft() - 16 && xDp <= ov.getRight() + 16 && yDp >= ov.getTop() - 16 && yDp <= ov.getBottom() + 16) {
                    MotionEvent local = new MotionEvent(action, xDp - ov.getLeft(), yDp - ov.getTop());
                    ov.dispatchTouchEvent(local);
                } else if (action == MotionEvent.ACTION_UP && topOverlay.onBackdropDismiss != null) {
                    topOverlay.onBackdropDismiss.run();
                }
            } finally {
                vr.inBatch = false;
            }
            if (vr.needsDraw.get() || vr.needsLayout.get()) {
                vr.scheduleFrame(action == MotionEvent.ACTION_MOVE ? 12 : 0);
            }
            return;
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
        List<Runnable> toFlush = null;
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

                for (OverlayEntry entry : overlays) {
                    View ov = entry.view;
                    int maxW = Math.min(540, (int) (surfaceWidthDp * 0.72f));
                    int maxH = Math.min(620, (int) (surfaceHeightDp * 0.78f));
                    ov.measure(
                        View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST),
                        View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST));
                    int ow = Math.max(300, Math.min(maxW, ov.getMeasuredWidth()));
                    int oh = Math.max(140, Math.min(maxH, ov.getMeasuredHeight()));
                    // Re-measure with exact card size so child constraints (like right-aligned buttons) settle cleanly
                    ov.measure(
                        View.MeasureSpec.makeMeasureSpec(ow, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(oh, View.MeasureSpec.EXACTLY));
                    int ox = (surfaceWidthDp - ow) / 2;
                    int oy = (surfaceHeightDp - oh) / 2;
                    ov.layout(ox, oy, ox + ow, oy + oh);
                }

                if (!initialLayoutDone) {
                    initialLayoutDone = true;
                    synchronized (pendingPostLayout) {
                        if (!pendingPostLayout.isEmpty()) {
                            toFlush = new ArrayList<>(pendingPostLayout);
                            pendingPostLayout.clear();
                        }
                    }
                }
            }

            Canvas.nBeginFrame(surfaceWidthDp, surfaceHeightDp, density);
            Canvas canvas = new Canvas();
            rootView.draw(canvas);
            for (OverlayEntry entry : overlays) {
                canvas.drawRoundRect(0, 0, surfaceWidthDp, surfaceHeightDp, 0, 0, 0x80000000);
                View ov = entry.view;
                int pad = 16;
                float cl = ov.getLeft() - pad;
                float ct = ov.getTop() - pad;
                float cr = ov.getRight() + pad;
                float cb = ov.getBottom() + pad;
                // Material dialog card surface + subtle border
                canvas.drawRoundRect(cl, ct, cr, cb, 14f, 14f, 0xFAFFFFFF);
                canvas.strokeRoundRect(cl, ct, cr, cb, 14f, 14f, 0x26000000, 1f);
                canvas.save();
                canvas.translate(ov.getLeft(), ov.getTop());
                canvas.clipRect(0, 0, ov.getWidth(), ov.getHeight());
                ov.draw(canvas);
                canvas.restore();
            }
            Canvas.nEndFrame();
        }
        if (toFlush != null) {
            for (Runnable r : toFlush) {
                mainHandler.post(r);
            }
        }
    }
}
