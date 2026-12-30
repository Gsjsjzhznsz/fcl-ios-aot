package android.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public class FrameLayout extends ViewGroup {
    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public int gravity = -1;
        public LayoutParams(int width, int height) { super(width, height); }
        public LayoutParams(int width, int height, int gravity) { super(width, height); this.gravity = gravity; }
        public LayoutParams(ViewGroup.LayoutParams source) { super(source); }
    }
    public FrameLayout(Context context) { super(context); }
    public FrameLayout(Context context, AttributeSet attrs) { super(context, attrs); }
    public FrameLayout(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        int maxW = 0, maxH = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() != GONE) {
                ViewGroup.LayoutParams lp = c.getLayoutParams();
                int cw = (lp != null && lp.width > 0) ? MeasureSpec.makeMeasureSpec(lp.width, MeasureSpec.EXACTLY)
                        : (lp != null && lp.width == ViewGroup.LayoutParams.MATCH_PARENT ? MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY)
                        : MeasureSpec.makeMeasureSpec(w, MeasureSpec.AT_MOST));
                int ch = (lp != null && lp.height > 0) ? MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY)
                        : (lp != null && lp.height == ViewGroup.LayoutParams.MATCH_PARENT ? MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
                        : MeasureSpec.makeMeasureSpec(h, MeasureSpec.AT_MOST));
                c.measure(cw, ch);
                maxW = Math.max(maxW, c.getMeasuredWidth());
                maxH = Math.max(maxH, c.getMeasuredHeight());
            }
        }
        int fw = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY ? w : Math.max(maxW + getPaddingLeft() + getPaddingRight(), getMinimumWidth());
        int fh = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY ? h : Math.max(maxH + getPaddingTop() + getPaddingBottom(), getMinimumHeight());
        setMeasuredDimension(fw, fh);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int pl = getPaddingLeft(), pt = getPaddingTop();
        for (int i = 0; i < getChildCount(); i++) {
            View c = getChildAt(i);
            if (c.getVisibility() != GONE) {
                int cw = c.getMeasuredWidth();
                int ch = c.getMeasuredHeight();
                c.layout(pl, pt, pl + cw, pt + ch);
            }
        }
    }
}
