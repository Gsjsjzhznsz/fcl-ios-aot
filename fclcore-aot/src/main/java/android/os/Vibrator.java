package android.os;
public class Vibrator {
    public boolean hasVibrator() { return false; }
    public void vibrate(long millis) {}
    public void vibrate(VibrationEffect effect) {}
    public void cancel() {}
}
