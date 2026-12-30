package android.content.res;
import android.os.LocaleList;
import java.util.Locale;
public class Configuration {
    public static final int UI_MODE_NIGHT_MASK = 0x30;
    public static final int UI_MODE_NIGHT_YES = 0x20;
    public static final int UI_MODE_NIGHT_NO = 0x10;
    public static final int ORIENTATION_PORTRAIT = 1;
    public static final int ORIENTATION_LANDSCAPE = 2;
    public int uiMode = UI_MODE_NIGHT_NO;
    public int orientation = ORIENTATION_LANDSCAPE;
    public Locale locale = Locale.getDefault();
    public Configuration() {}
    public Configuration(Configuration o) { if (o != null) { uiMode = o.uiMode; orientation = o.orientation; locale = o.locale; } }
    public LocaleList getLocales() { return new LocaleList(locale); }
    public void setLocale(Locale loc) { this.locale = loc; }
    public void setLocales(LocaleList list) { if (list != null && list.size() > 0) this.locale = list.get(0); }


    public int densityDpi = 320;

}
