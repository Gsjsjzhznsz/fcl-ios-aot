package android.widget;
import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.SurfaceView;
public class VideoView extends SurfaceView {
    private int position = 0;
    public VideoView(Context c) { super(c); }
    public VideoView(Context c, AttributeSet a) { super(c, a); }
    public void setVideoURI(Uri uri) {}
    public void setVideoPath(String path) {}
    public void start() {}
    public void pause() {}
    public void resume() {}
    public void stopPlayback() {}
    public boolean isPlaying() { return false; }
    public int getCurrentPosition() { return position; }
    public void seekTo(int msec) { this.position = msec; }
    public void setOnPreparedListener(MediaPlayer.OnPreparedListener l) {}
    public void setOnCompletionListener(MediaPlayer.OnCompletionListener l) {}
    public void setOnErrorListener(MediaPlayer.OnErrorListener l) {}
}
