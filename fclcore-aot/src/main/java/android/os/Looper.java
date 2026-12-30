package android.os;
public final class Looper {
    private static final Looper MAIN = new Looper();
    public static Looper getMainLooper() { return MAIN; }


    public static Looper myLooper() { return getMainLooper(); }



    public void setMessageLogging(android.util.Printer printer) {}
    public Thread getThread() { return Thread.currentThread(); }

}
