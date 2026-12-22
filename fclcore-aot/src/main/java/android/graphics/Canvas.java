package android.graphics;

/**
 * Native iOS CoreGraphics-backed android.graphics.Canvas (via JNI).
 */
public class Canvas {
    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;

    public static final int SCALE_FIT_XY = 0;
    public static final int SCALE_CENTER_CROP = 1;
    public static final int SCALE_FIT_CENTER = 2;

    public static native void nBeginFrame(int widthDp, int heightDp, float density);
    public static native void nEndFrame();
    public static native void nSave();
    public static native void nRestore();
    public static native void nTranslate(float dx, float dy);
    public static native void nClipRect(float l, float t, float r, float b);
    public static native void nDrawRoundRect(float l, float t, float r, float b, float rx, float ry, int argb, boolean isStroke, float strokeWidth);
    public static native void nDrawText(String text, float x, float y, float maxW, float textSize, int argb, boolean bold, int align);
    public static native float nMeasureTextWidth(String text, float textSize, boolean bold);
    public static native void nDrawDrawable(String name, float l, float t, float r, float b, int scaleType, int tintArgb);

    public void save() { nSave(); }
    public void restore() { nRestore(); }
    public void translate(float dx, float dy) { nTranslate(dx, dy); }
    public void clipRect(float l, float t, float r, float b) { nClipRect(l, t, r, b); }

    public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, int argb) {
        nDrawRoundRect(l, t, r, b, rx, ry, argb, false, 0f);
    }

    public void strokeRoundRect(float l, float t, float r, float b, float rx, float ry, int argb, float strokeWidth) {
        nDrawRoundRect(l, t, r, b, rx, ry, argb, true, strokeWidth);
    }

    public void drawText(String text, float x, float y, float maxW, float textSize, int argb, boolean bold, int align) {
        if (text != null && !text.isEmpty()) {
            nDrawText(text, x, y, maxW, textSize, argb, bold, align);
        }
    }

    public void drawDrawable(String name, float l, float t, float r, float b, int scaleType, int tintArgb) {
        if (name != null && !name.isEmpty()) {
            nDrawDrawable(name, l, t, r, b, scaleType, tintArgb);
        }
    }

    public static float measureTextWidth(String text, float textSize, boolean bold) {
        if (text == null || text.isEmpty()) return 0f;
        return nMeasureTextWidth(text, textSize, bold);
    }
}
