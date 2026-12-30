package android.view;
import android.content.Context;
public class ScaleGestureDetector {
    public interface OnScaleGestureListener {
        boolean onScale(ScaleGestureDetector detector);
        boolean onScaleBegin(ScaleGestureDetector detector);
        void onScaleEnd(ScaleGestureDetector detector);
    }
    public static class SimpleOnScaleGestureListener implements OnScaleGestureListener {
        @Override public boolean onScale(ScaleGestureDetector d) { return false; }
        @Override public boolean onScaleBegin(ScaleGestureDetector d) { return true; }
        @Override public void onScaleEnd(ScaleGestureDetector d) {}
    }
    public ScaleGestureDetector(Context c, OnScaleGestureListener l) {}
    public boolean onTouchEvent(MotionEvent ev) { return false; }
    public float getScaleFactor() { return 1f; }
    public float getFocusX() { return 0f; }
    public float getFocusY() { return 0f; }
    public boolean isInProgress() { return false; }
}
