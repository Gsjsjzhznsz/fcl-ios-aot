package android.view;
import android.content.Context;
public class PointerIcon {
    public static final int TYPE_NULL = 0, TYPE_ARROW = 1000;
    public static PointerIcon getSystemIcon(Context c, int type) { return new PointerIcon(); }
}
