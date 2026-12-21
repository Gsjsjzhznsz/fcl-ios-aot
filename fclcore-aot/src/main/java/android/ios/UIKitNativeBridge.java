package android.ios;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Native JNI bridge connecting Java android.view.* / FCLCore directly to iOS UIKit
 * and OpenGL ES (ANGLE) / Vulkan (MoltenVK) backends inside the same process.
 */
public final class UIKitNativeBridge {
    public static final int VIEW_TYPE_CONTAINER = 0;
    public static final int VIEW_TYPE_TEXT = 1;
    public static final int VIEW_TYPE_BUTTON = 2;
    public static final int VIEW_TYPE_IMAGE = 3;

    public static final int GRAPHICS_BACKEND_GLES = 0;   // OpenGL ES via ANGLE (libEGL / libGLESv2)
    public static final int GRAPHICS_BACKEND_VULKAN = 1; // Vulkan via MoltenVK ICD

    private static final AtomicInteger NEXT_CALLBACK_ID = new AtomicInteger(1);
    private static final Map<Integer, Runnable> CLICK_CALLBACKS = new ConcurrentHashMap<>();

    private UIKitNativeBridge() {}

    public static int registerClickCallback(Runnable action) {
        int id = NEXT_CALLBACK_ID.getAndIncrement();
        CLICK_CALLBACKS.put(id, action);
        return id;
    }

    /** Called back from iOS UIKit main thread via JNI when a native UIView/UIButton is tapped. */
    public static void dispatchClickFromNative(int callbackId) {
        Runnable r = CLICK_CALLBACKS.get(callbackId);
        if (r != null) {
            r.run();
        }
    }

    public static native long nGetRootContainerHandle();
    public static native long nCreateView(int viewType);
    public static native void nAddSubview(long parentHandle, long childHandle);
    public static native void nRemoveFromSuperview(long handle);
    public static native void nSetFrame(long handle, float x, float y, float w, float h);
    public static native void nSetBackgroundColor(long handle, int argb);
    public static native void nSetText(long handle, String text);
    public static native void nSetVisibility(long handle, boolean hidden);
    public static native void nBindClickCallback(long handle, int callbackId);
    public static native boolean nPrepareGraphicsBackend(int backendType);
    public static native void nLog(String tag, String message);
}
