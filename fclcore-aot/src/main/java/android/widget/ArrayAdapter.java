package android.widget;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.*;

public class ArrayAdapter<T> extends BaseAdapter {
    private final Context context;
    private final List<T> items;
    public ArrayAdapter(Context context, int resource) { this(context, resource, new ArrayList<>()); }
    public ArrayAdapter(Context context, int resource, T[] objects) { this(context, resource, new ArrayList<>(Arrays.asList(objects))); }
    public ArrayAdapter(Context context, int resource, List<T> objects) { this.context = context; this.items = new ArrayList<>(objects); }
    public Context getContext() { return context; }
    public void add(T obj) { items.add(obj); notifyDataSetChanged(); }
    public void addAll(Collection<? extends T> col) { items.addAll(col); notifyDataSetChanged(); }
    public void clear() { items.clear(); notifyDataSetChanged(); }
    public void setDropDownViewResource(int resource) {}
    @Override public int getCount() { return items.size(); }
    @Override public T getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return position; }
    @Override public View getView(int position, View convertView, ViewGroup parent) {
        TextView tv = convertView instanceof TextView ? (TextView) convertView : new TextView(context);
        T item = items.get(position);
        tv.setText(item != null ? item.toString() : "");
        return tv;
    }
}
