package android.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
public class RelativeLayout extends FrameLayout {
    public static final int ALIGN_PARENT_LEFT = 9, ALIGN_PARENT_TOP = 10, ALIGN_PARENT_RIGHT = 11,
            ALIGN_PARENT_BOTTOM = 12, CENTER_IN_PARENT = 13, CENTER_HORIZONTAL = 14, CENTER_VERTICAL = 15,
            ALIGN_PARENT_START = 20, ALIGN_PARENT_END = 21, TRUE = -1;
    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }
        public void addRule(int verb) {}
        public void addRule(int verb, int subject) {}
        public void removeRule(int verb) {}
    }
    public RelativeLayout(Context context, android.util.AttributeSet attrs, int defStyleAttr, int defStyleRes) { super(context, attrs, defStyleAttr); }
    public RelativeLayout(Context context) { super(context); }
    public RelativeLayout(Context context, AttributeSet attrs) { super(context, attrs); }
    public RelativeLayout(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
}
