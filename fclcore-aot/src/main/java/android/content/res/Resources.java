package android.content.res;

import android.view.LayoutInflater;
import com.tungsten.fcl.RMap;

public class Resources {
    public String getString(int id) {
        String name = RMap.stringToName(id);
        if (name == null) return "";
        return LayoutInflater.resolveString("@string/" + name);
    }

    public String getString(int id, Object... formatArgs) {
        String base = getString(id);
        try {
            return String.format(base, formatArgs);
        } catch (Exception e) {
            return base;
        }
    }

    public int getColor(int id) {
        String name = RMap.colorToName(id);
        if (name == null) return 0xFF000000;
        return LayoutInflater.resolveColor("@color/" + name, 0xFF000000);
    }
}
