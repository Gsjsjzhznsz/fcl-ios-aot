package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

public class ImageView extends View {
    protected String drawableName = null;
    protected int tintColor = 0;
    protected int scaleType = Canvas.SCALE_FIT_CENTER;

    public ImageView(Context context) {
        super(context);
    }

    public void setImageDrawableName(String name) {
        this.drawableName = name;
        invalidate();
    }

    public void setImageTintColor(int argb) {
        this.tintColor = argb;
        invalidate();
    }

    public void setScaleType(int type) {
        this.scaleType = type;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredW = 24 + paddingLeft + paddingRight;
        int desiredH = 24 + paddingTop + paddingBottom;
        setMeasuredDimension(resolveSize(desiredW, widthMeasureSpec), resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (drawableName == null || drawableName.isEmpty()) return;
        int l = paddingLeft;
        int t = paddingTop;
        int r = getWidth() - paddingRight;
        int b = getHeight() - paddingBottom;
        if (r > l && b > t) {
            int tint = selected ? 0xFF4E77C1 : tintColor;
            canvas.drawDrawable(drawableName, l, t, r, b, scaleType, tint);
        }
    }
}
