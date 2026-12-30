package android.graphics;
public class RectF {
    public float left, top, right, bottom;
    public RectF() {}
    public RectF(float l, float t, float r, float b) { left = l; top = t; right = r; bottom = b; }
    public RectF(Rect r) { if (r != null) { left = r.left; top = r.top; right = r.right; bottom = r.bottom; } }
    public RectF(RectF r) { if (r != null) { left = r.left; top = r.top; right = r.right; bottom = r.bottom; } }
    public float width() { return right - left; }
    public float height() { return bottom - top; }
    public float centerX() { return (left + right) * 0.5f; }
    public float centerY() { return (top + bottom) * 0.5f; }
    public void set(float l, float t, float r, float b) { left = l; top = t; right = r; bottom = b; }
    public boolean contains(float x, float y) { return x >= left && x < right && y >= top && y < bottom; }
    public void inset(float dx, float dy) { left += dx; top += dy; right -= dx; bottom -= dy; }


    public void set(RectF src) { if (src != null) set(src.left, src.top, src.right, src.bottom); }

}
