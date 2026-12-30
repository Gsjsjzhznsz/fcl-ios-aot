package android.graphics;
public class Matrix {
    public void reset() {}
    public void setTranslate(float dx, float dy) {}
    public boolean postTranslate(float dx, float dy) { return true; }
    public boolean postScale(float sx, float sy) { return true; }
    public boolean postScale(float sx, float sy, float px, float py) { return true; }
    public boolean postRotate(float degrees) { return true; }
    public boolean postRotate(float degrees, float px, float py) { return true; }
    public void setScale(float sx, float sy) {}
}
