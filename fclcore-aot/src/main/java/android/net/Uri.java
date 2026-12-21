package android.net;
public class Uri {
    private final String raw;
    public Uri(String raw) { this.raw = raw; }
    public static Uri parse(String uriString) { return new Uri(uriString); }
    public String getPath() { return raw; }
    @Override public String toString() { return raw; }
}
