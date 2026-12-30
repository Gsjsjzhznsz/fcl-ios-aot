package android.view.animation;
public class BounceInterpolator implements Interpolator {
    public BounceInterpolator() {}
    public BounceInterpolator(float factor) {}
    @Override public float getInterpolation(float input) { return input; }
}
