package android.view;
import android.animation.Animator;
import android.animation.TimeInterpolator;
public class ViewPropertyAnimator {
    private final View view;
    public ViewPropertyAnimator(View view) { this.view = view; }
    public ViewPropertyAnimator alpha(float value) { view.setAlpha(value); return this; }
    public ViewPropertyAnimator translationX(float value) { view.setTranslationX(value); return this; }
    public ViewPropertyAnimator translationY(float value) { view.setTranslationY(value); return this; }
    public ViewPropertyAnimator scaleX(float value) { return this; }
    public ViewPropertyAnimator scaleY(float value) { return this; }
    public ViewPropertyAnimator rotation(float value) { return this; }
    public ViewPropertyAnimator setDuration(long duration) { return this; }
    public ViewPropertyAnimator setStartDelay(long delay) { return this; }
    public ViewPropertyAnimator setInterpolator(TimeInterpolator interp) { return this; }
    public ViewPropertyAnimator setListener(Animator.AnimatorListener l) { if (l != null) l.onAnimationEnd(null); return this; }
    public ViewPropertyAnimator withEndAction(Runnable r) { if (r != null) r.run(); return this; }
    public void start() { view.invalidate(); }
    public void cancel() {}
}
