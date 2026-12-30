package android.webkit;
public class MimeTypeMap {
    private static final MimeTypeMap INST = new MimeTypeMap();
    public static MimeTypeMap getSingleton() { return INST; }
    public String getMimeTypeFromExtension(String ext) { return "application/octet-stream"; }
    public static String getFileExtensionFromUrl(String url) {
        if (url == null) return "";
        int dot = url.lastIndexOf('.');
        return dot >= 0 ? url.substring(dot + 1) : "";
    }
}
