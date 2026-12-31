package android.content.res;

import android.view.LayoutInflater;
import com.tungsten.fcl.RMap;

public class Resources {
    public String getString(int id) {
        String name = RMap.stringToName(id);
        if (name == null) return "";
        return LayoutInflater.resolveString("@string/" + name);
    }

    public String getString(int id, Object... formatArgs) {
        String base = getString(id);
        try {
            return String.format(base, formatArgs);
        } catch (Exception e) {
            return base;
        }
    }

    public int getColor(int id) {
        String name = RMap.colorToName(id);
        if (name == null) return 0xFF000000;
        return LayoutInflater.resolveColor("@color/" + name, 0xFF000000);
    }


    public static class Theme {
        public boolean resolveAttribute(int resid, android.util.TypedValue outValue, boolean resolveRefs) { return false; }
        public TypedArray obtainStyledAttributes(int[] attrs) { return new TypedArray(); }
        public TypedArray obtainStyledAttributes(android.util.AttributeSet set, int[] attrs, int defStyleAttr, int defStyleRes) { return new TypedArray(); }
    }
    private final android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
    private final Configuration configuration = new Configuration();

    public android.util.DisplayMetrics getDisplayMetrics() { return displayMetrics; }
    public Configuration getConfiguration() { return configuration; }
    public Theme newTheme() { return new Theme(); }
    
    public int getColor(int id, Theme theme) { return getColor(id); }
    public android.graphics.drawable.Drawable getDrawable(int id) {
        final String name = RMap.drawableToName(id);
        if (name != null && !name.isEmpty()) {
            if (name.startsWith("bg_") || name.startsWith("shape_") || name.startsWith("border_") || name.contains("button")) {
                android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
                gd.setCornerRadius(8f);
                return gd;
            }
            return new android.graphics.drawable.Drawable() {
                @Override
                public void draw(android.graphics.Canvas canvas) {
                    android.graphics.Rect b = getBounds();
                    if (b != null && b.width() > 0 && b.height() > 0) {
                        canvas.drawDrawable(name, b.left, b.top, b.right, b.bottom, android.graphics.Canvas.SCALE_FIT_CENTER, 0);
                    }
                }
            };
        }
        return new android.graphics.drawable.GradientDrawable();
    }
    public android.graphics.drawable.Drawable getDrawable(int id, Theme theme) { return getDrawable(id); }
    public String[] getStringArray(int id) { return new String[0]; }
    public int[] getIntArray(int id) { return new int[0]; }
    public float getDimension(int id) { return 0f; }
    public int getDimensionPixelSize(int id) { return 0; }
    public boolean getBoolean(int id) { return false; }
    public int getInteger(int id) { return 0; }
    public java.io.InputStream openRawResource(int id) { return new java.io.ByteArrayInputStream(new byte[0]); }
    public int getIdentifier(String name, String defType, String defPackage) { return 0; }
    public void updateConfiguration(Configuration config, android.util.DisplayMetrics metrics) {}
    public static Resources getSystem() { return new Resources(); }



    public String getResourceEntryName(int resid) { return String.valueOf(resid); }

}
