package android.content;
import android.app.ActivityManager;
import com.tungsten.fcl.R;
public class Context {
    public static final String ACTIVITY_SERVICE = "activity";
    private final ContentResolver resolver = new ContentResolver();
    private final ActivityManager activityManager = new ActivityManager();

    public String getString(int resId) {
        if (resId == R.string.app_version) return "1.3.5.3-ios";
        if (resId == R.string.curse_api_key) return "";
        if (resId == R.string.version_list_refreshing) return "Refreshing version list...";
        return "";
    }
    public String getString(int resId, Object... formatArgs) {
        return getString(resId);
    }
    public ContentResolver getContentResolver() { return resolver; }
    public Object getSystemService(String name) {
        if (ACTIVITY_SERVICE.equals(name)) return activityManager;
        return null;
    }
}
