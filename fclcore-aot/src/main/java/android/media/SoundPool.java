package android.media;
import android.content.Context;
public class SoundPool {
    public interface OnLoadCompleteListener { void onLoadComplete(SoundPool sp, int sampleId, int status); }
    public static class Builder {
        public Builder setMaxStreams(int maxStreams) { return this; }
        public Builder setAudioAttributes(AudioAttributes attrs) { return this; }
        public SoundPool build() { return new SoundPool(); }
    }
    public int load(Context context, int resId, int priority) { return 1; }
    public int load(String path, int priority) { return 1; }
    public int play(int soundID, float leftVol, float rightVol, int priority, int loop, float rate) { return 1; }
    public void setOnLoadCompleteListener(OnLoadCompleteListener l) {}
    public void release() {}
}
