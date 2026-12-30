package android.content;
import android.database.Cursor;
import android.net.Uri;
public abstract class ContentProvider {
    private Context context;
    public Context getContext() { return context; }
    public boolean onCreate() { return true; }
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) { return null; }
    public String getType(Uri uri) { return null; }
    public Uri insert(Uri uri, ContentValues values) { return null; }
    public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }


    public void attachInfo(Context context, android.content.pm.ProviderInfo info) {}
    public android.os.Bundle call(String method, String arg, android.os.Bundle extras) { return null; }

}
