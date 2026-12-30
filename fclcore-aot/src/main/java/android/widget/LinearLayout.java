package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    private int orientation = VERTICAL;
    private int spacing = 0;

    public LinearLayout(Context context) {
        super(context);
    }

    public void setOrientation(int o) { this.orientation = o; requestLayout(); }
    public int getOrientation() { return orientation; }
    public void setSpacing(int s) { this.spacing = s; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxW = MeasureSpec.getSize(widthMeasureSpec);
        int maxH = MeasureSpec.getSize(heightMeasureSpec);
        int availW = Math.max(0, maxW - paddingLeft - paddingRight);
        int availH = Math.max(0, maxH - paddingTop - paddingBottom);

        if (orientation == VERTICAL) {
            int totalH = paddingTop + paddingBottom;
            int widest = 0;
            float totalWeight = 0f;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                if (lp.weight > 0) {
                    totalWeight += lp.weight;
                    continue;
                }
                int cwSpec = makeChildSpec(availW - lp.marginLeft - lp.marginRight, lp.width);
                int chSpec = makeChildSpec(availH, lp.height);
                c.measure(cwSpec, chSpec);
                totalH += c.getMeasuredHeight() + lp.marginTop + lp.marginBottom + spacing;
                widest = Math.max(widest, c.getMeasuredWidth() + lp.marginLeft + lp.marginRight);
            }
            if (totalWeight > 0) {
                int remH = Math.max(0, maxH - totalH);
                for (View c : children) {
                    if (c.getVisibility() == GONE) continue;
                    android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                    if (lp.weight <= 0) continue;
                    int allocH = (int) (remH * (lp.weight / totalWeight));
                    int cwSpec = makeChildSpec(availW - lp.marginLeft - lp.marginRight, lp.width);
                    c.measure(cwSpec, MeasureSpec.makeMeasureSpec(allocH, MeasureSpec.EXACTLY));
                    totalH += allocH + lp.marginTop + lp.marginBottom;
                    widest = Math.max(widest, c.getMeasuredWidth() + lp.marginLeft + lp.marginRight);
                }
            }
            setMeasuredDimension(resolveSize(widest + paddingLeft + paddingRight, widthMeasureSpec),
                    resolveSize(totalH, heightMeasureSpec));
        } else {
            int totalW = paddingLeft + paddingRight;
            int tallest = 0;
            float totalWeight = 0f;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                if (lp.weight > 0) {
                    totalWeight += lp.weight;
                    continue;
                }
                int cwSpec = makeChildSpec(availW, lp.width);
                int chSpec = makeChildSpec(availH - lp.marginTop - lp.marginBottom, lp.height);
                c.measure(cwSpec, chSpec);
                totalW += c.getMeasuredWidth() + lp.marginLeft + lp.marginRight + spacing;
                tallest = Math.max(tallest, c.getMeasuredHeight() + lp.marginTop + lp.marginBottom);
            }
            if (totalWeight > 0) {
                int remW = Math.max(0, maxW - totalW);
                for (View c : children) {
                    if (c.getVisibility() == GONE) continue;
                    android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                    if (lp.weight <= 0) continue;
                    int allocW = (int) (remW * (lp.weight / totalWeight));
                    int chSpec = makeChildSpec(availH - lp.marginTop - lp.marginBottom, lp.height);
                    c.measure(MeasureSpec.makeMeasureSpec(allocW, MeasureSpec.EXACTLY), chSpec);
                    totalW += allocW + lp.marginLeft + lp.marginRight;
                    tallest = Math.max(tallest, c.getMeasuredHeight() + lp.marginTop + lp.marginBottom);
                }
            }
            setMeasuredDimension(resolveSize(totalW, widthMeasureSpec),
                    resolveSize(tallest + paddingTop + paddingBottom, heightMeasureSpec));
        }
    }

    private int makeChildSpec(int avail, int lpDim) {
        if (lpDim == LayoutParams.MATCH_PARENT) return MeasureSpec.makeMeasureSpec(Math.max(0, avail), MeasureSpec.EXACTLY);
        if (lpDim == LayoutParams.WRAP_CONTENT) return MeasureSpec.makeMeasureSpec(Math.max(0, avail), MeasureSpec.AT_MOST);
        return MeasureSpec.makeMeasureSpec(Math.max(0, lpDim), MeasureSpec.EXACTLY);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l, h = b - t;
        if (orientation == VERTICAL) {
            int y = paddingTop;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                int cl = paddingLeft + lp.marginLeft;
                int ct = y + lp.marginTop;
                c.layout(cl, ct, cl + c.getMeasuredWidth(), ct + c.getMeasuredHeight());
                y = ct + c.getMeasuredHeight() + lp.marginBottom + spacing;
            }
        } else {
            int x = paddingLeft;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                int cl = x + lp.marginLeft;
                int ct = paddingTop + Math.max(0, (h - paddingTop - paddingBottom - c.getMeasuredHeight()) / 2);
                c.layout(cl, ct, cl + c.getMeasuredWidth(), ct + c.getMeasuredHeight());
                x = cl + c.getMeasuredWidth() + lp.marginRight + spacing;
            }
        }
    }


    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public float weight = 0f;
        public int gravity = -1;
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, float weight) { super(w, h); this.weight = weight; super.weight = weight; }
        public LayoutParams(ViewGroup.LayoutParams p) { super(p); }
    }
    public LinearLayout(Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public LinearLayout(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
    public void setGravity(int gravity) { this.mGravity = gravity; }
    public void setWeightSum(float weightSum) {}



    private int mGravity = 0;
    public int getGravity() { return mGravity; }

}
