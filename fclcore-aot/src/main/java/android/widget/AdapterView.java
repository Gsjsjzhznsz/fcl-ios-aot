package android.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public abstract class AdapterView<T extends Adapter> extends ViewGroup {
    public static final int INVALID_POSITION = -1;
    public interface OnItemClickListener {
        void onItemClick(AdapterView<?> parent, View view, int position, long id);
    }
    public interface OnItemLongClickListener {
        boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id);
    }
    public interface OnItemSelectedListener {
        void onItemSelected(AdapterView<?> parent, View view, int position, long id);
        void onNothingSelected(AdapterView<?> parent);
    }
    protected OnItemClickListener onItemClickListener;
    protected OnItemLongClickListener onItemLongClickListener;
    protected OnItemSelectedListener onItemSelectedListener;
    protected int selectedPosition = 0;

    public AdapterView(Context context) { super(context); }
    public AdapterView(Context context, AttributeSet attrs) { super(context, attrs); }
    public abstract T getAdapter();
    public abstract void setAdapter(T adapter);
    public void setOnItemClickListener(OnItemClickListener l) { this.onItemClickListener = l; }
    public void setOnItemLongClickListener(OnItemLongClickListener l) { this.onItemLongClickListener = l; }
    public void setOnItemSelectedListener(OnItemSelectedListener l) { this.onItemSelectedListener = l; }
    public OnItemSelectedListener getOnItemSelectedListener() { return onItemSelectedListener; }
    public int getSelectedItemPosition() { return selectedPosition; }
    public Object getSelectedItem() {
        T a = getAdapter();
        return (a != null && selectedPosition >= 0 && selectedPosition < a.getCount()) ? a.getItem(selectedPosition) : null;
    }
    public void setSelection(int position) {
        this.selectedPosition = position;
        if (onItemSelectedListener != null) onItemSelectedListener.onItemSelected(this, null, position, position);
    }
}
