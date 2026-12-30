package android.animation;
import java.util.*;
public class ValueAnimator extends Animator {
    public interface AnimatorUpdateListener { void onAnimationUpdate(ValueAnimator animation); }
    private Object animatedValue = 0f;
    private final List<AnimatorUpdateListener> updateListeners = new ArrayList<>();
    public static ValueAnimator ofFloat(float... values) {
        ValueAnimator va = new ValueAnimator();
        if (values != null && values.length > 0) va.animatedValue = values[values.length - 1];
        return va;
    }
    public static ValueAnimator ofInt(int... values) {
        ValueAnimator va = new ValueAnimator();
        if (values != null && values.length > 0) va.animatedValue = values[values.length - 1];
        return va;
    }
    public static ValueAnimator ofArgb(int... values) { return ofInt(values); }
    public void addUpdateListener(AnimatorUpdateListener l) { updateListeners.add(l); }
    public Object getAnimatedValue() { return animatedValue; }
    @Override public ValueAnimator setDuration(long d) { super.setDuration(d); return this; }
    @Override public void start() {
        for (AnimatorUpdateListener l : new ArrayList<>(updateListeners)) l.onAnimationUpdate(this);
        super.start();
    }


    public static final int INFINITE = -1, RESTART = 1, REVERSE = 2;
    private int repeatCount = 0, repeatMode = RESTART;
    public int getRepeatCount() { return repeatCount; }
    public void setRepeatCount(int value) { this.repeatCount = value; }
    public int getRepeatMode() { return repeatMode; }
    public void setRepeatMode(int value) { this.repeatMode = value; }

}
