package androidx.core.app;
import android.app.Notification;
import android.app.Service;
public class ServiceCompat {
    public static void startForeground(Service service, int id, Notification n, int type) {}
    public static void stopForeground(Service service, int flags) {}


    public static final int STOP_FOREGROUND_REMOVE = 1, STOP_FOREGROUND_DETACH = 2;

}
