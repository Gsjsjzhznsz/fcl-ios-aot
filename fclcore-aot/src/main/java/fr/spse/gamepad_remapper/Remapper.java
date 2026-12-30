package fr.spse.gamepad_remapper;
import android.view.*;
public class Remapper {
    public static class Builder {
        public Builder() {}
        public Builder remapLeftJoystickToDpad(boolean b) { return this; }
        public Remapper build() { return new Remapper(); }
    }
    public static boolean isGamepad(InputDevice d) { return false; }
    public boolean handleMotionEventInput(android.content.Context c, MotionEvent e, GamepadHandler h) { return false; }
    public boolean handleKeyEventInput(android.content.Context c, KeyEvent e, GamepadHandler h) { return false; }


    public static void wipePreferences(android.content.Context context) {}

}
