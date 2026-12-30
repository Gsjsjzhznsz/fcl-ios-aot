package android.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

public class Dialog {
    protected final Context context;
    protected View contentView;
    protected boolean cancelable = true;
    protected boolean showing = false;

    public Dialog(Context context) {
        this.context = context;
    }

    public Dialog(Context context, int themeResId) {
        this.context = context;
    }

    public Context getContext() { return context; }
    public void setCancelable(boolean flag) { this.cancelable = flag; }
    public void setCanceledOnTouchOutside(boolean cancel) { this.cancelable = cancel; }
    public boolean isShowing() { return showing; }

    public void setContentView(int layoutResID) {
        this.contentView = LayoutInflater.from(context).inflate(layoutResID, null, false);
    }

    public void setContentView(View view) {
        this.contentView = view;
    }

    public <T extends View> T findViewById(int id) {
        return contentView != null ? contentView.findViewById(id) : null;
    }

    public void show() { showing = true; }
    public void dismiss() { showing = false; }
    public void cancel() { dismiss(); }
}
