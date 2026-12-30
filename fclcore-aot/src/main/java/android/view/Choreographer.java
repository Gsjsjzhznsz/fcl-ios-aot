package android.view;
public class Choreographer {
    public interface FrameCallback { void doFrame(long frameTimeNanos); }
    private static final Choreographer INST = new Choreographer();
    public static Choreographer getInstance() { return INST; }
    public void postFrameCallback(FrameCallback cb) { if (cb != null) cb.doFrame(System.nanoTime()); }
    public void removeFrameCallback(FrameCallback cb) {}


    public void postFrameCallbackDelayed(FrameCallback callback, long delayMillis) {
        if (callback != null) callback.doFrame(System.nanoTime());
    }

}
