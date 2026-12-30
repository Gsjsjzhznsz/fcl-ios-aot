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


    public static void colorToHSV(int color, float[] hsv) {
        if (hsv != null && hsv.length >= 3) { hsv[0] = 0f; hsv[1] = 0f; hsv[2] = 0.5f; }
    }
    public static int HSVToColor(float[] hsv) { return 0xFF808080; }
    public static int HSVToColor(int alpha, float[] hsv) { return (alpha << 24) | 0x808080; }



    public static final int YELLOW = 0xFFFFFF00;
    public static void RGBToHSV(int red, int green, int blue, float[] hsv) {
        if (hsv != null && hsv.length >= 3) { hsv[0] = 0f; hsv[1] = 0f; hsv[2] = Math.max(red, Math.max(green, blue)) / 255f; }
    }

}
