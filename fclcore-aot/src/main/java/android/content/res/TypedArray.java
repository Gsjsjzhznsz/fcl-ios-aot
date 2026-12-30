package android.content.res;
import android.graphics.drawable.Drawable;
public class TypedArray {
    public boolean getBoolean(int index, boolean defValue) { return defValue; }
    public int getInt(int index, int defValue) { return defValue; }
    public int getInteger(int index, int defValue) { return defValue; }
    public float getFloat(int index, float defValue) { return defValue; }
    public int getColor(int index, int defValue) { return defValue; }
    public ColorStateList getColorStateList(int index) { return null; }
    public float getDimension(int index, float defValue) { return defValue; }
    public int getDimensionPixelSize(int index, int defValue) { return defValue; }
    public int getResourceId(int index, int defValue) { return defValue; }
    public String getString(int index) { return null; }
    public CharSequence getText(int index) { return null; }
    public Drawable getDrawable(int index) { return null; }
    public boolean hasValue(int index) { return false; }
    public void recycle() {}
}
