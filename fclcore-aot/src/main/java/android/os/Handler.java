package android.os;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class Handler {
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FCL-iOS-MainLooper");
        t.setDaemon(true);
        return t;
    });
    public Handler() {}
    public Handler(Looper looper) {}
    public boolean post(Runnable r) {
        EXEC.execute(() -> { try { r.run(); } catch (Throwable t) { t.printStackTrace(); } });
        return true;
    }


    public void removeCallbacks(Runnable r) {}
    public void removeCallbacksAndMessages(Object token) {}
    public boolean sendEmptyMessage(int what) { return true; }
    public boolean sendEmptyMessageDelayed(int what, long delay) { return true; }
    public void removeMessages(int what) {}



    public boolean postDelayed(Runnable r, long delayMillis) {
        if (r != null) post(r);
        return true;
    }

}
