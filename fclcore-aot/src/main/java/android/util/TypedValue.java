package android.util;
public class TypedValue {
    public static final int COMPLEX_UNIT_PX = 0, COMPLEX_UNIT_DIP = 1, COMPLEX_UNIT_SP = 2;
    public int resourceId = 0;
    public int data = 0;
    public static float applyDimension(int unit, float value, DisplayMetrics metrics) {
        if (metrics == null) return value;
        if (unit == COMPLEX_UNIT_DIP) return value * metrics.density;
        if (unit == COMPLEX_UNIT_SP) return value * metrics.scaledDensity;
        return value;
    }


    public static final int TYPE_FIRST_COLOR_INT = 0x1c, TYPE_LAST_COLOR_INT = 0x1f;
    public int type = 0;



    public int density = 0;

}
