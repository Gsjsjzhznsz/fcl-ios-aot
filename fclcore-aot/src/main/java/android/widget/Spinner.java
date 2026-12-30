package android.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

public class Spinner extends AdapterView<SpinnerAdapter> {
    private SpinnerAdapter adapter;
    public Spinner(Context context) { super(context); }
    public Spinner(Context context, AttributeSet attrs) { super(context, attrs); }
    public Spinner(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    @Override public SpinnerAdapter getAdapter() { return adapter; }
    @Override public void setAdapter(SpinnerAdapter adapter) { this.adapter = adapter; invalidate(); }
    public void setSelection(int position, boolean animate) { setSelection(position); }
    public void setPopupBackgroundDrawable(android.graphics.drawable.Drawable d) {}
    @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), Math.max(44, MeasureSpec.getSize(h))); }
    @Override protected void onLayout(boolean c, int l, int t, int r, int b) {}
}
