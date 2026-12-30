package android.content.pm;
public class PackageInfo {
    public String packageName = "com.tungsten.fcl";
    public String versionName = "1.3.5.5";
    public int versionCode = 1355;
    public ApplicationInfo applicationInfo = new ApplicationInfo();
    public long getLongVersionCode() { return versionCode; }


    public long lastUpdateTime = 0L;
    public long firstInstallTime = 0L;

}
