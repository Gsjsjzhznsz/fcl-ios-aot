package android.media;
import android.content.Context;
import android.net.Uri;
public class MediaMetadataRetriever implements AutoCloseable {
    public static final int METADATA_KEY_MIMETYPE = 12, METADATA_KEY_DURATION = 9, METADATA_KEY_VIDEO_WIDTH = 18, METADATA_KEY_VIDEO_HEIGHT = 19;
    public void setDataSource(String path) {}
    public void setDataSource(Context context, Uri uri) {}
    public String extractMetadata(int keyCode) { return null; }
    public void release() {}
    @Override public void close() { release(); }
}
