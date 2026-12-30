package androidx.coordinatorlayout.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
public class CoordinatorLayout extends FrameLayout {
    public static abstract class Behavior<V extends View> {
        public Behavior() {}
        public Behavior(Context context, AttributeSet attrs) {}
    }
    public static class LayoutParams extends FrameLayout.LayoutParams {
        private Behavior<?> mBehavior;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(ViewGroup.LayoutParams p) { super(p); }
        public void setBehavior(Behavior<?> b) { this.mBehavior = b; }
        public Behavior<?> getBehavior() { return mBehavior; }
    }
    public CoordinatorLayout(Context context) { super(context); }
    public CoordinatorLayout(Context context, AttributeSet attrs) { super(context, attrs); }
    public CoordinatorLayout(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
}
