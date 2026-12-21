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
        EXEC.execute(r);
        return true;
    }
}
