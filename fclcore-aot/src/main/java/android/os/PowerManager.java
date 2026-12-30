package android.os;
public class PowerManager {
    public static final int PARTIAL_WAKE_LOCK = 1;
    public class WakeLock {
        private boolean held = false;
        public void acquire() { held = true; }
        public void acquire(long timeout) { held = true; }
        public void release() { held = false; }
        public boolean isHeld() { return held; }
    }
    public boolean isIgnoringBatteryOptimizations(String packageName) { return true; }
    public WakeLock newWakeLock(int levelAndFlags, String tag) { return new WakeLock(); }
}
