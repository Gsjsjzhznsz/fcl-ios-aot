package org.libsdl.app;
import android.content.Context;
public class HIDDeviceManager {
    public static HIDDeviceManager acquire(Context context) { return new HIDDeviceManager(); }
    public static void release(HIDDeviceManager manager) {}
}
