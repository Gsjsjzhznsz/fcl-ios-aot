package android.os;
import java.io.*;
public class ParcelFileDescriptor implements Closeable {
    public static final int MODE_READ_ONLY = 0x10000000;
    public static final int MODE_WRITE_ONLY = 0x20000000;
    public static final int MODE_READ_WRITE = 0x30000000;
    public static final int MODE_CREATE = 0x08000000;
    public static final int MODE_TRUNCATE = 0x04000000;
    private final File file;
    public ParcelFileDescriptor(File f) { this.file = f; }
    public static ParcelFileDescriptor open(File file, int mode) throws FileNotFoundException { return new ParcelFileDescriptor(file); }
    public static ParcelFileDescriptor adoptFd(int fd) { return new ParcelFileDescriptor(null); }
    public FileDescriptor getFileDescriptor() { return FileDescriptor.in; }
    public int getFd() { return -1; }
    public int detachFd() { return -1; }
    @Override public void close() throws IOException {}


    public static final int MODE_APPEND = 0x02000000;

}
