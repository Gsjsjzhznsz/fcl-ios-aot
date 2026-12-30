package android.provider;
import android.content.ContentProvider;
import android.database.Cursor;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import java.io.FileNotFoundException;
public abstract class DocumentsProvider extends ContentProvider {
    public abstract Cursor queryRoots(String[] projection) throws FileNotFoundException;
    public abstract Cursor queryDocument(String documentId, String[] projection) throws FileNotFoundException;
    public abstract Cursor queryChildDocuments(String parentDocumentId, String[] projection, String sortOrder) throws FileNotFoundException;
    public abstract ParcelFileDescriptor openDocument(String documentId, String mode, CancellationSignal signal) throws FileNotFoundException;
    public boolean isChildDocument(String parentDocumentId, String documentId) { return false; }
    public String createDocument(String parentDocumentId, String mimeType, String displayName) throws FileNotFoundException { return ""; }
    public void deleteDocument(String documentId) throws FileNotFoundException {}
    public String renameDocument(String documentId, String displayName) throws FileNotFoundException { return documentId; }


    public void removeDocument(String documentId, String parentDocumentId) throws java.io.FileNotFoundException {}
    public String moveDocument(String sourceDocumentId, String sourceParentDocumentId, String targetParentDocumentId) throws java.io.FileNotFoundException { return sourceDocumentId; }
    public String getDocumentType(String documentId) throws java.io.FileNotFoundException { return "application/octet-stream"; }
    

}
