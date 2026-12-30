package android.os;
import java.util.Locale;
public class LocaleList {
    private final Locale[] locales;
    public LocaleList(Locale... locales) { this.locales = locales; }
    public static LocaleList getDefault() { return new LocaleList(Locale.getDefault()); }
    public Locale get(int index) { return locales[index]; }
    public int size() { return locales.length; }
}
