package android.hardware.input;
import android.os.Handler;
public class InputManager {
    public interface InputDeviceListener {
        void onInputDeviceAdded(int deviceId);
        void onInputDeviceRemoved(int deviceId);
        void onInputDeviceChanged(int deviceId);
    }
    public int[] getInputDeviceIds() { return new int[0]; }
    public void registerInputDeviceListener(InputDeviceListener l, Handler h) {}
    public void unregisterInputDeviceListener(InputDeviceListener l) {}
}
