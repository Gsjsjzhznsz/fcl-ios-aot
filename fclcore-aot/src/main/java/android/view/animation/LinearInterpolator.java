package android.view.animation;
public class LinearInterpolator implements Interpolator {
    public LinearInterpolator() {}
    public LinearInterpolator(float factor) {}
    @Override public float getInterpolation(float input) { return input; }
}
