package android.system;
public class ErrnoException extends Exception {
    public final int errno;
    public ErrnoException(String fn, int errno) { super(fn); this.errno = errno; }
}
