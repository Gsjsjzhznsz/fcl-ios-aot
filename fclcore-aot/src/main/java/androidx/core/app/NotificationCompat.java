package androidx.core.app;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
public class NotificationCompat {
    public static final int PRIORITY_DEFAULT = 0, PRIORITY_LOW = -1, PRIORITY_HIGH = 1;
    public static class Builder {
        public Builder(Context context, String channelId) {}
        public Builder setContentTitle(CharSequence title) { return this; }
        public Builder setContentText(CharSequence text) { return this; }
        public Builder setSmallIcon(int icon) { return this; }
        public Builder setContentIntent(PendingIntent intent) { return this; }
        public Builder setOngoing(boolean ongoing) { return this; }
        public Builder setAutoCancel(boolean autoCancel) { return this; }
        public Builder setPriority(int pri) { return this; }
        public Builder setSilent(boolean silent) { return this; }
        public Builder setOnlyAlertOnce(boolean only) { return this; }
        public Builder setProgress(int max, int progress, boolean indeterminate) { return this; }
        public Builder addAction(int icon, CharSequence title, PendingIntent intent) { return this; }
        public Notification build() { return new Notification(); }
    }


}
