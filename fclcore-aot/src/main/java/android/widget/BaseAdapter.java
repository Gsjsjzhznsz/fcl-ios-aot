package android.widget;
import android.view.View;
import android.view.ViewGroup;
public abstract class BaseAdapter implements ListAdapter, SpinnerAdapter {
    private Runnable observer;
    public void setDataSetObserver(Runnable r) { this.observer = r; }
    public void notifyDataSetChanged() { if (observer != null) observer.run(); }
    public void notifyDataSetInvalidated() { notifyDataSetChanged(); }
    @Override public boolean areAllItemsEnabled() { return true; }
    @Override public boolean isEnabled(int position) { return true; }
    @Override public boolean isEmpty() { return getCount() == 0; }
    @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return getView(position, convertView, parent);
    }
}
