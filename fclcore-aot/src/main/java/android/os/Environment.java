package android.os;
import android.content.Context;
import java.io.File;
public class Environment {
    public static final String MEDIA_MOUNTED = "mounted";
    public static final String DIRECTORY_DOWNLOADS = "Downloads";
    public static File getExternalStorageDirectory() {
        return Context.getIosDataRoot();
    }
    public static File getExternalStoragePublicDirectory(String type) {
        File d = new File(Context.getIosDataRoot(), type != null ? type : "public");
        if (!d.exists()) d.mkdirs();
        return d;
    }
    public static String getExternalStorageState() { return MEDIA_MOUNTED; }
    public static boolean isExternalStorageManager() { return true; }
}
