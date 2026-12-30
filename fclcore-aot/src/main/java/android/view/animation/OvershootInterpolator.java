package android.view.animation;
public class OvershootInterpolator implements Interpolator {
    public OvershootInterpolator() {}
    public OvershootInterpolator(float factor) {}
    @Override public float getInterpolation(float input) { return input; }
}
