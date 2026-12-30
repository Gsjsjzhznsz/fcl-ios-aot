package android.graphics;
public class Path {
    public enum Direction { CW, CCW }
    public void reset() {}
    public void moveTo(float x, float y) {}
    public void lineTo(float x, float y) {}
    public void quadTo(float x1, float y1, float x2, float y2) {}
    public void cubicTo(float x1, float y1, float x2, float y2, float x3, float y3) {}
    public void addRoundRect(RectF rect, float rx, float ry, Direction dir) {}
    public void addRoundRect(RectF rect, float[] radii, Direction dir) {}
    public void addCircle(float x, float y, float radius, Direction dir) {}
    public void close() {}


    public void arcTo(float left, float top, float right, float bottom, float startAngle, float sweepAngle, boolean forceMoveTo) {}

}
