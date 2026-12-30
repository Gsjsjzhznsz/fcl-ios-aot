package org.json;
import java.util.*;
public class JSONObject {
    private final Map<String, Object> map = new LinkedHashMap<>();
    public JSONObject() {}
    public JSONObject(String json) {}
    public JSONObject put(String name, Object value) { map.put(name, value); return this; }
    public String optString(String name) { return optString(name, ""); }
    public String optString(String name, String fallback) { Object v = map.get(name); return v != null ? v.toString() : fallback; }
    public String getString(String name) { return optString(name, ""); }
    public int optInt(String name, int fallback) { Object v = map.get(name); return v instanceof Number ? ((Number)v).intValue() : fallback; }
    public boolean optBoolean(String name, boolean fallback) { Object v = map.get(name); return v instanceof Boolean ? (Boolean)v : fallback; }
    public boolean has(String name) { return map.containsKey(name); }
    @Override public String toString() { return new com.google.gson.Gson().toJson(map); }


    public boolean getBoolean(String name) { return optBoolean(name, false); }
    public int getInt(String name) { return optInt(name, 0); }



    public Object remove(String name) { return map.remove(name); }

}
