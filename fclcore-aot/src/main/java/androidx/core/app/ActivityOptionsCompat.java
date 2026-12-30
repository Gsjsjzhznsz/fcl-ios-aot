package androidx.core.app;
import android.content.Context;
import android.os.Bundle;
public class ActivityOptionsCompat {
    public static ActivityOptionsCompat makeCustomAnimation(Context c, int enterResId, int exitResId) {
        return new ActivityOptionsCompat();
    }
    public Bundle toBundle() { return new Bundle(); }
}
