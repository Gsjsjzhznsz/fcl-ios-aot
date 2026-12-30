package android.hardware.lights;
public class LightState {
    public static class Builder {
        public Builder setColor(int color) { return this; }
        public LightState build() { return new LightState(); }
    }
}
