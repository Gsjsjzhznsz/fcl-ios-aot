package android.graphics;

public class Color {
    public static final int BLACK = 0xFF000000;
    public static final int DKGRAY = 0xFF444444;
    public static final int GRAY = 0xFF888888;
    public static final int LTGRAY = 0xFFCCCCCC;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int RED = 0xFFFF0000;
    public static final int GREEN = 0xFF00FF00;
    public static final int BLUE = 0xFF0000FF;
    public static final int YELLOW = 0xFFFFFF00;
    public static final int TRANSPARENT = 0;

    public static int alpha(int color) { return (color >>> 24) & 0xFF; }
    public static int red(int color) { return (color >> 16) & 0xFF; }
    public static int green(int color) { return (color >> 8) & 0xFF; }
    public static int blue(int color) { return color & 0xFF; }
    public static int rgb(int r, int g, int b) { return 0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF); }
    public static int argb(int a, int r, int g, int b) { return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF); }

    public static int parseColor(String colorString) {
        if (colorString == null || !colorString.startsWith("#")) return BLACK;
        String hex = colorString.substring(1);
        long v = Long.parseLong(hex, 16);
        if (hex.length() == 6) return (int) (0xFF000000L | v);
        if (hex.length() == 8) return (int) v;
        return BLACK;
    }

    public static void RGBToHSV(int red, int green, int blue, float[] hsv) {
        if (hsv == null || hsv.length < 3) return;
        float r = red / 255f;
        float g = green / 255f;
        float b = blue / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float d = max - min;
        float h;
        if (d == 0f) {
            h = 0f;
        } else if (max == r) {
            h = 60f * (((g - b) / d) % 6f);
        } else if (max == g) {
            h = 60f * (((b - r) / d) + 2f);
        } else {
            h = 60f * (((r - g) / d) + 4f);
        }
        if (h < 0f) h += 360f;
        float s = (max == 0f) ? 0f : (d / max);
        hsv[0] = h;
        hsv[1] = s;
        hsv[2] = max;
    }

    public static void colorToHSV(int color, float[] hsv) {
        RGBToHSV(red(color), green(color), blue(color), hsv);
    }

    public static int HSVToColor(float[] hsv) {
        return HSVToColor(0xFF, hsv);
    }

    public static int HSVToColor(int alpha, float[] hsv) {
        if (hsv == null || hsv.length < 3) return argb(alpha, 128, 128, 128);
        float h = ((hsv[0] % 360f) + 360f) % 360f;
        float s = Math.max(0f, Math.min(1f, hsv[1]));
        float v = Math.max(0f, Math.min(1f, hsv[2]));
        float c = v * s;
        float x = c * (1f - Math.abs(((h / 60f) % 2f) - 1f));
        float m = v - c;
        float r1, g1, b1;
        if (h < 60f) { r1 = c; g1 = x; b1 = 0f; }
        else if (h < 120f) { r1 = x; g1 = c; b1 = 0f; }
        else if (h < 180f) { r1 = 0f; g1 = c; b1 = x; }
        else if (h < 240f) { r1 = 0f; g1 = x; b1 = c; }
        else if (h < 300f) { r1 = x; g1 = 0f; b1 = c; }
        else { r1 = c; g1 = 0f; b1 = x; }
        int r = Math.max(0, Math.min(255, Math.round((r1 + m) * 255f)));
        int g = Math.max(0, Math.min(255, Math.round((g1 + m) * 255f)));
        int b = Math.max(0, Math.min(255, Math.round((b1 + m) * 255f)));
        return argb(alpha, r, g, b);
    }
}
