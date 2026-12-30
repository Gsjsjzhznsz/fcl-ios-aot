package androidx.activity.result;
import androidx.core.app.ActivityOptionsCompat;
public abstract class ActivityResultLauncher<I> {
    public void launch(I input) { launch(input, null); }
    public abstract void launch(I input, ActivityOptionsCompat options);
    public void unregister() {}
}
