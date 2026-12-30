package androidx.appcompat.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
public class LinearLayoutCompat extends LinearLayout {
    public static class LayoutParams extends LinearLayout.LayoutParams {
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, float weight) { super(w, h, weight); }
        public LayoutParams(android.view.ViewGroup.LayoutParams p) { super(p); }
    }
    public LinearLayoutCompat(Context context) { super(context); }
    public LinearLayoutCompat(Context context, AttributeSet attrs) { super(context, attrs); }
    public LinearLayoutCompat(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
}
