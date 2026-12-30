package android.widget;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.View;
public class ProgressBar extends View {
    private int progress = 0, max = 100, min = 0;
    private boolean indeterminate = false;
    public ProgressBar(Context context, android.util.AttributeSet attrs, int defStyleAttr, int defStyleRes) { super(context, attrs, defStyleAttr); }
    public ProgressBar(Context context) { super(context); }
    public ProgressBar(Context context, AttributeSet attrs) { super(context, attrs); }
    public ProgressBar(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public int getProgress() { return progress; }
    public void setProgress(int p) { this.progress = p; invalidate(); }
    public void setProgress(int p, boolean animate) { setProgress(p); }
    public int getMax() { return max; }
    public void setMax(int max) { this.max = max; invalidate(); }
    public int getMin() { return min; }
    public void setMin(int min) { this.min = min; invalidate(); }
    public boolean isIndeterminate() { return indeterminate; }
    public void setIndeterminate(boolean ind) { this.indeterminate = ind; invalidate(); }
    public void setProgressTintList(ColorStateList tint) {}
    public void setIndeterminateTintList(ColorStateList tint) {}


    private int secondaryProgress = 0;
    private android.graphics.drawable.Drawable progressDrawable;
    public int getSecondaryProgress() { return secondaryProgress; }
    public void setSecondaryProgress(int p) { this.secondaryProgress = p; }
    public android.graphics.drawable.Drawable getProgressDrawable() { return progressDrawable; }
    public void setProgressDrawable(android.graphics.drawable.Drawable d) { this.progressDrawable = d; }



    public void setSecondaryProgressTintList(android.content.res.ColorStateList tint) {}

}
