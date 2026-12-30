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


    public static final int RESULT_OK = -1, RESULT_CANCELED = 0;
    private final android.view.Window window = new android.view.Window(null);
    private android.content.Intent intent = new android.content.Intent();

    public android.view.Window getWindow() { return window; }
    public android.view.LayoutInflater getLayoutInflater() { return android.view.LayoutInflater.from(this); }
    public android.content.Intent getIntent() { return intent; }
    public void setIntent(android.content.Intent i) { this.intent = i; }
    public void setResult(int resultCode) {}
    public void setResult(int resultCode, android.content.Intent data) {}
    public android.view.WindowManager getWindowManager() { return () -> new android.view.Display(); }
    protected void onCreate(android.os.Bundle savedInstanceState) {}
    protected void onStart() {}
    protected void onResume() {}
    protected void onPause() {}
    protected void onStop() {}
    protected void onDestroy() {}
    public void onBackPressed() {}
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {}
    public void onWindowFocusChanged(boolean hasFocus) {}
    public void setRequestedOrientation(int requestedOrientation) {}
    public boolean isFinishing() { return false; }
    public boolean isDestroyed() { return false; }
    public Application getApplication() { return new Application(); }
    public void overridePendingTransition(int enterAnim, int exitAnim) {}
    public void recreate() {}
    public android.view.View getCurrentFocus() { return null; }
    public void startActivityForResult(android.content.Intent intent, int requestCode) {}
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {}
    protected void attachBaseContext(android.content.Context newBase) {}



    public void finishAffinity() { finish(); }
    protected void onNewIntent(android.content.Intent intent) {}
    public boolean onKeyDown(int keyCode, android.view.KeyEvent event) { return false; }
    public boolean onKeyUp(int keyCode, android.view.KeyEvent event) { return false; }
    public boolean dispatchTouchEvent(android.view.MotionEvent ev) { return false; }
    public boolean dispatchKeyEvent(android.view.KeyEvent ev) { return false; }
    protected void onSaveInstanceState(android.os.Bundle outState) {}
    public boolean isChangingConfigurations() { return false; }
    public void startActivity(android.content.Intent intent, android.os.Bundle options) { startActivity(intent); }



    public boolean isInMultiWindowMode() { return false; }
    public boolean isInPictureInPictureMode() { return false; }
    public android.view.Display getDisplay() { return new android.view.Display(); }



    protected void onPostResume() {}
    public void addContentView(android.view.View view, android.view.ViewGroup.LayoutParams params) {
        if (contentView instanceof android.view.ViewGroup) ((android.view.ViewGroup) contentView).addView(view, params);
    }



    public boolean dispatchGenericMotionEvent(android.view.MotionEvent ev) { return false; }


    public android.view.View getContentView() { return contentView; }
}
