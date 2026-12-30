package android.hardware.lights;
public class LightsRequest {
    public static class Builder {
        public Builder addLight(Light light, LightState state) { return this; }
        public LightsRequest build() { return new LightsRequest(); }
    }
}
