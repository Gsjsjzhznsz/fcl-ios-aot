package fr.spse.gamepad_remapper;
import android.content.Context;
import android.view.View;
public class RemapperView extends View {
    public static class Builder {
        public Builder(Object o) {}
        public Builder remapA(boolean b) { return this; }
        public Builder remapB(boolean b) { return this; }
        public Builder remapX(boolean b) { return this; }
        public Builder remapY(boolean b) { return this; }
        public Builder remapLeftJoystick(boolean b) { return this; }
        public Builder remapRightJoystick(boolean b) { return this; }
        public Builder remapLeftTrigger(boolean b) { return this; }
        public Builder remapRightTrigger(boolean b) { return this; }
        public Builder remapStart(boolean b) { return this; }
        public Builder remapSelect(boolean b) { return this; }
        public Builder remapDpad(boolean b) { return this; }
        public Builder remapLeftShoulder(boolean b) { return this; }
        public Builder remapRightShoulder(boolean b) { return this; }
        public Builder remapLeftJoystickClick(boolean b) { return this; }
        public Builder remapRightJoystickClick(boolean b) { return this; }
        public RemapperView build() { return null; }
    }
    public RemapperView(Context c) { super(c); }
}
