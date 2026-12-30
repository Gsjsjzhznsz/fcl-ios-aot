package android.system;
import java.io.File;
public class Os {
    public static void setenv(String name, String value, boolean overwrite) throws ErrnoException {}
    public static void unsetenv(String name) throws ErrnoException {}
    public static String getenv(String name) { return System.getenv(name); }
    public static void symlink(String oldPath, String newPath) throws ErrnoException {}
    public static void chmod(String path, int mode) throws ErrnoException {}
    public static StructStat stat(String path) throws ErrnoException { return new StructStat(); }
    public static StructStat lstat(String path) throws ErrnoException { return new StructStat(); }
    public static String readlink(String path) throws ErrnoException { return path; }
}
