package android.widget;
import android.content.Context;
import android.util.AttributeSet;
public class Button extends TextView {
    public Button(Context context) { super(context); setClickable(true); }
    public Button(Context context, AttributeSet attrs) { super(context, attrs); setClickable(true); }
    public Button(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); setClickable(true); }
}
