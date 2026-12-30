package android.os;
import java.io.Serializable;
import java.util.*;
public class Bundle implements Parcelable {
    private final Map<String, Object> map = new HashMap<>();
    public void putString(String k, String v) { map.put(k, v); }
    public String getString(String k) { Object v = map.get(k); return v instanceof String ? (String) v : null; }
    public String getString(String k, String def) { String v = getString(k); return v != null ? v : def; }
    public void putInt(String k, int v) { map.put(k, v); }
    public int getInt(String k) { return getInt(k, 0); }
    public int getInt(String k, int def) { Object v = map.get(k); return v instanceof Number ? ((Number) v).intValue() : def; }
    public void putLong(String k, long v) { map.put(k, v); }
    public long getLong(String k, long def) { Object v = map.get(k); return v instanceof Number ? ((Number) v).longValue() : def; }
    public void putBoolean(String k, boolean v) { map.put(k, v); }
    public boolean getBoolean(String k) { return getBoolean(k, false); }
    public boolean getBoolean(String k, boolean def) { Object v = map.get(k); return v instanceof Boolean ? (Boolean) v : def; }
    public void putSerializable(String k, Serializable v) { map.put(k, v); }
    public Serializable getSerializable(String k) { Object v = map.get(k); return v instanceof Serializable ? (Serializable) v : null; }
    public void putParcelable(String k, Parcelable v) { map.put(k, v); }
    @SuppressWarnings("unchecked") public <T extends Parcelable> T getParcelable(String k) { return (T) map.get(k); }
    public boolean containsKey(String k) { return map.containsKey(k); }


    public void putFloat(String k, float v) { map.put(k, v); }
    public float getFloat(String k, float def) { Object v = map.get(k); return v instanceof Number ? ((Number) v).floatValue() : def; }



    public long getLong(String k) { return getLong(k, 0L); }
    public float getFloat(String k) { return getFloat(k, 0f); }
    public double getDouble(String k, double def) { return def; }
    public double getDouble(String k) { return 0.0; }



    @Override public int describeContents() { return 0; }
    @Override public void writeToParcel(Parcel dest, int flags) {}
    public Object get(String key) { return map.get(key); }
    public void put(String key, Object value) { map.put(key, value); }

}
