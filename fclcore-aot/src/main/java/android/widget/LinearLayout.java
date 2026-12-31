package android.widget;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    private int orientation = HORIZONTAL;
    private int spacing = 0;
    private int mGravity = Gravity.START | Gravity.TOP;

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
                    int allocH = Math.max(0, (int) (remH * (lp.weight / totalWeight)) - lp.marginTop - lp.marginBottom);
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
                    int allocW = Math.max(0, (int) (remW * (lp.weight / totalWeight)) - lp.marginLeft - lp.marginRight);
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
        int innerW = Math.max(0, w - paddingLeft - paddingRight);
        int innerH = Math.max(0, h - paddingTop - paddingBottom);
        if (orientation == VERTICAL) {
            int contentH = 0;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                contentH += c.getMeasuredHeight() + lp.marginTop + lp.marginBottom + spacing;
            }
            int y = paddingTop;
            if ((mGravity & Gravity.CENTER_VERTICAL) == Gravity.CENTER_VERTICAL) {
                y = paddingTop + Math.max(0, (innerH - contentH) / 2);
            } else if ((mGravity & Gravity.BOTTOM) == Gravity.BOTTOM) {
                y = paddingTop + Math.max(0, innerH - contentH);
            }
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                int cw = c.getMeasuredWidth();
                int g = lp.gravity != -1 ? lp.gravity : mGravity;
                int cl = paddingLeft + lp.marginLeft;
                if ((g & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL) {
                    cl = paddingLeft + Math.max(0, (innerW - cw) / 2);
                } else if ((g & Gravity.END) == Gravity.END || (g & Gravity.RIGHT) == Gravity.RIGHT) {
                    cl = paddingLeft + Math.max(0, innerW - cw - lp.marginRight);
                }
                int ct = y + lp.marginTop;
                c.layout(cl, ct, cl + cw, ct + c.getMeasuredHeight());
                y = ct + c.getMeasuredHeight() + lp.marginBottom + spacing;
            }
        } else {
            int contentW = 0;
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                contentW += c.getMeasuredWidth() + lp.marginLeft + lp.marginRight + spacing;
            }
            int x = paddingLeft;
            if ((mGravity & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL) {
                x = paddingLeft + Math.max(0, (innerW - contentW) / 2);
            } else if ((mGravity & Gravity.END) == Gravity.END || (mGravity & Gravity.RIGHT) == Gravity.RIGHT) {
                x = paddingLeft + Math.max(0, innerW - contentW);
            }
            for (View c : children) {
                if (c.getVisibility() == GONE) continue;
                android.view.ViewGroup.LayoutParams lp = c.getLayoutParams();
                int ch = c.getMeasuredHeight();
                int g = lp.gravity != -1 ? lp.gravity : mGravity;
                int cl = x + lp.marginLeft;
                int ct = paddingTop + Math.max(0, (innerH - ch) / 2);
                if ((g & Gravity.TOP) == Gravity.TOP && (g & Gravity.BOTTOM) == 0) {
                    ct = paddingTop + lp.marginTop;
                } else if ((g & Gravity.BOTTOM) == Gravity.BOTTOM && (g & Gravity.TOP) == 0) {
                    ct = paddingTop + Math.max(0, innerH - ch - lp.marginBottom);
                }
                c.layout(cl, ct, cl + c.getMeasuredWidth(), ct + ch);
                x = cl + c.getMeasuredWidth() + lp.marginRight + spacing;
            }
        }
    }

    public static class LayoutParams extends ViewGroup.MarginLayoutParams {
        public LayoutParams(int w, int h) { super(w, h); }
        public LayoutParams(int w, int h, float weight) { super(w, h); this.weight = weight; }
        public LayoutParams(ViewGroup.LayoutParams p) { super(p); }
    }
    public LinearLayout(Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public LinearLayout(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
    public void setGravity(int gravity) { this.mGravity = gravity; requestLayout(); }
    public void setWeightSum(float weightSum) {}
    public int getGravity() { return mGravity; }
}
