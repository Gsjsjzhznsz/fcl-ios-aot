package androidx.appcompat.content.res;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
public final class AppCompatResources {
    public static Drawable getDrawable(Context context, int resId) {
        return context != null && context.getResources() != null ? context.getResources().getDrawable(resId) : null;
    }
    public static ColorStateList getColorStateList(Context context, int resId) {
        return ColorStateList.valueOf(0xFF000000);
    }
}
