package androidx.viewpager2.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ViewPager2 extends ViewGroup {
    public static final int ORIENTATION_HORIZONTAL = 0;
    public static final int ORIENTATION_VERTICAL = 1;
    public static final int OFFSCREEN_PAGE_LIMIT_DEFAULT = -1;
    public static final int SCROLL_STATE_IDLE = 0;
    public static final int SCROLL_STATE_DRAGGING = 1;
    public static final int SCROLL_STATE_SETTLING = 2;

    public static abstract class OnPageChangeCallback {
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}
        public void onPageSelected(int position) {}
        public void onPageScrollStateChanged(int state) {}
    }

    public interface PageTransformer {
        void transformPage(@NonNull View page, float position);
    }

    private RecyclerView.Adapter adapter;
    private int currentItem = 0;
    private int orientation = ORIENTATION_HORIZONTAL;
    private int offscreenPageLimit = OFFSCREEN_PAGE_LIMIT_DEFAULT;
    private boolean userInputEnabled = true;
    private final List<OnPageChangeCallback> callbacks = new ArrayList<>();
    private final RecyclerView internalRecyclerView;
    private RecyclerView.ViewHolder currentHolder;
    private View currentPageView;

    public ViewPager2(Context context) { this(context, null); }
    public ViewPager2(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.internalRecyclerView = new RecyclerView(context);
        super.addView(this.internalRecyclerView);
    }

    public void setAdapter(@Nullable RecyclerView.Adapter adapter) {
        this.adapter = adapter;
        if (adapter != null && adapter.getItemCount() > 0) {
            currentItem = Math.min(Math.max(0, currentItem), adapter.getItemCount() - 1);
            mountPage(currentItem);
        } else {
            currentPageView = null;
            currentHolder = null;
            requestLayout();
            invalidate();
        }
    }

    public RecyclerView.Adapter getAdapter() { return adapter; }

    public int getCurrentItem() { return currentItem; }

    public void setCurrentItem(int item) { setCurrentItem(item, true); }

    @SuppressWarnings("unchecked")
    public void setCurrentItem(int item, boolean smoothScroll) {
        if (adapter == null || item < 0 || item >= adapter.getItemCount()) return;
        this.currentItem = item;
        mountPage(item);
        for (OnPageChangeCallback cb : new ArrayList<>(callbacks)) {
            cb.onPageSelected(item);
        }
    }

    @SuppressWarnings("unchecked")
    private void mountPage(int position) {
        if (adapter == null || position < 0 || position >= adapter.getItemCount()) return;
        if (currentPageView != null) {
            currentPageView.setParentInternal(null);
            currentPageView = null;
        }
        int viewType = adapter.getItemViewType(position);
        RecyclerView.ViewHolder vh = adapter.onCreateViewHolder(this, viewType);
        adapter.onBindViewHolder(vh, position);
        currentHolder = vh;
        if (vh != null && vh.itemView != null) {
            vh.itemView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            vh.itemView.setParentInternal(this);
            currentPageView = vh.itemView;
        }
        requestLayout();
        invalidate();
    }

    public void setOrientation(int orientation) { this.orientation = orientation; }
    public int getOrientation() { return orientation; }
    public void setOffscreenPageLimit(int limit) { this.offscreenPageLimit = limit; }
    public int getOffscreenPageLimit() { return offscreenPageLimit; }
    public void setUserInputEnabled(boolean enabled) { this.userInputEnabled = enabled; }
    public boolean isUserInputEnabled() { return userInputEnabled; }
    public void setPageTransformer(@Nullable PageTransformer transformer) {}

    public void registerOnPageChangeCallback(@NonNull OnPageChangeCallback callback) {
        if (!callbacks.contains(callback)) {
            callbacks.add(callback);
            if (adapter != null && adapter.getItemCount() > 0) {
                callback.onPageSelected(currentItem);
            }
        }
    }

    public void unregisterOnPageChangeCallback(@NonNull OnPageChangeCallback callback) {
        callbacks.remove(callback);
    }

    @Override
    public View getChildAt(int index) {
        if (index == 0) return internalRecyclerView;
        return super.getChildAt(index);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = MeasureSpec.getSize(heightMeasureSpec);
        if (currentPageView != null && currentPageView.getVisibility() != GONE) {
            currentPageView.measure(
                MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int w = r - l;
        int h = b - t;
        if (currentPageView != null && currentPageView.getVisibility() != GONE) {
            currentPageView.layout(0, 0, w, h);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (currentPageView != null && currentPageView.getVisibility() == VISIBLE && currentPageView.getAlpha() > 0.01f) {
            canvas.save();
            canvas.translate(currentPageView.getLeft() + currentPageView.getTranslationX(),
                             currentPageView.getTop() + currentPageView.getTranslationY());
            canvas.clipRect(0, 0, currentPageView.getWidth(), currentPageView.getHeight());
            currentPageView.draw(canvas);
            canvas.restore();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (visibility != VISIBLE) return false;
        if (currentPageView != null && currentPageView.getVisibility() == VISIBLE) {
            MotionEvent local = event.copyOffset(-currentPageView.getLeft(), -currentPageView.getTop());
            if (currentPageView.dispatchTouchEvent(local)) return true;
        }
        return onTouchEvent(event);
    }

    @Override
    public View findViewByStringId(String targetId) {
        View self = super.findViewByStringId(targetId);
        if (self != null) return self;
        if (currentPageView != null) {
            return currentPageView.findViewByStringId(targetId);
        }
        return null;
    }
}
