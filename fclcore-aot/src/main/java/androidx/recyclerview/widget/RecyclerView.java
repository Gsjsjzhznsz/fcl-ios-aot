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
                a.onBindViewHolder(vh, i);
                if (vh != null && vh.itemView != null) {
                    addListItem(vh.itemView);
                }
            }
        } finally {
            ViewRootImpl.endBatch(true);
        }
    }

    public static abstract class LayoutManager {}

    public static abstract class ViewHolder {
        public final View itemView;
        public ViewHolder(View itemView) {
            this.itemView = itemView;
        }
    }

    public static abstract class Adapter<VH extends ViewHolder> {
        RecyclerView attachedRecyclerView;

        public abstract VH onCreateViewHolder(ViewGroup parent, int viewType);
        public abstract void onBindViewHolder(VH holder, int position);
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
    }
}
