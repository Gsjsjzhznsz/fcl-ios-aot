package android.widget;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
public class ListPopupWindow {
    public static final int WRAP_CONTENT = -2, MATCH_PARENT = -1;
    public ListPopupWindow(Context context) {}
    public void setAdapter(ListAdapter adapter) {}
    public void setAnchorView(View anchor) {}
    public void setWidth(int width) {}
    public void setHeight(int height) {}
    public void setModal(boolean modal) { this.modal = modal; }
    public void setBackgroundDrawable(Drawable d) {}
    public void setVerticalOffset(int offset) {}
    public void setHorizontalOffset(int offset) {}
    public void setOnItemClickListener(AdapterView.OnItemClickListener l) {}
    public void setOnDismissListener(PopupWindow.OnDismissListener l) {}
    public void show() {}
    public void dismiss() {}
    public boolean isShowing() { return false; }
    public ListView getListView() { return null; }


    private boolean modal = false;
    public boolean isModal() { return modal; }
    public void setAnimationStyle(int style) {}

}
