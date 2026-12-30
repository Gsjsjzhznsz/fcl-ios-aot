package androidx.constraintlayout.utils.widget;
import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;
public class ImageFilterView extends ImageView {
    private float round = 0f;
    private float roundPercent = 0f;
    public ImageFilterView(Context context) { super(context); }
    public ImageFilterView(Context context, AttributeSet attrs) { super(context, attrs); }
    public ImageFilterView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public void setRound(float round) { this.round = round; setCornerRadius(round); invalidate(); }
    public float getRound() { return round; }
    public void setRoundPercent(float round) { this.roundPercent = round; invalidate(); }
    public float getRoundPercent() { return roundPercent; }
}
