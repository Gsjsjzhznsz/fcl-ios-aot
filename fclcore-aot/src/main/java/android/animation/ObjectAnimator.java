package android.animation;
public class ObjectAnimator extends ValueAnimator {
    public static ObjectAnimator ofFloat(Object target, String propertyName, float... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofInt(Object target, String propertyName, int... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofArgb(Object target, String propertyName, int... values) { return new ObjectAnimator(); }
    @Override public ObjectAnimator setDuration(long d) { super.setDuration(d); return this; }
}
