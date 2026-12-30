package androidx.recyclerview.widget;
public class DiffUtil {
    public static abstract class ItemCallback<T> {
        public abstract boolean areItemsTheSame(T oldItem, T newItem);
        public abstract boolean areContentsTheSame(T oldItem, T newItem);
        public Object getChangePayload(T oldItem, T newItem) { return null; }
    }
    public static abstract class Callback {
        public abstract int getOldListSize();
        public abstract int getNewListSize();
        public abstract boolean areItemsTheSame(int oldPos, int newPos);
        public abstract boolean areContentsTheSame(int oldPos, int newPos);
        public Object getChangePayload(int oldPos, int newPos) { return null; }
    }
    public static class DiffResult {
        public void dispatchUpdatesTo(RecyclerView.Adapter<?> adapter) { adapter.notifyDataSetChanged(); }
    }
    public static DiffResult calculateDiff(Callback cb) { return new DiffResult(); }
    public static DiffResult calculateDiff(Callback cb, boolean detectMoves) { return new DiffResult(); }
}
