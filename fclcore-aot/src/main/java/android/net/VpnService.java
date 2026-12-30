package android.net;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.ParcelFileDescriptor;
public class VpnService extends Service {
    public static Intent prepare(Context c) { return null; }
    public class Builder {
        public Builder addDisallowedApplication(String packageName) throws android.content.pm.PackageManager.NameNotFoundException { return this; }

        public Builder setSession(String s) { return this; }
        public Builder addAddress(String a, int p) { return this; }
        public Builder addRoute(String a, int p) { return this; }
        public Builder setMtu(int m) { return this; }
        public ParcelFileDescriptor establish() { return null; }
    }


    public void onRevoke() {}

}
