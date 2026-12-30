package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Native Android CoordinatorLayout supporting AppBarLayout at top + scrolling content below.
 */
public class CoordinatorLayout extends ViewGroup {

    public CoordinatorLayout(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int parentW = MeasureSpec.getSize(widthMeasureSpec);
        int parentH = MeasureSpec.getSize(heightMeasureSpec);
        int innerW = Math.max(0, parentW - paddingLeft - paddingRight);
        int innerH = Math.max(0, parentH - paddingTop - paddingBottom);

        int topUsed = 0;
        for (int i = 0; i < children.size(); i++) {
            View c = children.get(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = c.getLayoutParams();
            if (i == 0 && children.size() > 1 && lp.height == LayoutParams.WRAP_CONTENT) {
                int cw = MeasureSpec.makeMeasureSpec(Math.max(0, innerW - lp.marginLeft - lp.marginRight), MeasureSpec.EXACTLY);
                int ch = MeasureSpec.makeMeasureSpec(innerH, MeasureSpec.AT_MOST);
                c.measure(cw, ch);
                topUsed = c.getMeasuredHeight() + lp.marginTop + lp.marginBottom;
            } else {
                int remH = Math.max(0, innerH - topUsed - lp.marginTop - lp.marginBottom);
                int cw = (lp.width == LayoutParams.WRAP_CONTENT)
                        ? MeasureSpec.makeMeasureSpec(Math.max(0, innerW - lp.marginLeft - lp.marginRight), MeasureSpec.AT_MOST)
                        : MeasureSpec.makeMeasureSpec(Math.max(0, innerW - lp.marginLeft - lp.marginRight), MeasureSpec.EXACTLY);
                int ch = (lp.height == LayoutParams.WRAP_CONTENT)
                        ? MeasureSpec.makeMeasureSpec(remH, MeasureSpec.AT_MOST)
                        : MeasureSpec.makeMeasureSpec(remH, MeasureSpec.EXACTLY);
                c.measure(cw, ch);
            }
        }
        setMeasuredDimension(parentW, parentH);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int y = paddingTop;
        for (int i = 0; i < children.size(); i++) {
            View c = children.get(i);
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = c.getLayoutParams();
            int cl = paddingLeft + lp.marginLeft;
            int ct = y + lp.marginTop;
            c.layout(cl, ct, cl + c.getMeasuredWidth(), ct + c.getMeasuredHeight());
            if (i == 0 && children.size() > 1 && lp.height == LayoutParams.WRAP_CONTENT) {
                y = ct + c.getMeasuredHeight() + lp.marginBottom;
            }
        }
    }
}
