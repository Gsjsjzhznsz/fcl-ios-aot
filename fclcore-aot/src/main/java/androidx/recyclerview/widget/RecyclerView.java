package androidx.recyclerview.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewRootImpl;
import android.widget.ScrollView;

public class RecyclerView extends ScrollView {
    private Adapter<?> adapter;
    private LayoutManager layoutManager;

    public RecyclerView(Context context) {
        super(context, true);
    }

    public void setLayoutManager(LayoutManager lm) {
        this.layoutManager = lm;
    }

    public LayoutManager getLayoutManager() {
        return layoutManager;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setAdapter(Adapter adapter) {
        if (this.adapter != null) this.adapter.attachedRecyclerView = null;
        this.adapter = adapter;
        if (adapter != null) {
            adapter.attachedRecyclerView = this;
            rebuildItems();
        } else {
            clearListItems();
        }
    }

    public Adapter<?> getAdapter() {
        return adapter;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    void rebuildItems() {
        Adapter a = this.adapter;
        if (a == null) return;
        ViewRootImpl.beginBatch();
        try {
            clearListItems();
            int count = a.getItemCount();
            for (int i = 0; i < count; i++) {
                int viewType = a.getItemViewType(i);
                ViewHolder vh = a.onCreateViewHolder(this, viewType);
                if (vh != null) vh.bindingPosition = i;
                a.onBindViewHolder(vh, i);
                if (vh != null && vh.itemView != null) {
                    addListItem(vh.itemView);
                }
            }
        } finally {
            ViewRootImpl.endBatch(true);
        }
    }

    public static abstract class LayoutManager {
        public View findViewByPosition(int position) { return null; }
        public int getChildCount() { return 0; }
        public View getChildAt(int index) { return null; }
        public int getItemCount() { return 0; }
    }

    public static abstract class ViewHolder {
        public final View itemView;
        int bindingPosition = -1;
        public ViewHolder(View itemView) {
            this.itemView = itemView;
        }
        public int getAdapterPosition() { return bindingPosition; }
        public int getBindingAdapterPosition() { return bindingPosition; }
        public int getAbsoluteAdapterPosition() { return bindingPosition; }
        public int getLayoutPosition() { return bindingPosition; }
    }

    public static abstract class Adapter<VH extends ViewHolder> {
        RecyclerView attachedRecyclerView;

        public abstract VH onCreateViewHolder(ViewGroup parent, int viewType);
        public abstract void onBindViewHolder(VH holder, int position);
        public void onBindViewHolder(VH holder, int position, java.util.List<Object> payloads) { onBindViewHolder(holder, position); }
        public void onViewAttachedToWindow(VH holder) {}
        public void onViewDetachedFromWindow(VH holder) {}
        public abstract int getItemCount();
        public int getItemViewType(int position) { return 0; }

        public final void notifyDataSetChanged() {
            if (attachedRecyclerView != null) {
                attachedRecyclerView.rebuildItems();
            }
        }

        public final void notifyItemChanged(int position) { notifyDataSetChanged(); }
        public final void notifyItemInserted(int position) { notifyDataSetChanged(); }
        public final void notifyItemRemoved(int position) { notifyDataSetChanged(); }
        public final void notifyItemChanged(int position, Object payload) { notifyDataSetChanged(); }
        public final void notifyItemRangeChanged(int start, int count) { notifyDataSetChanged(); }
        public final void notifyItemRangeChanged(int start, int count, Object payload) { notifyDataSetChanged(); }
        public final void notifyItemRangeInserted(int start, int count) { notifyDataSetChanged(); }
        public final void notifyItemRangeRemoved(int start, int count) { notifyDataSetChanged(); }
        public final void notifyItemMoved(int from, int to) { notifyDataSetChanged(); }
        public void setHasStableIds(boolean hasStableIds) {}
        public long getItemId(int position) { return position; }
        public void onViewRecycled(VH holder) {}
        public void onAttachedToRecyclerView(RecyclerView rv) {}
        public void onDetachedFromRecyclerView(RecyclerView rv) {}
    }


    public static final int NO_POSITION = -1;
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;
    public static final int SCROLL_STATE_IDLE = 0;

    public RecyclerView(Context context, android.util.AttributeSet attrs) { super(context, true); }
    public RecyclerView(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, true); }

    public static abstract class ItemDecoration {
        public void getItemOffsets(android.graphics.Rect outRect, View view, RecyclerView parent, State state) {}
        public void onDraw(android.graphics.Canvas c, RecyclerView parent, State state) {}
    }
    public static abstract class ItemAnimator {}
    public static class State { public int getItemCount() { return 0; } }
    public static abstract class OnScrollListener {
        public void onScrollStateChanged(RecyclerView rv, int newState) {}
        public void onScrolled(RecyclerView rv, int dx, int dy) {}
    }
    public interface OnItemTouchListener {
        boolean onInterceptTouchEvent(RecyclerView rv, android.view.MotionEvent e);
        void onTouchEvent(RecyclerView rv, android.view.MotionEvent e);
        void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept);
    }

    public void addItemDecoration(ItemDecoration decor) {}
    public void removeItemDecoration(ItemDecoration decor) {}
    public void setItemAnimator(ItemAnimator animator) {}
    public void addOnScrollListener(OnScrollListener l) {}
    public void removeOnScrollListener(OnScrollListener l) {}
    public void addOnItemTouchListener(OnItemTouchListener l) {}
    public void removeOnItemTouchListener(OnItemTouchListener l) {}
    public void setHasFixedSize(boolean hasFixedSize) {}
    public void scrollToPosition(int position) {}
    public void smoothScrollToPosition(int position) {}
    public ViewHolder findViewHolderForAdapterPosition(int pos) { return null; }



    private ItemAnimator itemAnimator;
    public ItemAnimator getItemAnimator() { return itemAnimator; }



    public ViewHolder getChildViewHolder(View child) { return null; }
    public void onScrolled(int dx, int dy) {}



    public static class SimpleOnItemTouchListener implements OnItemTouchListener {
        @Override public boolean onInterceptTouchEvent(RecyclerView rv, android.view.MotionEvent e) { return false; }
        @Override public void onTouchEvent(RecyclerView rv, android.view.MotionEvent e) {}
        @Override public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {}
    }
    public int getChildAdapterPosition(View child) { return 0; }

}
