package android.app;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewRootImpl;
import android.view.Window;

public class Dialog implements DialogInterface, androidx.lifecycle.LifecycleOwner {
    private final androidx.lifecycle.LifecycleRegistry mLifecycle = new androidx.lifecycle.LifecycleRegistry(this);
    private final Window dialogWindow = new Window(null);
    protected final Context context;
    protected View contentView;
    protected boolean cancelable = true;
    protected boolean showing = false;
    private DialogInterface.OnDismissListener dismissListener;
    private DialogInterface.OnCancelListener cancelListener;
    private DialogInterface.OnKeyListener keyListener;

    public Dialog(Context context) {
        this.context = context;
    }

    public Dialog(Context context, int themeResId) {
        this.context = context;
    }

    @Override
    public androidx.lifecycle.Lifecycle getLifecycle() {
        return mLifecycle;
    }

    public Context getContext() {
        return context;
    }

    public Window getWindow() {
        return dialogWindow;
    }

    public LayoutInflater getLayoutInflater() {
        return LayoutInflater.from(context);
    }

    public void setCancelable(boolean flag) {
        this.cancelable = flag;
    }

    public void setCanceledOnTouchOutside(boolean cancel) {
        this.cancelable = cancel;
    }

    public boolean isShowing() {
        return showing;
    }

    public void setContentView(int layoutResID) {
        this.contentView = LayoutInflater.from(context).inflate(layoutResID, null, false);
    }

    public void setContentView(View view) {
        this.contentView = view;
    }

    public <T extends View> T findViewById(int id) {
        return contentView != null ? contentView.findViewById(id) : null;
    }

    public void setTitle(CharSequence title) {}
    public void setTitle(int titleId) {}

    public void setOnDismissListener(DialogInterface.OnDismissListener l) {
        this.dismissListener = l;
    }

    public void setOnCancelListener(DialogInterface.OnCancelListener l) {
        this.cancelListener = l;
    }

    public void setOnKeyListener(DialogInterface.OnKeyListener l) {
        this.keyListener = l;
    }

    public void create() {}
    protected void onCreate(Bundle savedInstanceState) {}
    protected void onStart() {}
    protected void onStop() {}

    public void show() {
        if (!showing) {
            onCreate(null);
            onStart();
        }
        showing = true;
        if (contentView != null) {
            ViewRootImpl.getInstance().pushOverlay(contentView, cancelable ? this::cancel : null);
        }
    }

    @Override
    public void dismiss() {
        if (showing) {
            showing = false;
            if (contentView != null) {
                ViewRootImpl.getInstance().popOverlay(contentView);
            }
            onStop();
            if (dismissListener != null) {
                dismissListener.onDismiss(this);
            }
        }
    }

    @Override
    public void cancel() {
        if (cancelListener != null) {
            cancelListener.onCancel(this);
        }
        dismiss();
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return false;
    }

    public void onWindowFocusChanged(boolean hasFocus) {}

    public void onBackPressed() {
        if (cancelable) cancel();
    }
}
