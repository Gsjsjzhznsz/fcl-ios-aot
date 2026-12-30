package android.widget;
import android.content.Context;
import android.util.AttributeSet;
public class CheckedTextView extends TextView {
    private boolean checked;
    public CheckedTextView(Context context) { super(context); }
    public CheckedTextView(Context context, AttributeSet attrs) { super(context, attrs); }
    public CheckedTextView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; invalidate(); }
    public void toggle() { setChecked(!checked); }
}
