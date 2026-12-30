package androidx.core.graphics;
import android.graphics.Color;
public class ColorUtils {
    public static int setAlphaComponent(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
    public static double calculateLuminance(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }
    public static int blendARGB(int color1, int color2, float ratio) {
        float inv = 1f - ratio;
        int a = (int) (Color.alpha(color1) * inv + Color.alpha(color2) * ratio);
        int r = (int) (Color.red(color1) * inv + Color.red(color2) * ratio);
        int g = (int) (Color.green(color1) * inv + Color.green(color2) * ratio);
        int b = (int) (Color.blue(color1) * inv + Color.blue(color2) * ratio);
        return Color.argb(a, r, g, b);
    }
    public static int compositeColors(int fg, int bg) { return fg; }
}
