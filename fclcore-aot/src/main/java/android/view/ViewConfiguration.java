package android.view;
import android.content.Context;
public class ViewConfiguration {
    public static ViewConfiguration get(Context c) { return new ViewConfiguration(); }
    public int getScaledTouchSlop() { return 16; }
    public static int getLongPressTimeout() { return 500; }
    public static int getTapTimeout() { return 100; }


    public int getScaledMinimumFlingVelocity() { return 50; }
    public int getScaledMaximumFlingVelocity() { return 8000; }

}
