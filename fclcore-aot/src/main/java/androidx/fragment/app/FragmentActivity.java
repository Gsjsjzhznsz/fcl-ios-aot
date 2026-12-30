package androidx.fragment.app;
import android.app.Activity;
import androidx.activity.result.*;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.lifecycle.*;

public class FragmentActivity extends Activity implements LifecycleOwner, ViewModelStoreOwner {
    private final LifecycleRegistry lifecycle = new LifecycleRegistry(this);
    private final FragmentManager fm = new FragmentManager();
    public FragmentManager getSupportFragmentManager() { return fm; }
    @Override public Lifecycle getLifecycle() { return lifecycle; }
    public <I, O> ActivityResultLauncher<I> registerForActivityResult(
            ActivityResultContract<I, O> contract, ActivityResultCallback<O> callback) {
        return new ActivityResultLauncher<I>() {
            @Override public void launch(I input, androidx.core.app.ActivityOptionsCompat options) {}
        };
    }
}
