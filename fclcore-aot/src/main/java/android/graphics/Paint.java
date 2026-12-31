package android.graphics;

public class Paint {
    public static final int ANTI_ALIAS_FLAG = 1;
    public static final int FILTER_BITMAP_FLAG = 2;
    public static final int UNDERLINE_TEXT_FLAG = 8;
    public static final int STRIKE_THRU_TEXT_FLAG = 16;
    public enum Style { FILL, STROKE, FILL_AND_STROKE }
    public enum Align { LEFT, CENTER, RIGHT }
    public enum Cap { BUTT, ROUND, SQUARE }
    public enum Join { MITER, ROUND, BEVEL }
    public static class FontMetrics {
        public float top = -14f, ascent = -12f, descent = 4f, bottom = 5f, leading = 0f;
    }
    private int color = 0xFF000000;
    private float textSize = 14f;
    private float strokeWidth = 1f;
    private Style style = Style.FILL;
    private Align textAlign = Align.LEFT;
    private Typeface typeface = Typeface.DEFAULT;
    private int alpha = 255;
    private Shader shader;
    private ColorFilter colorFilter;
    private boolean antiAlias = true;
    private Xfermode mXfermode;
    private Cap strokeCap = Cap.BUTT;
    private boolean filterBitmap = false;

    public Paint() {}
    public Paint(int flags) {}
    public Paint(Paint p) { if (p != null) { color = p.color; textSize = p.textSize; strokeWidth = p.strokeWidth; } }
    public void setAntiAlias(boolean aa) { this.antiAlias = aa; }
    public boolean isAntiAlias() { return antiAlias; }
    public void setDither(boolean dither) {}
    public void setFilterBitmap(boolean filter) { this.filterBitmap = filter; }
    public boolean isFilterBitmap() { return filterBitmap; }
    public void setColor(int color) { this.color = color; this.alpha = (color >>> 24) & 0xFF; }
    public int getColor() { return color; }
    public void setAlpha(int a) { this.alpha = a; this.color = (color & 0x00FFFFFF) | ((a & 0xFF) << 24); }
    public int getAlpha() { return alpha; }
    public void setStyle(Style style) { this.style = style; }
    public Style getStyle() { return style; }
    public void setStrokeWidth(float width) { this.strokeWidth = width; }
    public float getStrokeWidth() { return strokeWidth; }
    public void setStrokeCap(Cap cap) { this.strokeCap = cap; }
    public Cap getStrokeCap() { return strokeCap; }
    public void setStrokeJoin(Join join) {}
    public void setTextSize(float textSize) { this.textSize = textSize; }
    public float getTextSize() { return textSize; }
    public void setTextAlign(Align align) { this.textAlign = align; }
    public Align getTextAlign() { return textAlign; }
    public void setTypeface(Typeface typeface) { this.typeface = typeface; }
    public Typeface getTypeface() { return typeface; }
    public void setShader(Shader shader) { this.shader = shader; }
    public Shader getShader() { return shader; }
    public void setColorFilter(ColorFilter filter) { this.colorFilter = filter; }
    public void setXfermode(Xfermode xfermode) { this.mXfermode = xfermode; }
    public Xfermode getXfermode() { return mXfermode; }
    public void setShadowLayer(float radius, float dx, float dy, int shadowColor) {}
    public void setFakeBoldText(boolean fakeBoldText) {}

    public float measureText(String text) {
        if (text == null || text.isEmpty()) return 0f;
        return Canvas.measureTextWidth(text, textSize, false);
    }
    public float measureText(CharSequence text, int start, int end) {
        if (text == null || end <= start) return 0f;
        return measureText(text.subSequence(start, end).toString());
    }
    public void getTextBounds(String text, int start, int end, Rect bounds) {
        if (bounds != null) bounds.set(0, -(int)textSize, (int)measureText(text, start, end), (int)(textSize * 0.25f));
    }
    public FontMetrics getFontMetrics() {
        FontMetrics fm = new FontMetrics();
        fm.top = -textSize * 1.0f;
        fm.ascent = -textSize * 0.85f;
        fm.descent = textSize * 0.20f;
        fm.bottom = textSize * 0.25f;
        fm.leading = 0f;
        return fm;
    }
    public float ascent() { return -textSize * 0.85f; }
    public float descent() { return textSize * 0.20f; }
}
