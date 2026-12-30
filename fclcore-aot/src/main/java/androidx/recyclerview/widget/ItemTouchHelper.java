package androidx.recyclerview.widget;
public class ItemTouchHelper {
    public static final int UP = 1, DOWN = 2, LEFT = 4, RIGHT = 8, START = 16, END = 32;
    public static final int ACTION_STATE_IDLE = 0, ACTION_STATE_SWIPE = 1, ACTION_STATE_DRAG = 2;
    public static abstract class Callback {
        public static int makeMovementFlags(int dragFlags, int swipeFlags) { return dragFlags | swipeFlags; }
        public abstract int getMovementFlags(RecyclerView rv, RecyclerView.ViewHolder vh);
        public abstract boolean onMove(RecyclerView rv, RecyclerView.ViewHolder vh, RecyclerView.ViewHolder target);
        public abstract void onSwiped(RecyclerView.ViewHolder vh, int direction);
        public boolean isLongPressDragEnabled() { return true; }
        public boolean isItemViewSwipeEnabled() { return true; }
        public void onSelectedChanged(RecyclerView.ViewHolder vh, int actionState) {}
        public void clearView(RecyclerView rv, RecyclerView.ViewHolder vh) {}
    }
    public static abstract class SimpleCallback extends Callback {
        private final int dragDirs, swipeDirs;
        public SimpleCallback(int dragDirs, int swipeDirs) { this.dragDirs = dragDirs; this.swipeDirs = swipeDirs; }
        @Override public int getMovementFlags(RecyclerView rv, RecyclerView.ViewHolder vh) { return makeMovementFlags(dragDirs, swipeDirs); }
    }
    public ItemTouchHelper(Callback callback) {}
    public void attachToRecyclerView(RecyclerView rv) {}
    public void startDrag(RecyclerView.ViewHolder vh) {}
}
