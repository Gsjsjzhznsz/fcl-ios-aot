package androidx.appcompat.app;
import androidx.fragment.app.FragmentActivity;
public class AppCompatActivity extends FragmentActivity {
    public AppCompatDelegate getDelegate() { return new AppCompatDelegate(); }
    public void supportFinishAfterTransition() { finish(); }
}
