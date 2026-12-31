package android.view;

import android.content.Context;
import android.graphics.Canvas;
import java.util.ArrayList;
import java.util.List;

public class ViewGroup extends View {
    public static class LayoutParams {
        public static final int MATCH_PARENT = -1;
        public static final int WRAP_CONTENT = -2;

        public int width;
        public int height;
        public int marginLeft, marginTop, marginRight, marginBottom;
        public float weight = 0f;
        public int gravity = -1;

        // ConstraintLayout attributes
        public float widthPercent = -1f;
        public float heightPercent = -1f;
        public float horizontalBias = 0.5f;
        public float verticalBias = 0.5f;
        public String startToStartOf;
        public String startToEndOf;
        public String endToEndOf;
        public String endToStartOf;
        public String topToTopOf;
        public String topToBottomOf;
        public String bottomToBottomOf;
        public String bottomToTopOf;
        public String horizontalChainStyle;

        public LayoutParams(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    protected final List<View> children = new ArrayList<>();
    private View touchTarget = null;

    public ViewGroup(Context context) {
        super(context);
    }

    public void addView(View child) {
        if (child == null) return;
        if (child.getLayoutParams() == null) {
            child.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        }
        child.setParentInternal(this);
        children.add(child);
        requestLayout();
    }

    public void removeAllViews() {
        children.clear();
        touchTarget = null;
        requestLayout();
    }

    public int getChildCount() { return children.size(); }
    public View getChildAt(int idx) { return children.get(idx); }

    @Override
    public void draw(Canvas canvas) {
        if (visibility != VISIBLE) return;
        super.draw(canvas);
        dispatchDraw(canvas);
    }

    protected void dispatchDraw(Canvas canvas) {
        for (int i = 0; i < children.size(); i++) {
            View child = children.get(i);
            if (child.getVisibility() != VISIBLE || child.getAlpha() <= 0.01f) continue;
            canvas.save();
            canvas.translate(child.getLeft() + child.getTranslationX(), child.getTop() + child.getTranslationY());
            canvas.clipRect(0, 0, child.getWidth(), child.getHeight());
            child.draw(canvas);
            canvas.restore();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (visibility != VISIBLE) return false;
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN) {
            touchTarget = null;
            for (int i = children.size() - 1; i >= 0; i--) {
                View child = children.get(i);
                if (child.getVisibility() != VISIBLE) continue;
                float x = event.getX(), y = event.getY();
                if (x >= child.getLeft() && x <= child.getRight() && y >= child.getTop() && y <= child.getBottom()) {
                    MotionEvent local = event.copyOffset(-child.getLeft(), -child.getTop());
                    if (child.dispatchTouchEvent(local)) {
                        touchTarget = child;
                        return true;
                    }
                }
            }
            return onTouchEvent(event);
        } else {
            if (touchTarget != null) {
                MotionEvent local = event.copyOffset(-touchTarget.getLeft(), -touchTarget.getTop());
                boolean handled = touchTarget.dispatchTouchEvent(local);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    touchTarget = null;
                }
                return handled;
            }
            return onTouchEvent(event);
        }
    }

    @Override
    public View findViewByStringId(String targetId) {
        View self = super.findViewByStringId(targetId);
        if (self != null) return self;
        for (int i = 0; i < children.size(); i++) {
            View found = children.get(i).findViewByStringId(targetId);
            if (found != null) return found;
        }
        return null;
    }

    public static class MarginLayoutParams extends LayoutParams {
        public int leftMargin, topMargin, rightMargin, bottomMargin;
        public MarginLayoutParams(int width, int height) { super(width, height); }
        public MarginLayoutParams(LayoutParams source) {
            super(source != null ? source.width : WRAP_CONTENT, source != null ? source.height : WRAP_CONTENT);
            if (source != null) {
                this.weight = source.weight;
                this.gravity = source.gravity;
                this.horizontalBias = source.horizontalBias;
                this.verticalBias = source.verticalBias;
                this.widthPercent = source.widthPercent;
                this.heightPercent = source.heightPercent;
                this.startToStartOf = source.startToStartOf;
                this.startToEndOf = source.startToEndOf;
                this.endToEndOf = source.endToEndOf;
                this.endToStartOf = source.endToStartOf;
                this.topToTopOf = source.topToTopOf;
                this.topToBottomOf = source.topToBottomOf;
                this.bottomToBottomOf = source.bottomToBottomOf;
                this.bottomToTopOf = source.bottomToTopOf;
                this.marginLeft = source.marginLeft; this.marginTop = source.marginTop;
                this.marginRight = source.marginRight; this.marginBottom = source.marginBottom;
                this.leftMargin = source.marginLeft; this.topMargin = source.marginTop;
                this.rightMargin = source.marginRight; this.bottomMargin = source.marginBottom;
            }
        }
        public void setMargins(int l, int t, int r, int b) {
            leftMargin = marginLeft = l; topMargin = marginTop = t;
            rightMargin = marginRight = r; bottomMargin = marginBottom = b;
        }
        public void setMarginStart(int start) { leftMargin = marginLeft = start; }
        public void setMarginEnd(int end) { rightMargin = marginRight = end; }
        public int getMarginStart() { return leftMargin; }
        public int getMarginEnd() { return rightMargin; }
    }

    public ViewGroup(Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public ViewGroup(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }

    public void addView(View child, int index) {
        if (child == null) return;
        if (child.getLayoutParams() == null) child.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        child.setParentInternal(this);
        if (index < 0 || index >= children.size()) children.add(child); else children.add(index, child);
        requestLayout();
    }
    public void addView(View child, LayoutParams params) {
        if (child == null) return;
        if (params != null) child.setLayoutParams(params);
        child.setParentInternal(this);
        addView(child);
    }
    public void addView(View child, int index, LayoutParams params) {
        if (child == null) return;
        if (params != null) child.setLayoutParams(params);
        addView(child, index);
    }
    public void addView(View child, int width, int height) {
        addView(child, new LayoutParams(width, height));
    }
    public void removeView(View view) {
        if (children.remove(view)) {
            if (view != null) view.setParentInternal(null);
            requestLayout();
        }
    }
    public void removeViewAt(int index) {
        if (index >= 0 && index < children.size()) {
            View v = children.remove(index);
            if (v != null) v.setParentInternal(null);
            requestLayout();
        }
    }
    public int indexOfChild(View child) { return children.indexOf(child); }
    public void setClipChildren(boolean clipChildren) {}
    public void setClipToPadding(boolean clipToPadding) {}

    public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {}
    public boolean onInterceptTouchEvent(MotionEvent ev) { return false; }

    public static final int FOCUS_BLOCK_DESCENDANTS = 0x60000;
    private int descendantFocusability = 0;
    public int getDescendantFocusability() { return descendantFocusability; }
    public void setDescendantFocusability(int focusability) { this.descendantFocusability = focusability; }

    public void removeAllViewsInLayout() { removeAllViews(); }
}
