package androidx.core.content;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Build;
import java.io.File;

public class ContextCompat {
    public static final int RECEIVER_EXPORTED = 2;
    public static final int RECEIVER_NOT_EXPORTED = 4;
    public static int getColor(Context context, int id) {
        return context != null && context.getResources() != null ? context.getResources().getColor(id) : 0xFF000000;
    }
    public static Drawable getDrawable(Context context, int id) {
        return context != null && context.getResources() != null ? context.getResources().getDrawable(id) : null;
    }
    public static ColorStateList getColorStateList(Context context, int id) {
        return ColorStateList.valueOf(getColor(context, id));
    }
    public static int checkSelfPermission(Context context, String permission) { return 0; }
    public static void startForegroundService(Context context, Intent intent) {}
    public static Intent registerReceiver(Context context, BroadcastReceiver r, IntentFilter f, int flags) { return null; }
    public static File[] getExternalFilesDirs(Context context, String type) {
        return new File[]{ context.getExternalFilesDir(type) };
    }
    public static <T> T getSystemService(Context context, Class<T> serviceClass) { return null; }
}
