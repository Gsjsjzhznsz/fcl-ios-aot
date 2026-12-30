package android.view;
public class ViewTreeObserver {
    public interface OnGlobalLayoutListener { void onGlobalLayout(); }
    public interface OnPreDrawListener { boolean onPreDraw(); }
    public void addOnGlobalLayoutListener(OnGlobalLayoutListener l) { if (l != null) l.onGlobalLayout(); }
    public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l) {}
    public void addOnPreDrawListener(OnPreDrawListener l) {}
    public void removeOnPreDrawListener(OnPreDrawListener l) {}


    public boolean isAlive() { return true; }



    public interface OnWindowFocusChangeListener { void onWindowFocusChanged(boolean hasFocus); }
    public void addOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}
    public void removeOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}

}
