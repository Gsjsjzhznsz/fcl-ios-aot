package android.app;
public class Notification {

    public static final String CATEGORY_SERVICE = "service";
    public static final int VISIBILITY_PUBLIC = 1;
    public static final int VISIBILITY_PRIVATE = 0;
    public static final int VISIBILITY_SECRET = -1;
    public static final int PRIORITY_LOW = -1;
    public static final int PRIORITY_DEFAULT = 0;
    public static final int PRIORITY_HIGH = 1;
    public static class Builder {
        public Builder(android.content.Context context) {}
        public Builder(android.content.Context context, String channelId) {}
        public Builder setContentTitle(CharSequence title) { return this; }
        public Builder setContentText(CharSequence text) { return this; }
        public Builder setSmallIcon(int icon) { return this; }
        public Builder setOngoing(boolean ongoing) { return this; }
        public Builder setWhen(long when) { return this; }
        public Builder setOnlyAlertOnce(boolean b) { return this; }
        public Builder setShowWhen(boolean b) { return this; }
        public Builder setAutoCancel(boolean b) { return this; }
        public Builder setSilent(boolean b) { return this; }
        public Builder setForegroundServiceBehavior(int b) { return this; }
        public Builder setVisibility(int v) { return this; }
        public Builder setLocalOnly(boolean b) { return this; }
        public Builder setSound(android.net.Uri u) { return this; }
        public Builder setVibrate(long[] v) { return this; }
        public Builder setProgress(int max, int p, boolean ind) { return this; }
        public Builder setSubText(CharSequence t) { return this; }
        public Builder setTicker(CharSequence t) { return this; }
        public Builder setStyle(Object s) { return this; }
        public Builder setCategory(String category) { return this; }
        public Builder setPriority(int pri) { return this; }
        public Builder setContentIntent(PendingIntent intent) { return this; }
        public Builder setDeleteIntent(PendingIntent intent) { return this; }
        public Builder addAction(int icon, CharSequence title, PendingIntent intent) { return this; }
        public Notification build() { return new Notification(); }
    }

}
