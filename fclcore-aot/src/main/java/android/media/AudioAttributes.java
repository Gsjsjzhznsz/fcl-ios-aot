package android.media;
public class AudioAttributes {
    public static final int USAGE_GAME = 14, USAGE_MEDIA = 1, CONTENT_TYPE_SONIFICATION = 4, CONTENT_TYPE_MUSIC = 2;
    public static class Builder {
        public Builder setUsage(int usage) { return this; }
        public Builder setContentType(int type) { return this; }
        public AudioAttributes build() { return new AudioAttributes(); }
    }
}
