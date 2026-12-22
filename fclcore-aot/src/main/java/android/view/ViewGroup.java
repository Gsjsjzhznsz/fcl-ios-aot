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

        // ConstraintLayout attributes
        public float widthPercent = -1f;
        public float heightPercent = -1f;
        public float horizontalBias = 0.5f;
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
            if (child.getVisibility() != VISIBLE) continue;
            canvas.save();
            canvas.translate(child.getLeft(), child.getTop());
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
}
