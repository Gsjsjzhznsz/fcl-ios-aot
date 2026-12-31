package android.os;

import android.ios.UIKitNativeBridge;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Handler {
    private static final ScheduledExecutorService EXEC = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "FCL-iOS-MainLooper");
        t.setDaemon(true);
        return t;
    });

    public Handler() {}
    public Handler(Looper looper) {}

    private static Runnable wrap(Runnable r) {
        return () -> {
            try {
                r.run();
            } catch (Throwable t) {
                t.printStackTrace();
                try {
                    StringWriter sw = new StringWriter();
                    t.printStackTrace(new PrintWriter(sw));
                    UIKitNativeBridge.nLog("Handler", "Uncaught exception in posted Runnable:\n" + sw.toString());
                } catch (Throwable ignored) {}
            }
        };
    }

    public boolean post(Runnable r) {
        if (r != null) EXEC.execute(wrap(r));
        return true;
    }

    public boolean postDelayed(Runnable r, long delayMillis) {
        if (r != null) {
            if (delayMillis <= 0) {
                EXEC.execute(wrap(r));
            } else {
                EXEC.schedule(wrap(r), delayMillis, TimeUnit.MILLISECONDS);
            }
        }
        return true;
    }

    public void removeCallbacks(Runnable r) {}
    public void removeCallbacksAndMessages(Object token) {}
    public boolean sendEmptyMessage(int what) { return true; }
    public boolean sendEmptyMessageDelayed(int what, long delay) { return true; }
    public void removeMessages(int what) {}
}
