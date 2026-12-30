package androidx.fragment.app;
public class FragmentTransaction {
    public FragmentTransaction replace(int containerViewId, Fragment fragment) { return this; }
    public FragmentTransaction add(int containerViewId, Fragment fragment) { return this; }
    public FragmentTransaction remove(Fragment fragment) { return this; }
    public FragmentTransaction setCustomAnimations(int enter, int exit) { return this; }
    public int commit() { return 0; }
    public int commitAllowingStateLoss() { return 0; }


    public FragmentTransaction replace(int containerViewId, Class<? extends Fragment> fragmentClass, android.os.Bundle args) { return this; }
    public FragmentTransaction add(int containerViewId, Class<? extends Fragment> fragmentClass, android.os.Bundle args) { return this; }

}
