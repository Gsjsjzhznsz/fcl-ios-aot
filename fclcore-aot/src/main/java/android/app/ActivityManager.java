package android.app;
public class ActivityManager {
    public static class MemoryInfo {
        public long totalMem = 4096L * 1024L * 1024L;
        public long availMem = 2048L * 1024L * 1024L;
        public boolean lowMemory = false;
    }
    public void getMemoryInfo(MemoryInfo outInfo) {
        if (outInfo != null) {
            outInfo.totalMem = Math.max(Runtime.getRuntime().maxMemory(), 2048L * 1024L * 1024L);
            outInfo.availMem = Math.max(Runtime.getRuntime().freeMemory(), 1024L * 1024L * 1024L);
        }
    }
}
