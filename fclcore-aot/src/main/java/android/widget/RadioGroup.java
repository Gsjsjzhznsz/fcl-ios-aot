package android.widget;
import android.content.Context;
import android.util.AttributeSet;
public class RadioGroup extends LinearLayout {
    public interface OnCheckedChangeListener {
        void onCheckedChanged(RadioGroup group, int checkedId);
    }
    private int checkedId = -1;
    private OnCheckedChangeListener listener;
    public RadioGroup(Context context) { super(context); }
    public RadioGroup(Context context, AttributeSet attrs) { super(context, attrs); }
    public void check(int id) { checkedId = id; if (listener != null) listener.onCheckedChanged(this, id); }
    public int getCheckedRadioButtonId() { return checkedId; }
    public void clearCheck() { checkedId = -1; }
    public void setOnCheckedChangeListener(OnCheckedChangeListener l) { this.listener = l; }
}
