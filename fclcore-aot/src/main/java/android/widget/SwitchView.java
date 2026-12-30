package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/**
 * Native Android FCLSwitch / FCLCheckBox / FCLRadioButton widget.
 */
public class SwitchView extends View {
    public static final int MODE_SWITCH = 0;
    public static final int MODE_CHECKBOX = 1;
    public static final int MODE_RADIO = 2;

    public interface OnCheckedChangeListener {
        void onCheckedChanged(SwitchView view, boolean isChecked);
    }

    private final int mode;
    private String text = "";
    private boolean checked = false;
    private OnCheckedChangeListener listener;

    public SwitchView(Context context, int mode) {
        super(context);
        this.mode = mode;
        setClickable(true);
        setPadding(4, 10, 4, 10);
        setOnClickListener(v -> {
            if (mode == MODE_RADIO) {
                setChecked(true);
            } else {
                setChecked(!checked);
            }
            if (listener != null) listener.onCheckedChanged(this, checked);
        });
    }

    public void setText(String t) { this.text = t != null ? t : ""; requestLayout(); }
    public String getText() { return text; }
    public void setChecked(boolean c) { this.checked = c; invalidate(); }
    public boolean isChecked() { return checked; }
    public void setOnCheckedChangeListener(OnCheckedChangeListener l) { this.listener = l; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float tw = text.isEmpty() ? 0f : Canvas.measureTextWidth(text, 14f, false);
        int ctrlW = (mode == MODE_SWITCH) ? 46 : 24;
        int desiredW = (int) Math.ceil(tw) + ctrlW + paddingLeft + paddingRight + (text.isEmpty() ? 0 : 12);
        int desiredH = (mode == MODE_SWITCH) ? 42 : 32;
        setMeasuredDimension(resolveSize(desiredW, widthMeasureSpec), resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (mode == MODE_SWITCH) {
            float trackW = 42f, trackH = 22f;
            float tx = w - paddingRight - trackW;
            float ty = (h - trackH) / 2f;
            if (!text.isEmpty()) {
                float textY = (h - 14f * 1.25f) / 2f;
                canvas.drawText(text, paddingLeft, textY, Math.max(10f, tx - paddingLeft - 8f), 14f, 0xFF1A1A1A, false, Canvas.ALIGN_LEFT);
            }
            int trackCol = checked ? 0xFF7797CF : 0x55888888;
            canvas.drawRoundRect(tx, ty, tx + trackW, ty + trackH, trackH / 2f, trackH / 2f, trackCol);
            float knobR = 16f;
            float kx = checked ? (tx + trackW - knobR - 3f) : (tx + 3f);
            float ky = ty + (trackH - knobR) / 2f;
            canvas.drawRoundRect(kx, ky, kx + knobR, ky + knobR, knobR / 2f, knobR / 2f, 0xFFFFFFFF);
        } else if (mode == MODE_CHECKBOX) {
            float box = 18f;
            float bx = paddingLeft;
            float by = (h - box) / 2f;
            if (checked) {
                canvas.drawRoundRect(bx, by, bx + box, by + box, 4f, 4f, 0xFF7797CF);
                canvas.drawText("✓", bx + 3f, by + 1f, box, 13f, 0xFFFFFFFF, true, Canvas.ALIGN_LEFT);
            } else {
                canvas.strokeRoundRect(bx, by, bx + box, by + box, 4f, 4f, 0xFF666666, 1.5f);
            }
            if (!text.isEmpty()) {
                float textY = (h - 13.5f * 1.25f) / 2f;
                canvas.drawText(text, bx + box + 6f, textY, Math.max(10f, w - (bx + box + 6f)), 13.5f, 0xFF1A1A1A, false, Canvas.ALIGN_LEFT);
            }
        } else {
            float r = 18f;
            float bx = paddingLeft + (w - paddingLeft - paddingRight - r) / 2f;
            if (!text.isEmpty()) bx = paddingLeft;
            float by = (h - r) / 2f;
            canvas.strokeRoundRect(bx, by, bx + r, by + r, r / 2f, r / 2f, checked ? 0xFF4E77C1 : 0xFF777777, 1.8f);
            if (checked) {
                canvas.drawRoundRect(bx + 4f, by + 4f, bx + r - 4f, by + r - 4f, 5f, 5f, 0xFF4E77C1);
            }
            if (!text.isEmpty()) {
                float textY = (h - 13.5f * 1.25f) / 2f;
                canvas.drawText(text, bx + r + 6f, textY, Math.max(10f, w - (bx + r + 6f)), 13.5f, 0xFF1A1A1A, false, Canvas.ALIGN_LEFT);
            }
        }
    }
}
