package androidx.constraintlayout.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
public class Guideline extends View {
    public Guideline(Context context) { super(context); }
    public Guideline(Context context, AttributeSet attrs) { super(context, attrs); }
    public Guideline(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
    public void setGuidelineBegin(int margin) {}
    public void setGuidelineEnd(int margin) {}
    public void setGuidelinePercent(float ratio) {}
}
