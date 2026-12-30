package android.graphics;
import java.io.File;
public class Typeface {
    public static final int NORMAL = 0, BOLD = 1, ITALIC = 2, BOLD_ITALIC = 3;
    public static final Typeface DEFAULT = new Typeface();
    public static final Typeface DEFAULT_BOLD = new Typeface();
    public static final Typeface MONOSPACE = new Typeface();
    public static final Typeface SANS_SERIF = new Typeface();
    public static final Typeface SERIF = new Typeface();
    public static Typeface create(Typeface family, int style) { return DEFAULT; }
    public static Typeface create(String familyName, int style) { return DEFAULT; }
    public static Typeface createFromFile(File path) { return DEFAULT; }
    public static Typeface createFromFile(String path) { return DEFAULT; }
    public static Typeface defaultFromStyle(int style) { return DEFAULT; }
}
