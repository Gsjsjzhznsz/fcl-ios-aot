package android.view;

import android.content.Context;
import android.ios.UIKitNativeBridge;
import java.util.ArrayList;
import java.util.List;

public class ViewGroup extends View {
    private final List<View> children = new ArrayList<>();

    public ViewGroup(Context context) {
        super(context, UIKitNativeBridge.VIEW_TYPE_CONTAINER);
    }

    protected ViewGroup(Context context, long existingNativeHandle) {
        super(context, existingNativeHandle);
    }

    public void addView(View child) {
        if (child == null) return;
        children.add(child);
        if (nativeHandle != 0L && child.getNativeHandle() != 0L) {
            UIKitNativeBridge.nAddSubview(nativeHandle, child.getNativeHandle());
        }
    }

    public void removeView(View child) {
        if (child == null) return;
        children.remove(child);
        if (child.getNativeHandle() != 0L) {
            UIKitNativeBridge.nRemoveFromSuperview(child.getNativeHandle());
        }
    }

    public void removeAllViews() {
        for (View child : new ArrayList<>(children)) {
            removeView(child);
        }
    }

    public int getChildCount() {
        return children.size();
    }

    public View getChildAt(int index) {
        return children.get(index);
    }
}
