package android.hardware.lights;
public class Light {
    public static final int LIGHT_TYPE_INPUT = 10001;
    public static final int LIGHT_CAPABILITY_RGB = 2;
    public int getId() { return 0; }
    public int getType() { return LIGHT_TYPE_INPUT; }
    public boolean hasRgbControl() { return false; }
}
