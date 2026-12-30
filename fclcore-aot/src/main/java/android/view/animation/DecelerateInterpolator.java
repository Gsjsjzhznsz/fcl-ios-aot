package android.view.animation;
public class DecelerateInterpolator implements Interpolator {
    public DecelerateInterpolator() {}
    public DecelerateInterpolator(float factor) {}
    @Override public float getInterpolation(float input) { return input; }
}
