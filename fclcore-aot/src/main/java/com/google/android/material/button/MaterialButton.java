package com.google.android.material.button;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatButton;
public class MaterialButton extends AppCompatButton {
    public MaterialButton(Context context) { super(context); }
    public MaterialButton(Context context, AttributeSet attrs) { super(context, attrs); }
    public MaterialButton(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }
    public void setIcon(Drawable icon) {}
    public void setIconResource(int iconResourceId) {}
    public void setIconTint(ColorStateList tint) {}
    public void setStrokeColor(ColorStateList color) {}
    public void setStrokeWidth(int width) {}
    public void setCornerRadius(int radius) { super.setCornerRadius(radius); }
    public void setRippleColor(ColorStateList rippleColor) {}
}
