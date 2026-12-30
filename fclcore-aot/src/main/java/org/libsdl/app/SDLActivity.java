package org.libsdl.app;
import android.app.Activity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
public class SDLActivity {
    private static SDLSurface mSurface;
    private static boolean mEditKeyboardShown = false;
    public static SDLSurface getSDLSurface() { return mSurface; }
    public static void externalInitialize(SDLSurface surface, ViewGroup layout, Surface nativeSurface) { mSurface = surface; }
    public static void notifyImeVisibilityChanged(boolean visible) {}
    public static void nativeFocusChanged(boolean hasFocus) {}
    public static int messageboxShowMessageBox(Activity activity, int flags, String title, String message, int[] buttonFlags, int[] buttonIds, String[] buttonTexts, int[] colors) { return -1; }
    public static boolean handleKeyEvent(View v, int keyCode, KeyEvent event, Object ic) { return false; }
    public static boolean isTextInputEvent(KeyEvent event) { return false; }
    public static void commitTextInput(String text) {}
    public static boolean forwardGenericMotionToSDL(View v, MotionEvent event) { return false; }
    public static boolean isSDLEditKeyboardShown() { return mEditKeyboardShown; }
    public static void enableSDLEditKeyboard() { mEditKeyboardShown = true; }
    public static void disableSDLEditKeyboard() { mEditKeyboardShown = false; }
    public static void onNativeMouse(int button, int action, float x, float y, boolean relative) {}
    public static void onNativeKeyDown(int keycode) {}
    public static void onNativeKeyUp(int keycode) {}
    public static void onNativeResize(int x, int y, int format, float rate) {}
    public static void onNativeSurfaceChanged() {}
    public static void onNativeSurfaceDestroyed() {}
}
