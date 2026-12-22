package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

public class TextView extends View {
    protected String text = "";
    protected float textSizeSp = 14f;
    protected int textColor = 0xFF0E0E0E;
    protected boolean bold = false;
    protected int align = Canvas.ALIGN_LEFT;
    protected boolean singleLine = false;

    public TextView(Context context) {
        super(context);
    }

    public void setText(String t) {
        this.text = t != null ? t : "";
        requestLayout();
    }

    public String getText() { return text; }
    public void setTextSize(float sp) { this.textSizeSp = sp; requestLayout(); }
    public void setTextColor(int argb) { this.textColor = argb; invalidate(); }
    public void setBold(boolean b) { this.bold = b; requestLayout(); }
    public void setTextAlign(int a) { this.align = a; invalidate(); }
    public void setSingleLine(boolean s) { this.singleLine = s; }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int wMode = MeasureSpec.getMode(widthMeasureSpec);
        int wSize = MeasureSpec.getSize(widthMeasureSpec);
        float textW = Canvas.measureTextWidth(text, textSizeSp, bold);
        int desiredW = (int) Math.ceil(textW) + paddingLeft + paddingRight + 4;
        int finalW = (wMode == MeasureSpec.EXACTLY) ? wSize : (wMode == MeasureSpec.AT_MOST ? Math.min(desiredW, wSize) : desiredW);

        int lineH = (int) Math.ceil(textSizeSp * 1.38f);
        int lines = 1;
        if (!singleLine && finalW > paddingLeft + paddingRight + 10) {
            int availW = finalW - paddingLeft - paddingRight;
            String[] paras = text.split("\n");
            lines = 0;
            for (String p : paras) {
                float pw = Canvas.measureTextWidth(p, textSizeSp, bold);
                lines += Math.max(1, (int) Math.ceil(pw / Math.max(1, availW)));
            }
        }
        int desiredH = lines * lineH + paddingTop + paddingBottom;
        int finalH = resolveSize(desiredH, heightMeasureSpec);
        setMeasuredDimension(finalW, finalH);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (text == null || text.isEmpty()) return;
        int availW = Math.max(1, getWidth() - paddingLeft - paddingRight);
        int lineH = (int) Math.ceil(textSizeSp * 1.38f);
        float y = paddingTop;
        if (singleLine) {
            y = paddingTop + Math.max(0, (getHeight() - paddingTop - paddingBottom - lineH) * 0.5f);
        }
        canvas.drawText(text, paddingLeft, y, availW, textSizeSp, textColor, bold, align);
    }
}
