package android.os;

public class Build {
    public static final String MODEL = "iPad";
    public static final String MANUFACTURER = "Apple";
    public static final String BRAND = "Apple";
    public static final String DEVICE = "iOS";
    public static final String[] SUPPORTED_ABIS = new String[]{"arm64-v8a"};

    public static class VERSION {
        public static final int SDK_INT = 34;
        public static final String RELEASE = "14";
    }

    public static class VERSION_CODES {
        public static final int M = 23;
        public static final int N = 24;
        public static final int O = 26;
        public static final int P = 28;
        public static final int Q = 29;
        public static final int R = 30;
        public static final int S = 31;
        public static final int TIRAMISU = 33;
        public static final int UPSIDE_DOWN_CAKE = 34;
    }


    public static final String[] SUPPORTED_64_BIT_ABIS = new String[] { "arm64-v8a" };
    public static final String[] SUPPORTED_32_BIT_ABIS = new String[] {};
    public static final String HARDWARE = "apple";
    public static final String PRODUCT = "iPad";

}
