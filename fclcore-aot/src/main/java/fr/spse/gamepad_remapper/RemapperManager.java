package fr.spse.gamepad_remapper;
import android.content.Context;
import android.view.KeyEvent;
import android.view.MotionEvent;
public class RemapperManager {
    public RemapperManager(Context c, RemapperView.Builder b) {}
    public boolean handleMotionEventInput(Context c, MotionEvent e, GamepadHandler h) { return false; }
    public boolean handleKeyEventInput(Context c, KeyEvent e, GamepadHandler h) { return false; }
}
