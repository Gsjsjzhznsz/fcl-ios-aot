package android.hardware;
public class SensorEvent {
    public final float[] values = new float[4];
    public Sensor sensor;
    public int accuracy;
    public long timestamp;
}
