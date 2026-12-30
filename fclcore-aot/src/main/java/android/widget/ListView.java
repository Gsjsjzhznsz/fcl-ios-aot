package android.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

public class ListView extends ScrollView {
    private ListAdapter adapter;
    private AdapterView.OnItemClickListener itemClickListener;
    private final LinearLayout container;

    public ListView(Context context) { this(context, null); }
    public ListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        
        container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        addView(container);
    }

    public ListAdapter getAdapter() { return adapter; }
    public void setAdapter(ListAdapter adapter) {
        this.adapter = adapter;
        if (adapter instanceof BaseAdapter) {
            ((BaseAdapter) adapter).setDataSetObserver(this::rebuild);
        }
        rebuild();
    }
    public void setOnItemClickListener(AdapterView.OnItemClickListener l) { this.itemClickListener = l; }
    public void setDivider(android.graphics.drawable.Drawable d) {}
    public void setDividerHeight(int height) {}
    public void setSelection(int pos) {}
    public void addHeaderView(View v) { container.addView(v, 0); }
    public void addFooterView(View v) { container.addView(v); }

    private void rebuild() {
        container.removeAllViews();
        if (adapter == null) return;
        int n = Math.min(adapter.getCount(), 200);
        for (int i = 0; i < n; i++) {
            final int pos = i;
            View v = adapter.getView(i, null, container);
            if (v != null) {
                if (itemClickListener != null) {
                    v.setOnClickListener(clicked -> itemClickListener.onItemClick(null, clicked, pos, adapter.getItemId(pos)));
                }
                container.addView(v);
            }
        }
        requestLayout();
        invalidate();
    }


    public int getDividerHeight() { return 0; }

}
