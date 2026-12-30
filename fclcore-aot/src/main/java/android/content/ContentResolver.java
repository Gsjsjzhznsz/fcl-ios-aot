package android.content;
import android.net.Uri;
import java.io.*;
public class ContentResolver {
    public InputStream openInputStream(Uri uri) throws FileNotFoundException {
        return new FileInputStream(uri.toString());
    }


    public static final String SCHEME_CONTENT = "content";
    public static final String SCHEME_FILE = "file";
    public android.database.Cursor query(android.net.Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) { return null; }
    public String getType(android.net.Uri uri) { return "application/octet-stream"; }
    public void takePersistableUriPermission(android.net.Uri uri, int modeFlags) {}

}
