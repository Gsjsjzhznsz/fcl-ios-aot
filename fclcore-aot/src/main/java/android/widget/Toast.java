package android.widget;

import android.content.Context;
import java.util.function.Consumer;

public class Toast {
    public static final int LENGTH_SHORT = 0;
    public static final int LENGTH_LONG = 1;

    private static Consumer<String> globalSink;
    private final String text;

    private Toast(String text) {
        this.text = text != null ? text : "";
    }

    public static void setGlobalSink(Consumer<String> sink) {
        globalSink = sink;
    }

    public static Toast makeText(Context context, CharSequence text, int duration) {
        return new Toast(text != null ? text.toString() : "");
    }

    public static Toast makeText(Context context, int resId, int duration) {
        String s = context != null ? context.getString(resId) : "";
        return new Toast(s);
    }

    public void show() {
        if (globalSink != null) globalSink.accept(text);
    }


    public void cancel() {}

}
