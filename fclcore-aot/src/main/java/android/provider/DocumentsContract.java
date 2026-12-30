package android.provider;
public final class DocumentsContract {
    public static final class Document {
        public static final String COLUMN_DOCUMENT_ID = "document_id", COLUMN_MIME_TYPE = "mime_type",
                COLUMN_DISPLAY_NAME = "_display_name", COLUMN_LAST_MODIFIED = "last_modified",
                COLUMN_FLAGS = "flags", COLUMN_SIZE = "_size", MIME_TYPE_DIR = "vnd.android.document/directory";
        public static final int FLAG_DIR_SUPPORTS_CREATE = 8, FLAG_SUPPORTS_DELETE = 4, FLAG_SUPPORTS_WRITE = 2,
                FLAG_SUPPORTS_RENAME = 64, FLAG_SUPPORTS_COPY = 128, FLAG_SUPPORTS_MOVE = 256;
    }
    public static final class Root {
        public static final String COLUMN_ROOT_ID = "root_id", COLUMN_FLAGS = "flags", COLUMN_ICON = "icon",
                COLUMN_TITLE = "title", COLUMN_SUMMARY = "summary", COLUMN_DOCUMENT_ID = "document_id",
                COLUMN_MIME_TYPES = "mime_types", COLUMN_AVAILABLE_BYTES = "available_bytes";
        public static final int FLAG_SUPPORTS_CREATE = 1, FLAG_LOCAL_ONLY = 2, FLAG_SUPPORTS_IS_CHILD = 16;
    }
}
