package android.graphics;

public class Path {
    public enum Direction { CW, CCW }

    private boolean empty = true;
    private float minX, minY, maxX, maxY;
    private float cornerRadius = 0f;
    private boolean hasArc = false;

    private void includePoint(float x, float y) {
        if (empty) {
            minX = maxX = x;
            minY = maxY = y;
            empty = false;
        } else {
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
        }
    }

    public void reset() {
        empty = true;
        minX = minY = maxX = maxY = 0f;
        cornerRadius = 0f;
        hasArc = false;
    }

    public void moveTo(float x, float y) { includePoint(x, y); }
    public void lineTo(float x, float y) { includePoint(x, y); }
    public void quadTo(float x1, float y1, float x2, float y2) { includePoint(x1, y1); includePoint(x2, y2); }
    public void cubicTo(float x1, float y1, float x2, float y2, float x3, float y3) {
        includePoint(x1, y1); includePoint(x2, y2); includePoint(x3, y3);
    }

    public void addRoundRect(RectF rect, float rx, float ry, Direction dir) {
        if (rect != null) {
            includePoint(rect.left, rect.top);
            includePoint(rect.right, rect.bottom);
            this.cornerRadius = Math.max(this.cornerRadius, Math.max(rx, ry));
        }
    }

    public void addRoundRect(RectF rect, float[] radii, Direction dir) {
        if (rect != null) {
            includePoint(rect.left, rect.top);
            includePoint(rect.right, rect.bottom);
            if (radii != null && radii.length > 0) this.cornerRadius = Math.max(this.cornerRadius, radii[0]);
        }
    }

    public void addCircle(float x, float y, float radius, Direction dir) {
        includePoint(x - radius, y - radius);
        includePoint(x + radius, y + radius);
        this.cornerRadius = Math.max(this.cornerRadius, radius);
        this.hasArc = true;
    }

    public void arcTo(float left, float top, float right, float bottom, float startAngle, float sweepAngle, boolean forceMoveTo) {
        includePoint(left, top);
        includePoint(right, bottom);
        this.hasArc = true;
    }

    public void close() {}

    public boolean isEmpty() { return empty; }
    public float getMinX() { return minX; }
    public float getMinY() { return minY; }
    public float getMaxX() { return maxX; }
    public float getMaxY() { return maxY; }
    public float getCornerRadius() { return cornerRadius; }
    public boolean hasArc() { return hasArc; }
}
