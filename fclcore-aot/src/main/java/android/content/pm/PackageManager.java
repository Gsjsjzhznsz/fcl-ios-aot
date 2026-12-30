package android.content.pm;
import android.content.Intent;
import java.util.*;
public class PackageManager {
    public static class NameNotFoundException extends Exception {}
    public static final int PERMISSION_GRANTED = 0;
    public static final int PERMISSION_DENIED = -1;
    public static final int GET_META_DATA = 128;
    public static final int MATCH_DEFAULT_ONLY = 0x00010000;
    public PackageInfo getPackageInfo(String pkg, int flags) throws NameNotFoundException { return new PackageInfo(); }
    public ApplicationInfo getApplicationInfo(String pkg, int flags) throws NameNotFoundException { return new ApplicationInfo(); }
    public List<PackageInfo> getInstalledPackages(int flags) { return Collections.emptyList(); }
    public List<ResolveInfo> queryIntentActivities(Intent intent, int flags) { return Collections.emptyList(); }
    public Intent getLaunchIntentForPackage(String pkg) { return null; }


    public static final int GET_SHARED_LIBRARY_FILES = 1024;
    public android.content.res.Resources getResourcesForApplication(android.content.pm.ApplicationInfo app) throws NameNotFoundException {
        return new android.content.res.Resources();
    }



    public static final int GET_RESOLVED_FILTER = 0x00000040;

}
