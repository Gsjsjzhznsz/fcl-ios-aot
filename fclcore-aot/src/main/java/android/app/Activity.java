package android.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewRootImpl;

public class Activity extends Context {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private View contentView;

    public void setContentView(int layoutResID) {
        setContentView(LayoutInflater.from(this).inflate(layoutResID, null, false));
    }

    public void setContentView(View view) {
        this.contentView = view;
        ViewRootImpl.getInstance().setView(view);
    }

    public <T extends View> T findViewById(int id) {
        if (contentView == null) return null;
        return contentView.findViewById(id);
    }

    public void runOnUiThread(Runnable action) {
        if (action != null) mainHandler.post(action);
    }

    public void finish() {}
}
