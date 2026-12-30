package androidx.recyclerview.widget;
import android.content.Context;
public class LinearLayoutManager extends RecyclerView.LayoutManager {
    public static final int HORIZONTAL = 0, VERTICAL = 1;
    private int orientation = VERTICAL;
    public LinearLayoutManager(Context context) {}
    public LinearLayoutManager(Context context, int orientation, boolean reverseLayout) { this.orientation = orientation; }
    public int getOrientation() { return orientation; }
    public void setOrientation(int o) { this.orientation = o; }
    public void setReverseLayout(boolean r) {}
    public void setStackFromEnd(boolean s) {}
    public int findFirstVisibleItemPosition() { return 0; }
    public int findLastVisibleItemPosition() { return 0; }
    public void scrollToPositionWithOffset(int pos, int offset) {}


    public int findFirstCompletelyVisibleItemPosition() { return 0; }
    public int findLastCompletelyVisibleItemPosition() { return 0; }

}
