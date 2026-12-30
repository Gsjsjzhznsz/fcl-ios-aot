package android.os;
public class StrictMode {
    public static class ThreadPolicy {
        public static class Builder {
            public Builder() {}
            public Builder detectAll() { return this; }
            public Builder detectNetwork() { return this; }
            public Builder detectCustomSlowCalls() { return this; }
            public Builder detectDiskReads() { return this; }
            public Builder detectDiskWrites() { return this; }
            public Builder penaltyLog() { return this; }
            public Builder penaltyDeath() { return this; }
            public Builder permitAll() { return this; }
            public ThreadPolicy build() { return new ThreadPolicy(); }
        }
    }
    public static class VmPolicy {
        public static class Builder {
            public Builder() {}
            public Builder detectAll() { return this; }
            public Builder detectLeakedSqlLiteObjects() { return this; }
            public Builder detectLeakedClosableObjects() { return this; }
            public Builder detectActivityLeaks() { return this; }
            public Builder penaltyLog() { return this; }
            public Builder penaltyDeath() { return this; }
            public VmPolicy build() { return new VmPolicy(); }
        }
    }
    public static void setThreadPolicy(ThreadPolicy policy) {}
    public static void setVmPolicy(VmPolicy policy) {}


}
