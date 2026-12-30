package android.view;

public final class MotionEvent {
    public static final int ACTION_DOWN = 0;
    public static final int ACTION_UP = 1;
    public static final int ACTION_MOVE = 2;
    public static final int ACTION_CANCEL = 3;

    private final int action;
    private float x;
    private float y;

    public MotionEvent(int action, float x, float y) {
        this.action = action;
        this.x = x;
        this.y = y;
    }

    public int getAction() { return action; }
    public float getX() { return x; }
    public float getY() { return y; }

    public MotionEvent copyOffset(float dx, float dy) {
        return new MotionEvent(action, x + dx, y + dy);
    }


    public static final int ACTION_POINTER_DOWN = 5, ACTION_POINTER_UP = 6, ACTION_HOVER_MOVE = 7,
            ACTION_SCROLL = 8, ACTION_HOVER_ENTER = 9, ACTION_HOVER_EXIT = 10,
            ACTION_BUTTON_PRESS = 11, ACTION_BUTTON_RELEASE = 12, ACTION_MASK = 0xff;
    public static final int AXIS_X = 0, AXIS_Y = 1, AXIS_VSCROLL = 9, AXIS_HSCROLL = 10,
            AXIS_Z = 11, AXIS_RZ = 14, AXIS_HAT_X = 15, AXIS_HAT_Y = 16, AXIS_LTRIGGER = 17, AXIS_RTRIGGER = 18,
            AXIS_RELATIVE_X = 27, AXIS_RELATIVE_Y = 28;
    public static final int BUTTON_PRIMARY = 1, BUTTON_SECONDARY = 2, BUTTON_TERTIARY = 4, BUTTON_BACK = 8, BUTTON_FORWARD = 16;
    public static final int TOOL_TYPE_UNKNOWN = 0, TOOL_TYPE_FINGER = 1, TOOL_TYPE_STYLUS = 2, TOOL_TYPE_MOUSE = 3;

    public int getActionMasked() { return getAction() & ACTION_MASK; }
    public int getActionIndex() { return 0; }
    public int getPointerCount() { return 1; }
    public int getPointerId(int pointerIndex) { return pointerIndex; }
    public float getX(int pointerIndex) { return getX(); }
    public float getY(int pointerIndex) { return getY(); }
    public float getRawX() { return getX(); }
    public float getRawY() { return getY(); }
    public float getAxisValue(int axis) { return 0f; }
    public float getAxisValue(int axis, int pointerIndex) { return 0f; }
    public int getToolType(int pointerIndex) { return TOOL_TYPE_FINGER; }
    public int getSource() { return 0x1002; }
    public int getButtonState() { return 0; }
    public int getActionButton() { return 0; }
    public long getEventTime() { return System.currentTimeMillis(); }
    public long getDownTime() { return System.currentTimeMillis(); }
    public int findPointerIndex(int pointerId) { return pointerId == 0 ? 0 : -1; }
    public void recycle() {}



    public boolean isFromSource(int source) { return false; }
    public InputDevice getDevice() { return null; }



    public int getHistorySize() { return 0; }
    public float getHistoricalX(int pos) { return getX(); }
    public float getHistoricalY(int pos) { return getY(); }
    public float getHistoricalX(int pointerIndex, int pos) { return getX(pointerIndex); }
    public float getHistoricalY(int pointerIndex, int pos) { return getY(pointerIndex); }

}
