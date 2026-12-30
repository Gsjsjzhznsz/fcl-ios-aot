package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

/**
 * Native vertical ScrollView / RecyclerView / ListView container with touch scrolling and clipping.
 */
public class ScrollView extends ViewGroup {
    private float scrollY = 0f;
    private int contentHeight = 0;
    private boolean dragging = false;
    private float downY = 0f;
    private float lastY = 0f;
    private float downX = 0f;
    private final LinearLayout innerList;
    private final boolean listMode;

    public ScrollView(Context context) {
        this(context, false);
    }

    public ScrollView(Context context, boolean listMode) {
        super(context);
        this.listMode = listMode;
        if (listMode) {
            innerList = new LinearLayout(context);
            innerList.setOrientation(LinearLayout.VERTICAL);
            innerList.setSpacing(8);
            innerList.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            super.addView(innerList);
        } else {
            innerList = null;
        }
    }

    public LinearLayout getListContainer() {
        return innerList;
    }

    public void addListItem(View item) {
        if (innerList != null) {
            innerList.addView(item);
        } else {
            super.addView(item);
        }
        requestLayout();
    }

    public void clearListItems() {
        scrollY = 0f;
        if (innerList != null) {
            innerList.removeAllViews();
        } else {
            super.removeAllViews();
        }
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        int innerW = Math.max(0, w - paddingLeft - paddingRight);

        contentHeight = 0;
        for (View c : children) {
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = c.getLayoutParams();
            int cwSpec = MeasureSpec.makeMeasureSpec(Math.max(0, innerW - lp.marginLeft - lp.marginRight), MeasureSpec.EXACTLY);
            int chSpec = MeasureSpec.makeMeasureSpec(100000, MeasureSpec.AT_MOST);
            c.measure(cwSpec, chSpec);
            contentHeight += c.getMeasuredHeight() + lp.marginTop + lp.marginBottom;
        }
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
        clampScroll();
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int y = paddingTop;
        for (View c : children) {
            if (c.getVisibility() == GONE) continue;
            LayoutParams lp = c.getLayoutParams();
            int cl = paddingLeft + lp.marginLeft;
            int ct = y + lp.marginTop;
            c.layout(cl, ct, cl + c.getMeasuredWidth(), ct + c.getMeasuredHeight());
            y = ct + c.getMeasuredHeight() + lp.marginBottom;
        }
        clampScroll();
    }

    private void clampScroll() {
        int viewH = Math.max(0, getHeight() - paddingTop - paddingBottom);
        float maxScroll = Math.max(0, contentHeight - viewH);
        if (scrollY < 0f) scrollY = 0f;
        if (scrollY > maxScroll) scrollY = maxScroll;
    }

    @Override
    public void draw(Canvas canvas) {
        if (visibility != VISIBLE) return;
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (backgroundDrawableName != null) {
            canvas.drawDrawable(backgroundDrawableName, 0, 0, w, h, Canvas.SCALE_CENTER_CROP, 0);
        }
        if (backgroundColor != 0) {
            canvas.drawRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, backgroundColor);
        }
        if (borderColor != 0 && borderWidth > 0) {
            canvas.strokeRoundRect(0, 0, w, h, backgroundCornerRadius, backgroundCornerRadius, borderColor, borderWidth);
        }

        canvas.save();
        canvas.clipRect(0, 0, w, h);
        canvas.translate(0, -scrollY);
        for (View c : children) {
            if (c.getVisibility() != VISIBLE) continue;
            canvas.save();
            canvas.translate(c.getLeft(), c.getTop());
            c.draw(canvas);
            canvas.restore();
        }
        canvas.restore();

        // Subtle scrollbar thumb when scrollable
        int viewH = Math.max(1, h - paddingTop - paddingBottom);
        if (contentHeight > viewH + 4) {
            float ratio = (float) viewH / (float) contentHeight;
            float thumbH = Math.max(24f, viewH * ratio);
            float maxScroll = Math.max(1f, contentHeight - viewH);
            float thumbY = paddingTop + (scrollY / maxScroll) * (viewH - thumbH);
            canvas.drawRoundRect(w - 5f, thumbY, w - 1.5f, thumbY + thumbH, 2f, 2f, 0x554E5B73);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (visibility != VISIBLE) return false;
        int action = event.getAction();
        float x = event.getX();
        float y = event.getY();

        if (action == MotionEvent.ACTION_DOWN) {
            downX = x;
            downY = y;
            lastY = y;
            dragging = false;
            MotionEvent shifted = new MotionEvent(action, x, y + scrollY);
            dispatchToChildren(shifted);
            return true;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float dy = y - lastY;
            if (!dragging && Math.abs(y - downY) > 8f) {
                dragging = true;
                MotionEvent cancel = new MotionEvent(MotionEvent.ACTION_CANCEL, x, y + scrollY);
                dispatchToChildren(cancel);
            }
            if (dragging) {
                scrollY -= dy;
                clampScroll();
                lastY = y;
                invalidate();
                return true;
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (dragging) {
                dragging = false;
                return true;
            }
            MotionEvent shifted = new MotionEvent(action, x, y + scrollY);
            return dispatchToChildren(shifted);
        }
        return false;
    }

    private boolean dispatchToChildren(MotionEvent shifted) {
        for (int i = children.size() - 1; i >= 0; i--) {
            View c = children.get(i);
            if (c.getVisibility() != VISIBLE) continue;
            float cx = shifted.getX() - c.getLeft();
            float cy = shifted.getY() - c.getTop();
            if (cx >= 0 && cx <= c.getWidth() && cy >= 0 && cy <= c.getHeight()) {
                MotionEvent childEv = new MotionEvent(shifted.getAction(), cx, cy);
                if (c.dispatchTouchEvent(childEv)) return true;
            }
        }
        return false;
    }


    public ScrollView(Context context, android.util.AttributeSet attrs) { this(context); }
    public ScrollView(Context context, android.util.AttributeSet attrs, int defStyleAttr) { this(context); }
    public void setFillViewport(boolean fillViewport) {}
    public void fullScroll(int direction) {}
    public void smoothScrollTo(int x, int y) { scrollTo(x, y); }
    public void scrollTo(int x, int y) {}

}
