package android.content.res;
import java.io.*;
public class AssetManager {
    public InputStream open(String fileName) throws IOException { throw new FileNotFoundException(fileName); }
    public String[] list(String path) throws IOException { return new String[0]; }
}
