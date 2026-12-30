package androidx.core.app;
import android.app.Notification;
import android.content.Context;
public class NotificationManagerCompat {
    public static NotificationManagerCompat from(Context context) { return new NotificationManagerCompat(); }
    public void notify(int id, Notification n) {}
    public void cancel(int id) {}
    public boolean areNotificationsEnabled() { return false; }
}
