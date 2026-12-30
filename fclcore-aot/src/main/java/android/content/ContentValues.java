package android.content;
import java.util.*;
public class ContentValues {
    private final Map<String, Object> map = new HashMap<>();
    public void put(String k, String v) { map.put(k, v); }
    public void put(String k, Integer v) { map.put(k, v); }
    public void put(String k, Long v) { map.put(k, v); }
    public String getAsString(String k) { Object v = map.get(k); return v != null ? v.toString() : null; }
}
