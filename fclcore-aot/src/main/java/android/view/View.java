package android.view;

import android.content.Context;
import android.graphics.Canvas;

/**
 * Real Android View measurement / layout / Canvas drawing / MotionEvent dispatch implementation
 * running natively inside OpenJDK 17 on iOS (Zero DEX).
 */
public class View {
    public static final int VISIBLE = 0x00000000;
    public static final int INVISIBLE = 0x00000004;
    public static final int GONE = 0x00000008;

    public static final class MeasureSpec {
        private static final int MODE_SHIFT = 30;
        private static final int MODE_MASK = 0x3 << MODE_SHIFT;
        public static final int UNSPECIFIED = 0 << MODE_SHIFT;
        public static final int EXACTLY = 1 << MODE_SHIFT;
        public static final int AT_MOST = 2 << MODE_SHIFT;

        public static int makeMeasureSpec(int size, int mode) {
            return (Math.max(0, size) & ~MODE_MASK) | (mode & MODE_MASK);
        }

        public static int getMode(int measureSpec) {
            return measureSpec & MODE_MASK;
        }

        public static int getSize(int measureSpec) {
            return measureSpec & ~MODE_MASK;
        }
    }

    public interface OnClickListener {
        void onClick(View v);
    }

    protected final Context context;
    protected ViewGroup.LayoutParams layoutParams;
    protected String stringId = "";
    protected int id = -1;
    protected int visibility = VISIBLE;

    protected int measuredWidth;
    protected int measuredHeight;
    protected int left, top, right, bottom;
    protected int paddingLeft, paddingTop, paddingRight, paddingBottom;

    protected int backgroundColor = 0;
    protected float backgroundCornerRadius = 0f;
    protected int borderColor = 0;
    protected float borderWidth = 0f;
    protected String backgroundDrawableName = null;

    protected boolean clickable = false;
    protected boolean pressed = false;
    protected boolean selected = false;
    protected OnClickListener onClickListener;

    public View(Context context) {
        this.context = context;
    }

    public Context getContext() { return context; }
    public void setStringId(String id) { this.stringId = id != null ? id : ""; }
    public String getStringId() { return stringId; }
    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public ViewGroup.LayoutParams getLayoutParams() { return layoutParams; }
    public void setLayoutParams(ViewGroup.LayoutParams lp) { this.layoutParams = lp; }

    public void setPadding(int l, int t, int r, int b) {
        paddingLeft = l; paddingTop = t; paddingRight = r; paddingBottom = b;
    }

    public int getPaddingLeft() { return paddingLeft; }
    public int getPaddingTop() { return paddingTop; }
    public int getPaddingRight() { return paddingRight; }
    public int getPaddingBottom() { return paddingBottom; }

    public void setBackgroundColor(int argb) { this.backgroundColor = argb; invalidate(); }
    public void setBackgroundCornerRadius(float r) { this.backgroundCornerRadius = r; invalidate(); }
    public void setBorder(int argb, float width) { this.borderColor = argb; this.borderWidth = width; invalidate(); }
    public void setBackgroundDrawableName(String name) { this.backgroundDrawableName = name; invalidate(); }

    public void setVisibility(int v) { this.visibility = v; requestLayout(); }
    public int getVisibility() { return visibility; }

    public void setClickable(boolean c) { this.clickable = c; }
    public boolean isClickable() { return clickable || onClickListener != null; }
    public void setSelected(boolean s) { this.selected = s; invalidate(); }
    public boolean isSelected() { return selected; }

    public void setOnClickListener(OnClickListener l) {
        this.onClickListener = l;
        if (l != null) this.clickable = true;
    }

    public final int getMeasuredWidth() { return measuredWidth; }
    public final int getMeasuredHeight() { return measuredHeight; }
    public final int getWidth() { return Math.max(0, right - left); }
    public final int getHeight() { return Math.max(0, bottom - top); }
    public final int getLeft() { return left; }
    public final int getTop() { return top; }
    public final int getRight() { return right; }
    public final int getBottom() { return bottom; }

    protected final void setMeasuredDimension(int w, int h) {
        this.measuredWidth = Math.max(0, w);
        this.measuredHeight = Math.max(0, h);
    }

    public final void measure(int widthMeasureSpec, int heightMeasureSpec) {
        if (visibility == GONE) {
            setMeasuredDimension(0, 0);
            return;
        }
        onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = resolveSize(paddingLeft + paddingRight, widthMeasureSpec);
        int h = resolveSize(paddingTop + paddingBottom, heightMeasureSpec);
        setMeasuredDimension(w, h);
    }

    public static int resolveSize(int desired, int spec) {
        int mode = MeasureSpec.getMode(spec);
        int size = MeasureSpec.getSize(spec);
        if (mode == MeasureSpec.EXACTLY) return size;
        if (mode == MeasureSpec.AT_MOST) return Math.min(desired, size);
        return desired;
    }

    public void layout(int l, int t, int r, int b) {
        this.left = l;
        this.top = t;
        this.right = r;
        this.bottom = b;
        onLayout(true, l, t, r, b);
    }

    protected void onLayout(boolean changed, int l, int t, int r, int b) {}

    public void draw(Canvas canvas) {
        if (visibility != VISIBLE) return;
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (backgroundDrawableName != null) {
            canvas.drawDrawable(backgroundDrawableName, 0, 0, w, h, Canvas.SCALE_CENTER_CROP, 0);
        }
        if (backgroundColor != 0) {
            int col = pressed ? darken(backgroundColor) : backgroundColor;
            canvas.drawRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, col);
        }
        if (borderColor != 0 && borderWidth > 0) {
            canvas.strokeRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, borderColor, borderWidth);
        }
        onDraw(canvas);
    }

    protected void onDraw(Canvas canvas) {}

    public boolean dispatchTouchEvent(MotionEvent event) {
        if (visibility != VISIBLE) return false;
        return onTouchEvent(event);
    }

    public boolean onTouchEvent(MotionEvent event) {
        if (!isClickable()) return false;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                pressed = true;
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                boolean wasPressed = pressed;
                pressed = false;
                invalidate();
                if (wasPressed && event.getX() >= 0 && event.getX() <= getWidth() && event.getY() >= 0 && event.getY() <= getHeight()) {
                    if (onClickListener != null) onClickListener.onClick(this);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressed = false;
                invalidate();
                return true;
            default:
                return pressed;
        }
    }

    public View findViewByStringId(String targetId) {
        if (targetId != null && targetId.equals(this.stringId)) return this;
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends View> T findViewById(int targetId) {
        if (this.id == targetId && targetId != -1) return (T) this;
        String name = com.tungsten.fcl.RMap.idToName(targetId);
        if (name != null) return (T) findViewByStringId(name);
        return null;
    }

    public void invalidate() {
        ViewRootImpl.requestGlobalRedraw();
    }

    public void requestLayout() {
        ViewRootImpl.requestGlobalRelayout();
    }

    private static int darken(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (int) (((argb >>> 16) & 0xFF) * 0.85f);
        int g = (int) (((argb >>> 8) & 0xFF) * 0.85f);
        int b = (int) ((argb & 0xFF) * 0.85f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
