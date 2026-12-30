package android.net.wifi;
public class WifiManager {
    public static final int WIFI_MODE_FULL_HIGH_PERF = 3;
    public class WifiLock {
        private boolean held = false;
        public void acquire() { held = true; }
        public void release() { held = false; }
        public boolean isHeld() { return held; }
    }
    public WifiLock createWifiLock(int lockType, String tag) { return new WifiLock(); }
}
