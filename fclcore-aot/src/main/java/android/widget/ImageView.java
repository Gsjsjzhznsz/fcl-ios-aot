package android.widget;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.View;

public class ImageView extends View {
    public enum ScaleType { MATRIX, FIT_XY, FIT_START, FIT_CENTER, FIT_END, CENTER, CENTER_CROP, CENTER_INSIDE }

    protected String drawableName = null;
    protected int tintColor = 0;
    protected int nativeScaleType = Canvas.SCALE_FIT_CENTER;
    private ScaleType scaleTypeEnum = ScaleType.FIT_CENTER;
    private Drawable imageDrawable;
    private Bitmap imageBitmap;
    private ColorStateList imageTintList;

    public ImageView(Context context) { super(context); }
    public ImageView(Context context, AttributeSet attrs) { super(context, attrs); }
    public ImageView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }

    public void setImageDrawableName(String name) {
        this.drawableName = name;
        invalidate();
    }

    public void setImageTintColor(int argb) {
        this.tintColor = argb;
        invalidate();
    }

    public void setScaleType(int type) {
        this.nativeScaleType = type;
        invalidate();
    }

    public void setScaleType(ScaleType scaleType) {
        this.scaleTypeEnum = scaleType != null ? scaleType : ScaleType.FIT_CENTER;
        if (scaleType == ScaleType.FIT_XY) this.nativeScaleType = Canvas.SCALE_FIT_XY;
        else if (scaleType == ScaleType.CENTER_CROP) this.nativeScaleType = Canvas.SCALE_CENTER_CROP;
        else this.nativeScaleType = Canvas.SCALE_FIT_CENTER;
        invalidate();
    }

    public ScaleType getScaleType() { return scaleTypeEnum; }

    public void setImageDrawable(Drawable drawable) {
        this.imageDrawable = drawable;
        if (drawable instanceof BitmapDrawable) {
            this.imageBitmap = ((BitmapDrawable) drawable).getBitmap();
        }
        invalidate();
    }

    public Drawable getDrawable() { return imageDrawable; }

    public void setImageBitmap(Bitmap bm) {
        this.imageBitmap = bm;
        this.imageDrawable = bm != null ? new BitmapDrawable(bm) : null;
        invalidate();
    }

    public void setImageResource(int resId) {
        String name = com.tungsten.fcl.RMap.drawableToName(resId);
        if (name != null) {
            setImageDrawableName(name);
        } else if (getContext() != null && getContext().getResources() != null) {
            setImageDrawable(getContext().getResources().getDrawable(resId));
        }
    }

    public void setImageURI(Uri uri) { invalidate(); }
    public void setImageTintList(ColorStateList tint) {
        this.imageTintList = tint;
        if (tint != null) this.tintColor = tint.getDefaultColor();
        invalidate();
    }
    public ColorStateList getImageTintList() { return imageTintList; }
    public void setColorFilter(int color) { this.tintColor = color; invalidate(); }
    public void setColorFilter(int color, PorterDuff.Mode mode) { this.tintColor = color; invalidate(); }
    public void setColorFilter(ColorFilter cf) {}
    public void clearColorFilter() { this.tintColor = 0; invalidate(); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredW = 24 + paddingLeft + paddingRight;
        int desiredH = 24 + paddingTop + paddingBottom;
        setMeasuredDimension(resolveSize(desiredW, widthMeasureSpec), resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int l = paddingLeft;
        int t = paddingTop;
        int r = getWidth() - paddingRight;
        int b = getHeight() - paddingBottom;
        if (r <= l || b <= t) return;
        if (selected && (getClass().getSimpleName().contains("Menu") || (stringId != null && stringId.endsWith("Menu")))) {
            canvas.drawRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 8f, 8f, 0x38FFFFFF);
        }
        if (drawableName != null && !drawableName.isEmpty()) {
            int tint = selected ? 0xFF4E77C1 : tintColor;
            canvas.drawDrawable(drawableName, l, t, r, b, nativeScaleType, tint);
        } else if (imageDrawable != null) {
            imageDrawable.setBounds(l, t, r, b);
            imageDrawable.draw(canvas);
        }
    }
}
