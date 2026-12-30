package android.content.pm;
import android.os.Bundle;
public class ApplicationInfo {
    public String packageName = "com.tungsten.fcl";
    public String nativeLibraryDir = "";
    public String sourceDir = "";
    public String dataDir = "";
    public Bundle metaData = new Bundle();


    public int uid = 501;



    public static final int FLAG_SYSTEM = 1;
    public int flags = 0;
    public android.graphics.drawable.Drawable loadIcon(PackageManager pm) { return new android.graphics.drawable.ColorDrawable(0); }
    public CharSequence loadLabel(PackageManager pm) { return packageName; }



    public int icon = 0;

}
