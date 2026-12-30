package android.hardware.lights;
import java.util.Collections;
import java.util.List;
public class LightsManager {
    public static class LightsSession implements AutoCloseable {
        public void requestLights(LightsRequest request) {}
        @Override public void close() {}
    }
    public List<Light> getLights() { return Collections.emptyList(); }
    public LightsSession openSession() { return new LightsSession(); }
}
