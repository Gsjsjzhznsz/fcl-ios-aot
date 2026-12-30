package androidx.recyclerview.widget;
import java.util.*;
public abstract class ListAdapter<T, VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH> {
    private List<T> currentList = Collections.emptyList();
    protected ListAdapter(DiffUtil.ItemCallback<T> diffCallback) {}
    public void submitList(List<T> list) {
        this.currentList = list != null ? new ArrayList<>(list) : Collections.emptyList();
        notifyDataSetChanged();
    }
    public void submitList(List<T> list, Runnable commitCallback) {
        submitList(list);
        if (commitCallback != null) commitCallback.run();
    }
    public List<T> getCurrentList() { return currentList; }
    protected T getItem(int position) { return currentList.get(position); }
    @Override public int getItemCount() { return currentList.size(); }
}
