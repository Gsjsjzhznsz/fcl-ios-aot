package android.app;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
public abstract class Service extends Context {
    public static final int START_STICKY = 1, START_NOT_STICKY = 2;
    public void onCreate() {}
    public int onStartCommand(Intent intent, int flags, int startId) { return START_NOT_STICKY; }
    public void onDestroy() {}
    public IBinder onBind(Intent intent) { return null; }
    public void stopSelf() {}
    public void startForeground(int id, Notification n) {}
    public void stopForeground(boolean removeNotification) {}
    public void stopForeground(int flags) {}


    public static final int STOP_FOREGROUND_REMOVE = 1, STOP_FOREGROUND_DETACH = 2;

}
