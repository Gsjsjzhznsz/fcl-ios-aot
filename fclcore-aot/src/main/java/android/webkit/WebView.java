package android.webkit;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
public class WebView extends View {
    private final WebSettings settings = new WebSettings();
    public WebView(Context c) { super(c); }
    public WebView(Context c, AttributeSet a) { super(c, a); }
    public WebSettings getSettings() { return settings; }
    public void setWebViewClient(WebViewClient c) {}
    public void loadUrl(String url) {}
    public void destroy() {}
}
