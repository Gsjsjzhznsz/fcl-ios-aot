package android.view;
public class InputDevice {
    public static final int SOURCE_KEYBOARD = 0x101, SOURCE_GAMEPAD = 0x401, SOURCE_JOYSTICK = 0x1000010, SOURCE_MOUSE = 0x2002, SOURCE_DPAD = 0x201;
    public static class MotionRange {
        public float getMin() { return -1f; }
        public float getMax() { return 1f; }
        public float getFlat() { return 0.1f; }
    }
    public static int[] getDeviceIds() { return new int[0]; }
    public static InputDevice getDevice(int id) { return null; }
    public int getId() { return 0; }
    public String getName() { return ""; }
    public String getDescriptor() { return ""; }
    public int getVendorId() { return 0; }
    public int getProductId() { return 0; }
    public int getSources() { return 0; }
    public MotionRange getMotionRange(int axis) { return null; }
    public MotionRange getMotionRange(int axis, int source) { return null; }
    public boolean isVirtual() { return false; }


    public boolean supportsSource(int source) { return false; }



    public static final int KEYBOARD_TYPE_NONE = 0, KEYBOARD_TYPE_NON_ALPHABETIC = 1, KEYBOARD_TYPE_ALPHABETIC = 2;
    public int getKeyboardType() { return KEYBOARD_TYPE_NONE; }



    public static final int SOURCE_MOUSE_RELATIVE = 0x00020004;

}
