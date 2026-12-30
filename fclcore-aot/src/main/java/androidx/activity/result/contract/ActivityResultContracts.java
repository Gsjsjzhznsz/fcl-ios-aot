package androidx.activity.result.contract;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.util.*;

public final class ActivityResultContracts {
    public static class StartActivityForResult extends ActivityResultContract<Intent, androidx.activity.result.ActivityResult> {
        @Override public Intent createIntent(Context c, Intent i) { return i; }
        @Override public androidx.activity.result.ActivityResult parseResult(int code, Intent i) { return new androidx.activity.result.ActivityResult(code, i); }
    }
    public static class RequestPermission extends ActivityResultContract<String, Boolean> {
        @Override public Intent createIntent(Context c, String i) { return new Intent(); }
        @Override public Boolean parseResult(int code, Intent i) { return true; }
    }
    public static class RequestMultiplePermissions extends ActivityResultContract<String[], Map<String, Boolean>> {
        @Override public Intent createIntent(Context c, String[] i) { return new Intent(); }
        @Override public Map<String, Boolean> parseResult(int code, Intent i) { return Collections.emptyMap(); }
    }
    public static class GetContent extends ActivityResultContract<String, Uri> {
        @Override public Intent createIntent(Context c, String i) { return new Intent(); }
        @Override public Uri parseResult(int code, Intent i) { return null; }
    }
    public static class OpenDocument extends ActivityResultContract<String[], Uri> {
        @Override public Intent createIntent(Context c, String[] i) { return new Intent(); }
        @Override public Uri parseResult(int code, Intent i) { return null; }
    }
    public static class OpenDocumentTree extends ActivityResultContract<Uri, Uri> {
        @Override public Intent createIntent(Context c, Uri i) { return new Intent(); }
        @Override public Uri parseResult(int code, Intent i) { return null; }
    }
    public static class CreateDocument extends ActivityResultContract<String, Uri> {
        public CreateDocument() {}
        public CreateDocument(String mimeType) {}
        @Override public Intent createIntent(Context c, String i) { return new Intent(); }
        @Override public Uri parseResult(int code, Intent i) { return null; }
    }
}
