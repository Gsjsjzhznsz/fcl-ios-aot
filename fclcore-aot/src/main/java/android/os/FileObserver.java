package android.os;

import java.io.File;

public abstract class FileObserver {
    public static final int ALL_EVENTS = 0x00000fff;
    public static final int CREATE = 0x00000100;
    public static final int DELETE = 0x00000200;
    public static final int MODIFY = 0x00000002;
    public static final int MOVED_FROM = 0x00000040;
    public static final int MOVED_TO = 0x00000080;

    public FileObserver(String path) {}
    public FileObserver(String path, int mask) {}
    public FileObserver(File file) {}
    public FileObserver(File file, int mask) {}

    public void startWatching() {}
    public void stopWatching() {}
    public abstract void onEvent(int event, String path);
}
