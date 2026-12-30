package android.widget;
import android.content.Context;
import android.util.AttributeSet;
public class CompoundButton extends Button {
    public interface OnCheckedChangeListener {
        void onCheckedChanged(CompoundButton buttonView, boolean isChecked);
    }
    private boolean checked;
    private OnCheckedChangeListener onCheckedChangeListener;
    public CompoundButton(Context context) { super(context); }
    public CompoundButton(Context context, AttributeSet attrs) { super(context, attrs); }
    public CompoundButton(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) {
        if (this.checked != checked) {
            this.checked = checked;
            if (onCheckedChangeListener != null) onCheckedChangeListener.onCheckedChanged(this, checked);
            invalidate();
        }
    }
    public void toggle() { setChecked(!checked); }
    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) { this.onCheckedChangeListener = listener; }
    public void setButtonTintList(android.content.res.ColorStateList tint) { this.mButtonTintList = tint; }


    private android.content.res.ColorStateList mButtonTintList;
    public android.content.res.ColorStateList getButtonTintList() { return mButtonTintList; }

}
