package androidx.fragment.app;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.lifecycle.*;

public class Fragment implements LifecycleOwner, ViewModelStoreOwner {
    private Context context;
    private View view;
    private final LifecycleRegistry lifecycle = new LifecycleRegistry(this);
    public Context getContext() { return context; }
    public Context requireContext() { return context; }
    public FragmentActivity getActivity() { return context instanceof FragmentActivity ? (FragmentActivity) context : null; }
    public FragmentActivity requireActivity() { return getActivity(); }
    public View getView() { return view; }
    public void onCreate(Bundle savedInstanceState) {}
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) { return null; }
    public void onViewCreated(View view, Bundle savedInstanceState) {}
    public void onResume() {}
    public void onPause() {}
    public void onDestroy() {}
    @Override public Lifecycle getLifecycle() { return lifecycle; }


    public boolean isAdded() { return true; }
    public String getString(int resId) { return context != null ? context.getString(resId) : ""; }
    public String getString(int resId, Object... args) { return context != null ? context.getString(resId, args) : ""; }

}
