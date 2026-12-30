package android.view;
public interface WindowManager {
    class LayoutParams extends ViewGroup.LayoutParams {
        public int preferredDisplayModeId = 0;

        public static final int FLAG_FULLSCREEN = 0x400, FLAG_SECURE = 0x2000;
        public static final int FLAG_KEEP_SCREEN_ON = 0x80;
        public static final int FLAG_NOT_FOCUSABLE = 0x8;
        public static final int FLAG_LAYOUT_NO_LIMITS = 0x200;
        public static final int SOFT_INPUT_STATE_VISIBLE = 4;
        public static final int SOFT_INPUT_ADJUST_RESIZE = 16;
        public static final int LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES = 1, LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER = 2, FLAG_LAYOUT_IN_SCREEN = 0x100;
        public int x, y, gravity, flags, type, format, windowAnimations, layoutInDisplayCutoutMode;
        public float alpha = 1f, dimAmount = 0.5f;
        public LayoutParams() { super(MATCH_PARENT, MATCH_PARENT); }
        public LayoutParams(int w, int h) { super(w, h); }
    }
    Display getDefaultDisplay();


    default WindowMetrics getCurrentWindowMetrics() { return new WindowMetrics(); }



}
