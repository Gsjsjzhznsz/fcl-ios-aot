package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.View;

public class TextView extends View {
    protected String text = "";
    protected float textSizeSp = 14f;
    protected int textColor = 0xFF16181D;
    protected boolean bold = false;
    protected int align = Canvas.ALIGN_LEFT;
    protected boolean singleLine = false;

    public TextView(Context context) {
        super(context);
    }

    public void setText(CharSequence cs) {
        String t = cs != null ? cs.toString() : "";
        this.text = t != null ? t : "";
        requestLayout();
    }

    public CharSequence getText() { return text; }
    public void setTextSize(float sp) { this.textSizeSp = sp; requestLayout(); }
    public void setTextColor(int argb) { this.textColor = argb; this.mTextColors = android.content.res.ColorStateList.valueOf(argb); invalidate(); }
    public void setBold(boolean b) { this.bold = b; requestLayout(); }
    public void setTextAlign(int a) { this.align = a; invalidate(); }
    public void setSingleLine(boolean s) { this.singleLine = s; requestLayout(); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int wMode = MeasureSpec.getMode(widthMeasureSpec);
        int wSize = MeasureSpec.getSize(widthMeasureSpec);
        String measureStr = (text != null && !text.isEmpty()) ? text : (hintText != null ? hintText.toString() : "");
        float textW = Canvas.measureTextWidth(measureStr, textSizeSp, bold);
        int desiredW = (int) Math.ceil(textW) + paddingLeft + paddingRight + 4;
        int finalW = (wMode == MeasureSpec.EXACTLY) ? wSize : (wMode == MeasureSpec.AT_MOST ? Math.min(desiredW, wSize) : desiredW);
        finalW = Math.max(finalW, getMinimumWidth());

        int lineH = (int) Math.ceil(textSizeSp * 1.4f);
        int lines = 1;
        if (!singleLine && !measureStr.isEmpty() && finalW > paddingLeft + paddingRight + 10) {
            int availW = finalW - paddingLeft - paddingRight;
            String[] paras = measureStr.split("\n", -1);
            lines = 0;
            for (String p : paras) {
                if (p.isEmpty()) { lines += 1; continue; }
                float pw = Canvas.measureTextWidth(p, textSizeSp, bold);
                lines += Math.max(1, (int) Math.ceil(pw / Math.max(1, availW)));
            }
            if (mMaxLines > 0 && lines > mMaxLines) lines = mMaxLines;
        }
        int desiredH = Math.max(lines * lineH + paddingTop + paddingBottom, getMinimumHeight());
        int finalH = resolveSize(desiredH, heightMeasureSpec);
        setMeasuredDimension(finalW, finalH);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        String drawStr = text;
        int drawCol = textColor;
        if (drawStr == null || drawStr.isEmpty()) {
            if (hintText != null && hintText.length() > 0 && this instanceof EditText) {
                drawStr = hintText.toString();
                drawCol = 0xFF8C929C;
            } else {
                return;
            }
        }
        int availW = Math.max(1, getWidth() - paddingLeft - paddingRight);
        int availH = Math.max(1, getHeight() - paddingTop - paddingBottom);
        int lineH = (int) Math.ceil(textSizeSp * 1.4f);
        float y = paddingTop;
        boolean centerV = singleLine
                || ((mGravity & Gravity.CENTER_VERTICAL) == Gravity.CENTER_VERTICAL)
                || (mGravity == Gravity.CENTER);
        if (centerV) {
            int estLines = 1;
            if (!singleLine) {
                String[] paras = drawStr.split("\n", -1);
                estLines = 0;
                for (String p : paras) {
                    if (p.isEmpty()) { estLines += 1; continue; }
                    estLines += Math.max(1, (int) Math.ceil(Canvas.measureTextWidth(p, textSizeSp, bold) / Math.max(1, availW)));
                }
            }
            float blockH = estLines * lineH;
            y = paddingTop + Math.max(0f, (availH - blockH) * 0.5f);
        } else if ((mGravity & Gravity.BOTTOM) == Gravity.BOTTOM && (mGravity & Gravity.TOP) == 0) {
            y = paddingTop + Math.max(0f, availH - lineH);
        }
        canvas.drawText(drawStr, paddingLeft, y, availW, textSizeSp, drawCol, bold, align);
    }

    public interface OnEditorActionListener {
        boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event);
    }
    private final android.graphics.Paint textPaint = new android.graphics.Paint();
    protected CharSequence hintText = "";

    public TextView(Context context, android.util.AttributeSet attrs) { super(context, attrs); }
    public TextView(Context context, android.util.AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }

    public void setText(int resId) {
        String s = getContext() != null ? getContext().getString(resId) : "";
        setText(s != null ? s : "");
    }
    public void setTextSize(int unit, float size) { setTextSize(size); }
    public void setTextColor(android.content.res.ColorStateList colors) {
        if (colors != null) setTextColor(colors.getDefaultColor());
    }
    public void setTypeface(android.graphics.Typeface tf) { this.mTypeface = tf; }
    public void setTypeface(android.graphics.Typeface tf, int style) {
        this.mTypeface = tf;
        if ((style & android.graphics.Typeface.BOLD) != 0) setBold(true);
    }
    public void setGravity(int gravity) {
        this.mGravity = gravity;
        if ((gravity & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL || gravity == Gravity.CENTER) {
            this.align = Canvas.ALIGN_CENTER;
        } else if ((gravity & Gravity.END) == Gravity.END || (gravity & Gravity.RIGHT) == Gravity.RIGHT) {
            this.align = Canvas.ALIGN_RIGHT;
        } else if ((gravity & Gravity.START) == Gravity.START || (gravity & Gravity.LEFT) == Gravity.LEFT) {
            this.align = Canvas.ALIGN_LEFT;
        }
        invalidate();
    }
    public void setMaxLines(int maxLines) { this.mMaxLines = maxLines; requestLayout(); }
    public void setLines(int lines) { this.mMaxLines = lines; }
    public void setSingleLine() { setSingleLine(true); }

    public void setEllipsize(android.text.TextUtils.TruncateAt where) { this.mEllipsize = where; }
    public void setMovementMethod(Object movement) {}
    public void setAutoLinkMask(int mask) {}
    public void setCompoundDrawables(android.graphics.drawable.Drawable l, android.graphics.drawable.Drawable t, android.graphics.drawable.Drawable r, android.graphics.drawable.Drawable b) {}
    public void setCompoundDrawablesWithIntrinsicBounds(int l, int t, int r, int b) {}
    public void setCompoundDrawablesWithIntrinsicBounds(android.graphics.drawable.Drawable l, android.graphics.drawable.Drawable t, android.graphics.drawable.Drawable r, android.graphics.drawable.Drawable b) {}
    public void setCompoundDrawablePadding(int pad) { this.mCompoundDrawablePadding = pad; }
    public android.graphics.Paint getPaint() { return textPaint; }
    public void setHint(CharSequence hint) { this.hintText = hint != null ? hint : ""; invalidate(); }
    public void setHint(int resid) { this.hintText = getContext() != null ? getContext().getString(resid) : ""; invalidate(); }
    public CharSequence getHint() { return hintText; }
    public void setHintTextColor(int color) {}
    public void setAllCaps(boolean allCaps) {}
    public void setTextIsSelectable(boolean selectable) {}
    public void setLineSpacing(float add, float mult) {}
    public void append(CharSequence text) {
        CharSequence cur = getText();
        setText((cur != null ? cur.toString() : "") + (text != null ? text.toString() : ""));
    }
    public void setLinksClickable(boolean b) {}
    public void setError(CharSequence error) { this.mError = error; }
    public int getCurrentTextColor() { return textColor; }

    public float getTextSize() { return textSizeSp; }
    public int getGravity() { return mGravity; }
    public int getLineCount() { return 1; }
    public int getLineHeight() { return (int) Math.ceil(textSizeSp * 1.4f); }
    public void setIncludeFontPadding(boolean includepad) {}
    public void setTextAppearance(int resId) {}
    public void setTextAppearance(Context c, int resId) {}

    private android.graphics.Typeface mTypeface = android.graphics.Typeface.DEFAULT;
    public android.graphics.Typeface getTypeface() { return mTypeface; }
    public void setCompoundDrawablesRelative(android.graphics.drawable.Drawable s, android.graphics.drawable.Drawable t, android.graphics.drawable.Drawable e, android.graphics.drawable.Drawable b) {}
    public void setCompoundDrawablesRelativeWithIntrinsicBounds(int s, int t, int e, int b) {}
    public void setCompoundDrawablesRelativeWithIntrinsicBounds(android.graphics.drawable.Drawable s, android.graphics.drawable.Drawable t, android.graphics.drawable.Drawable e, android.graphics.drawable.Drawable b) {}

    private android.text.TextUtils.TruncateAt mEllipsize;
    private int mCompoundDrawablePadding = 0;
    private android.content.res.ColorStateList mTextColors = android.content.res.ColorStateList.valueOf(0xFF16181D);
    private android.graphics.drawable.Drawable[] mCompoundDrawables = new android.graphics.drawable.Drawable[4];
    private android.graphics.drawable.Drawable mTextCursorDrawable;
    private android.text.InputFilter[] mFilters = new android.text.InputFilter[0];

    public android.text.TextUtils.TruncateAt getEllipsize() { return mEllipsize; }
    public int getCompoundDrawablePadding() { return mCompoundDrawablePadding; }
    public android.content.res.ColorStateList getTextColors() { return mTextColors; }
    public android.graphics.drawable.Drawable[] getCompoundDrawables() { return mCompoundDrawables; }
    public android.graphics.drawable.Drawable[] getCompoundDrawablesRelative() { return mCompoundDrawables; }
    public android.graphics.drawable.Drawable getTextCursorDrawable() { return mTextCursorDrawable; }
    public void setTextCursorDrawable(android.graphics.drawable.Drawable d) { this.mTextCursorDrawable = d; }
    public android.text.InputFilter[] getFilters() { return mFilters; }
    public void setFilters(android.text.InputFilter[] filters) { this.mFilters = filters; }

    public enum BufferType { NORMAL, SPANNABLE, EDITABLE }
    private int mMaxLines = Integer.MAX_VALUE;
    private int mGravity = Gravity.START | Gravity.TOP;
    private CharSequence mError;
    private int mInputType = 1;
    public int getMaxLines() { return mMaxLines; }
    public void setText(CharSequence text, BufferType type) { setText(text); }
    public CharSequence getError() { return mError; }
    public int getInputType() { return mInputType; }
    public void setInputType(int type) { this.mInputType = type; }

    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {}
    public void setCompoundDrawableTintList(android.content.res.ColorStateList tint) {}

    public void setMinWidth(int minPixels) { setMinimumWidth(minPixels); }
    public void setMinHeight(int minPixels) { setMinimumHeight(minPixels); }
    public void setLinkTextColor(int color) {}
    public void setKeyListener(android.text.method.KeyListener input) {}
}
