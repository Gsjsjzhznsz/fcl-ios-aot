package android.widget;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
public class PopupWindow {
    public interface OnDismissListener { void onDismiss(); }
    private View contentView;
    private boolean showing = false;
    private OnDismissListener dismissListener;
    public PopupWindow() {}
    public PopupWindow(Context context) {}
    public PopupWindow(View contentView) { this.contentView = contentView; }
    public PopupWindow(View contentView, int width, int height) { this.contentView = contentView; }
    public PopupWindow(View contentView, int width, int height, boolean focusable) { this.contentView = contentView; }
    public void setContentView(View v) { this.contentView = v; }
    public View getContentView() { return contentView; }
    public void setWidth(int width) {}
    public void setHeight(int height) {}
    public void setFocusable(boolean focusable) {}
    public void setOutsideTouchable(boolean touchable) { this.outsideTouchable = touchable; }
    public void setTouchable(boolean touchable) {}
    public void setBackgroundDrawable(Drawable background) {}
    public void setElevation(float elevation) {}
    public void setAnimationStyle(int style) {}
    public void setOnDismissListener(OnDismissListener l) { this.dismissListener = l; }
    public boolean isShowing() { return showing; }
    public void showAsDropDown(View anchor) { showing = true; }
    public void showAsDropDown(View anchor, int xoff, int yoff) { showing = true; }
    public void showAsDropDown(View anchor, int xoff, int yoff, int gravity) { showing = true; }
    public void showAtLocation(View parent, int gravity, int x, int y) { showing = true; }
    public void dismiss() { showing = false; if (dismissListener != null) dismissListener.onDismiss(); }


    private boolean outsideTouchable = false;
    public boolean isOutsideTouchable() { return outsideTouchable; }

}
