package android.graphics;

import java.util.concurrent.ConcurrentHashMap;

public class Canvas {
    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;

    public static final int SCALE_FIT_XY = 0;
    public static final int SCALE_CENTER_CROP = 1;
    public static final int SCALE_FIT_CENTER = 2;

    private static final ConcurrentHashMap<String, Float> TEXT_WIDTH_CACHE = new ConcurrentHashMap<>();
    private int saveCount = 0;

    public Canvas() {}
    public Canvas(Bitmap bitmap) {}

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

    public int save() { nSave(); return ++saveCount; }
    public void restore() { nRestore(); if (saveCount > 0) saveCount--; }
    public void restoreToCount(int count) { while (saveCount >= count && saveCount > 0) restore(); }
    public void translate(float dx, float dy) { nTranslate(dx, dy); }
    public boolean clipRect(float l, float t, float r, float b) { nClipRect(l, t, r, b); return true; }
    public boolean clipRect(int l, int t, int r, int b) { nClipRect(l, t, r, b); return true; }
    public boolean clipRect(RectF r) { return r != null && clipRect(r.left, r.top, r.right, r.bottom); }
    public boolean clipRect(Rect r) { return r != null && clipRect(r.left, r.top, r.right, r.bottom); }
    public boolean clipPath(Path path) { return true; }

    public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, int argb) {
        nDrawRoundRect(l, t, r, b, rx, ry, argb, false, 0f);
    }
    public void strokeRoundRect(float l, float t, float r, float b, float rx, float ry, int argb, float strokeWidth) {
        nDrawRoundRect(l, t, r, b, rx, ry, argb, true, strokeWidth);
    }
    public void drawRect(float l, float t, float r, float b, Paint paint) {
        if (paint != null) {
            boolean stroke = paint.getStyle() == Paint.Style.STROKE;
            nDrawRoundRect(l, t, r, b, 0f, 0f, paint.getColor(), stroke, stroke ? paint.getStrokeWidth() : 0f);
        }
    }
    public void drawRect(Rect r, Paint paint) { if (r != null) drawRect(r.left, r.top, r.right, r.bottom, paint); }
    public void drawRect(RectF r, Paint paint) { if (r != null) drawRect(r.left, r.top, r.right, r.bottom, paint); }
    public void drawRoundRect(RectF rect, float rx, float ry, Paint paint) {
        if (rect != null && paint != null) drawRoundRect(rect.left, rect.top, rect.right, rect.bottom, rx, ry, paint);
    }
    public void drawRoundRect(float l, float t, float r, float b, float rx, float ry, Paint paint) {
        if (paint != null) {
            boolean stroke = paint.getStyle() == Paint.Style.STROKE;
            nDrawRoundRect(l, t, r, b, rx, ry, paint.getColor(), stroke, stroke ? paint.getStrokeWidth() : 0f);
        }
    }
    public void drawCircle(float cx, float cy, float radius, Paint paint) {
        if (paint != null) drawRoundRect(cx - radius, cy - radius, cx + radius, cy + radius, radius, radius, paint);
    }
    public void drawLine(float startX, float startY, float stopX, float stopY, Paint paint) {
        if (paint != null) {
            float sw = Math.max(1f, paint.getStrokeWidth());
            float l = Math.min(startX, stopX);
            float t = Math.min(startY, stopY);
            float r = Math.max(startX, stopX);
            float b = Math.max(startY, stopY);
            if (r - l < sw) r = l + sw;
            if (b - t < sw) b = t + sw;
            nDrawRoundRect(l, t, r, b, 0f, 0f, paint.getColor(), false, 0f);
        }
    }
    public void drawPath(Path path, Paint paint) {
        if (path == null || paint == null || path.isEmpty()) return;
        float l = path.getMinX(), t = path.getMinY(), r = path.getMaxX(), b = path.getMaxY();
        float w = r - l, h = b - t;
        if (w <= 0f || h <= 0f) return;
        float radius = path.getCornerRadius();
        if (radius <= 0f && path.hasArc()) {
            radius = Math.min(w, h) * 0.5f;
        }
        drawRoundRect(l, t, r, b, radius, radius, paint);
    }

    public void drawText(String text, float x, float y, float maxW, float textSize, int argb, boolean bold, int align) {
        if (text == null || text.isEmpty()) return;
        nDrawText(text, x, y, maxW, textSize, argb, bold, align);
    }
    public void drawText(String text, float x, float y, Paint paint) {
        if (text == null || text.isEmpty() || paint == null) return;
        float sz = paint.getTextSize();
        float measured = measureTextWidth(text, sz, false);
        float drawX = x;
        if (paint.getTextAlign() == Paint.Align.CENTER) {
            drawX = x - measured * 0.5f;
        } else if (paint.getTextAlign() == Paint.Align.RIGHT) {
            drawX = x - measured;
        }
        // Android Canvas.drawText y is the text baseline; convert to top-left for CoreText nDrawText
        float drawY = y - sz * 0.88f;
        drawText(text, drawX, drawY, Math.max(measured + 8f, 64f), sz, paint.getColor(), false, ALIGN_LEFT);
    }
    public void drawText(CharSequence text, int start, int end, float x, float y, Paint paint) {
        if (text != null) drawText(text.subSequence(start, end).toString(), x, y, paint);
    }
    public void drawDrawable(String name, float l, float t, float r, float b, int scaleType, int tintArgb) {
        if (name == null || name.isEmpty()) return;
        nDrawDrawable(name, l, t, r, b, scaleType, tintArgb);
    }
    public void drawBitmap(Bitmap bitmap, float left, float top, Paint paint) {}
    public void drawBitmap(Bitmap bitmap, Rect src, Rect dst, Paint paint) {}
    public void drawBitmap(Bitmap bitmap, Rect src, RectF dst, Paint paint) {}
    public void drawBitmap(Bitmap bitmap, Matrix matrix, Paint paint) {}
    public void drawColor(int color) { nDrawRoundRect(0, 0, getWidth(), getHeight(), 0, 0, color, false, 0f); }
    public void drawColor(int color, PorterDuff.Mode mode) { drawColor(color); }
    public void scale(float sx, float sy) {}
    public void scale(float sx, float sy, float px, float py) {}
    public void rotate(float degrees) {}
    public void rotate(float degrees, float px, float py) {}
    public int saveLayer(RectF bounds, Paint paint) { return save(); }
    public int saveLayer(float l, float t, float r, float b, Paint paint) { return save(); }
    public int saveLayer(RectF bounds, Paint paint, int saveFlags) { return save(); }
    public void setBitmap(Bitmap bitmap) {}
    public int getWidth() { return 1194; }
    public int getHeight() { return 834; }

    public static float measureTextWidth(String text, float textSize, boolean bold) {
        if (text == null || text.isEmpty()) return 0f;
        String key = textSize + "|" + (bold ? '1' : '0') + "|" + text;
        Float cached = TEXT_WIDTH_CACHE.get(key);
        if (cached != null) return cached;
        float w;
        try {
            w = nMeasureTextWidth(text, textSize, bold);
        } catch (UnsatisfiedLinkError e) {
            w = text.length() * textSize * 0.7f;
        }
        if (TEXT_WIDTH_CACHE.size() > 2048) TEXT_WIDTH_CACHE.clear();
        TEXT_WIDTH_CACHE.put(key, w);
        return w;
    }

    public void drawRGB(int r, int g, int b) { drawColor(0xFF000000 | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF)); }
}
