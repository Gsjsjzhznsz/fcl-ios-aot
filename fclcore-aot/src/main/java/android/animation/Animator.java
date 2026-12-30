package android.animation;
import java.util.*;
public abstract class Animator {
    public interface AnimatorListener {
        default void onAnimationStart(Animator animation) {}
        default void onAnimationEnd(Animator animation) {}
        default void onAnimationCancel(Animator animation) {}
        default void onAnimationRepeat(Animator animation) {}
    }
    protected final List<AnimatorListener> listeners = new ArrayList<>();
    protected long duration = 300;
    public void addListener(AnimatorListener l) { listeners.add(l); }
    public void removeListener(AnimatorListener l) { listeners.remove(l); }
    public void removeAllListeners() { listeners.clear(); }
    public Animator setDuration(long duration) { this.duration = duration; return this; }
    public long getDuration() { return duration; }
    public void setInterpolator(TimeInterpolator value) { this.interpolator = value; }
    public void start() {
        for (AnimatorListener l : new ArrayList<>(listeners)) { l.onAnimationStart(this); l.onAnimationEnd(this); }
    }
    public void cancel() {}
    public boolean isRunning() { return false; }


    private TimeInterpolator interpolator;
    public TimeInterpolator getInterpolator() { return interpolator; }



    private long startDelay = 0;
    public long getStartDelay() { return startDelay; }
    public void setStartDelay(long delay) { this.startDelay = delay; }

}
