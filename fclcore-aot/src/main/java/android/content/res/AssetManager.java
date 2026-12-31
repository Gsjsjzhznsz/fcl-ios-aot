package android.content.res;
import java.io.*;

public class AssetManager {
    public InputStream open(String fileName) throws IOException {
        if (fileName == null) throw new FileNotFoundException("null");
        String norm = fileName.startsWith("/") ? fileName.substring(1) : fileName;
        InputStream is = AssetManager.class.getResourceAsStream("/assets/" + norm);
        if (is != null) return is;
        throw new FileNotFoundException(fileName);
    }
    public String[] list(String path) throws IOException { return new String[0]; }
}
