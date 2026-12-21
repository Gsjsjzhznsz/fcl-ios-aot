package android.view;

import android.content.Context;
import android.ios.UIKitNativeBridge;

public class View {
    public static final int VISIBLE = 0x00000000;
    public static final int INVISIBLE = 0x00000004;
    public static final int GONE = 0x00000008;

    protected final Context context;
    protected long nativeHandle;
    protected int id = -1;
    protected int visibility = VISIBLE;
    protected OnClickListener onClickListener;

    public interface OnClickListener {
        void onClick(View v);
    }

    public View(Context context) {
        this(context, UIKitNativeBridge.VIEW_TYPE_CONTAINER);
    }

    protected View(Context context, int nativeViewType) {
        this.context = context;
        try {
            this.nativeHandle = UIKitNativeBridge.nCreateView(nativeViewType);
        } catch (UnsatisfiedLinkError ignored) {
            this.nativeHandle = 0L;
        }
    }

    protected View(Context context, long existingNativeHandle) {
        this.context = context;
        this.nativeHandle = existingNativeHandle;
    }

    public Context getContext() {
        return context;
    }

    public long getNativeHandle() {
        return nativeHandle;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setBackgroundColor(int argb) {
        if (nativeHandle != 0L) {
            UIKitNativeBridge.nSetBackgroundColor(nativeHandle, argb);
        }
    }

    public void setVisibility(int visibility) {
        this.visibility = visibility;
        if (nativeHandle != 0L) {
            UIKitNativeBridge.nSetVisibility(nativeHandle, visibility != VISIBLE);
        }
    }

    public int getVisibility() {
        return visibility;
    }

    public void layout(int l, int t, int r, int b) {
        if (nativeHandle != 0L) {
            UIKitNativeBridge.nSetFrame(nativeHandle, l, t, Math.max(0, r - l), Math.max(0, b - t));
        }
    }

    public void setOnClickListener(OnClickListener listener) {
        this.onClickListener = listener;
        if (nativeHandle != 0L && listener != null) {
            int cbId = UIKitNativeBridge.registerClickCallback(() -> listener.onClick(this));
            UIKitNativeBridge.nBindClickCallback(nativeHandle, cbId);
        }
    }

    public void invalidate() {}
    public void requestLayout() {}
}
