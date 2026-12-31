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

    private static boolean isAppBar(View v) {
        return v instanceof com.google.android.material.appbar.AppBarLayout;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int parentW = MeasureSpec.getSize(widthMeasureSpec);
        int parentH = MeasureSpec.getSize(heightMeasureSpec);
        int availW = Math.max(0, parentW - paddingLeft - paddingRight);
        int availH = Math.max(0, parentH - paddingTop - paddingBottom);

        int appBarUsedH = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE || !isAppBar(child)) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            int ml = lp != null ? lp.leftMargin : 0;
            int mt = lp != null ? lp.topMargin : 0;
            int mr = lp != null ? lp.rightMargin : 0;
            int mb = lp != null ? lp.bottomMargin : 0;
            int cw = lp != null ? lp.width : LayoutParams.MATCH_PARENT;
            int ch = lp != null ? lp.height : LayoutParams.WRAP_CONTENT;
            int wSpec = cw == LayoutParams.MATCH_PARENT
                    ? MeasureSpec.makeMeasureSpec(Math.max(0, availW - ml - mr), MeasureSpec.EXACTLY)
                    : (cw >= 0 ? MeasureSpec.makeMeasureSpec(cw, MeasureSpec.EXACTLY)
                    : MeasureSpec.makeMeasureSpec(Math.max(0, availW - ml - mr), MeasureSpec.AT_MOST));
            int hSpec = ch >= 0
                    ? MeasureSpec.makeMeasureSpec(ch, MeasureSpec.EXACTLY)
                    : MeasureSpec.makeMeasureSpec(Math.max(0, availH - mt - mb), MeasureSpec.AT_MOST);
            child.measure(wSpec, hSpec);
            appBarUsedH += mt + child.getMeasuredHeight() + mb;
        }

        int contentAvailH = Math.max(0, availH - appBarUsedH);
        int maxW = 0, maxH = appBarUsedH;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE || isAppBar(child)) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            int ml = lp != null ? lp.leftMargin : 0;
            int mt = lp != null ? lp.topMargin : 0;
            int mr = lp != null ? lp.rightMargin : 0;
            int mb = lp != null ? lp.bottomMargin : 0;
            int cw = lp != null ? lp.width : LayoutParams.MATCH_PARENT;
            int ch = lp != null ? lp.height : LayoutParams.MATCH_PARENT;
            int wSpec = cw == LayoutParams.MATCH_PARENT
                    ? MeasureSpec.makeMeasureSpec(Math.max(0, availW - ml - mr), MeasureSpec.EXACTLY)
                    : (cw >= 0 ? MeasureSpec.makeMeasureSpec(cw, MeasureSpec.EXACTLY)
                    : MeasureSpec.makeMeasureSpec(Math.max(0, availW - ml - mr), MeasureSpec.AT_MOST));
            int hSpec = ch == LayoutParams.MATCH_PARENT
                    ? MeasureSpec.makeMeasureSpec(Math.max(0, contentAvailH - mt - mb), MeasureSpec.EXACTLY)
                    : (ch >= 0 ? MeasureSpec.makeMeasureSpec(ch, MeasureSpec.EXACTLY)
                    : MeasureSpec.makeMeasureSpec(Math.max(0, contentAvailH - mt - mb), MeasureSpec.AT_MOST));
            child.measure(wSpec, hSpec);
            maxW = Math.max(maxW, ml + child.getMeasuredWidth() + mr);
            maxH = Math.max(maxH, appBarUsedH + mt + child.getMeasuredHeight() + mb);
        }

        setMeasuredDimension(
                resolveSize(maxW + paddingLeft + paddingRight, widthMeasureSpec),
                resolveSize(maxH + paddingTop + paddingBottom, heightMeasureSpec)
        );
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int curTop = paddingTop;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE || !isAppBar(child)) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            int ml = lp != null ? lp.leftMargin : 0;
            int mt = lp != null ? lp.topMargin : 0;
            int mb = lp != null ? lp.bottomMargin : 0;
            int cl = paddingLeft + ml;
            int ct = curTop + mt;
            child.layout(cl, ct, cl + child.getMeasuredWidth(), ct + child.getMeasuredHeight());
            curTop = ct + child.getMeasuredHeight() + mb;
        }
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE || isAppBar(child)) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            int ml = lp != null ? lp.leftMargin : 0;
            int mt = lp != null ? lp.topMargin : 0;
            int cl = paddingLeft + ml;
            int ct = curTop + mt;
            child.layout(cl, ct, cl + child.getMeasuredWidth(), ct + child.getMeasuredHeight());
        }
    }
}
