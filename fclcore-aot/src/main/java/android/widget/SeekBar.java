package android.widget;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
public class SeekBar extends ProgressBar {
    public interface OnSeekBarChangeListener {
        void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser);
        void onStartTrackingTouch(SeekBar seekBar);
        void onStopTrackingTouch(SeekBar seekBar);
    }
    private OnSeekBarChangeListener listener;
    public SeekBar(Context context) { super(context); }
    public SeekBar(Context context, AttributeSet attrs) { super(context, attrs); }
    public SeekBar(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public void setOnSeekBarChangeListener(OnSeekBarChangeListener l) { this.listener = l; }
    public void setThumbTintList(ColorStateList tint) {}
    @Override public void setProgress(int p) {
        super.setProgress(p);
        if (listener != null) listener.onProgressChanged(this, p, false);
    }


    private android.graphics.drawable.Drawable thumb;
    public android.graphics.drawable.Drawable getThumb() { return thumb; }
    public void setThumb(android.graphics.drawable.Drawable d) { this.thumb = d; }

}
