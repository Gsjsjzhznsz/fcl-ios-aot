package android.media;
public class MediaPlayer {
    public interface OnPreparedListener { void onPrepared(MediaPlayer mp); }
    public interface OnCompletionListener { void onCompletion(MediaPlayer mp); }
    public interface OnErrorListener { boolean onError(MediaPlayer mp, int what, int extra); }
    public void setVolume(float leftVolume, float rightVolume) {}
    public void setLooping(boolean looping) { this.looping = looping; }
    public void start() {}
    public void pause() {}
    public void stop() {}
    public void release() {}
    public void seekTo(int msec) {}
    public int getCurrentPosition() { return 0; }
    public boolean isPlaying() { return false; }


    private boolean looping = false;
    public boolean isLooping() { return looping; }

}
