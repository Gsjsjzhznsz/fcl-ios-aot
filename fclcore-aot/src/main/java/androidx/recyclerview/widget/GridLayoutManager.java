package androidx.recyclerview.widget;
import android.content.Context;
public class GridLayoutManager extends LinearLayoutManager {
    public GridLayoutManager(Context context, int spanCount) { super(context); }
    public GridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) { super(context, orientation, reverseLayout); }
}
