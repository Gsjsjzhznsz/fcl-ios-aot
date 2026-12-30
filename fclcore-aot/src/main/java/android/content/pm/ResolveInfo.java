package android.content.pm;
public class ResolveInfo {
    public ActivityInfo activityInfo = new ActivityInfo();
    public ServiceInfo serviceInfo = new ServiceInfo();
    public CharSequence loadLabel(PackageManager pm) { return ""; }
}
