package android.webkit;
public class CookieManager {
    private static final CookieManager INST = new CookieManager();
    public static CookieManager getInstance() { return INST; }
    public void removeAllCookies(Object cb) {}
    public void flush() {}
}
