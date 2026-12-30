package android.view.animation;
public class AccelerateDecelerateInterpolator implements Interpolator {
    public AccelerateDecelerateInterpolator() {}
    public AccelerateDecelerateInterpolator(float factor) {}
    @Override public float getInterpolation(float input) { return input; }
}
