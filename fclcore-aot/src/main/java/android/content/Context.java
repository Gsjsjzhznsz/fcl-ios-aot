package android.content;

import android.app.ActivityManager;
import android.content.res.Resources;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tungsten.fcl.R;
import com.tungsten.fcl.RMap;
import com.tungsten.fclauncher.utils.FCLPath;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Context {
    public static final String ACTIVITY_SERVICE = "activity";
    public static final int MODE_PRIVATE = 0;

    private static final Map<String, JsonSharedPreferences> PREFS_CACHE = new ConcurrentHashMap<>();
    private final ContentResolver resolver = new ContentResolver();
    private final ActivityManager activityManager = new ActivityManager();
    private final Resources resources = new Resources();

    public Context getApplicationContext() { return this; }
    public Resources getResources() { return resources; }
    public ContentResolver getContentResolver() { return resolver; }

    public File getFilesDir() {
        File d = new File(FCLPath.FILES_DIR);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public File getCacheDir() {
        File d = new File(FCLPath.CACHE_DIR);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public File getExternalFilesDir(String type) {
        File d = (type == null || type.isEmpty()) ? getFilesDir() : new File(getFilesDir(), type);
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public SharedPreferences getSharedPreferences(String name, int mode) {
        String key = (name == null || name.isEmpty()) ? "default" : name;
        return PREFS_CACHE.computeIfAbsent(key, k -> new JsonSharedPreferences(new File(getFilesDir(), "prefs_" + k + ".json")));
    }

    public String getString(int resId) {
        if (resId == R.string.app_version) return "1.3.5.3-ios";
        if (resId == R.string.curse_api_key) return "";
        String s = resources.getString(resId);
        return s != null ? s : "";
    }

    public String getString(int resId, Object... formatArgs) {
        return resources.getString(resId, formatArgs);
    }

    public Object getSystemService(String name) {
        if (ACTIVITY_SERVICE.equals(name)) return activityManager;
        return null;
    }

    private static final class JsonSharedPreferences implements SharedPreferences {
        private static final Gson GSON = new Gson();
        private final File file;
        private final Map<String, Object> data = new ConcurrentHashMap<>();

        JsonSharedPreferences(File file) {
            this.file = file;
            load();
        }

        private void load() {
            try {
                if (file.exists()) {
                    String json = Files.readString(file.toPath(), StandardCharsets.UTF_8);
                    Map<String, Object> map = GSON.fromJson(json, new TypeToken<Map<String, Object>>() {}.getType());
                    if (map != null) data.putAll(map);
                }
            } catch (Throwable ignored) {}
        }

        private void persist() {
            try {
                Files.writeString(file.toPath(), GSON.toJson(data), StandardCharsets.UTF_8);
            } catch (Throwable ignored) {}
        }

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String defValue) { Object v = data.get(key); return v instanceof String ? (String) v : defValue; }
        @SuppressWarnings("unchecked")
        @Override public Set<String> getStringSet(String key, Set<String> defValues) { Object v = data.get(key); return v instanceof Set ? (Set<String>) v : defValues; }
        @Override public int getInt(String key, int defValue) { Object v = data.get(key); return v instanceof Number ? ((Number) v).intValue() : defValue; }
        @Override public long getLong(String key, long defValue) { Object v = data.get(key); return v instanceof Number ? ((Number) v).longValue() : defValue; }
        @Override public float getFloat(String key, float defValue) { Object v = data.get(key); return v instanceof Number ? ((Number) v).floatValue() : defValue; }
        @Override public boolean getBoolean(String key, boolean defValue) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : defValue; }
        @Override public boolean contains(String key) { return data.containsKey(key); }

        @Override
        public Editor edit() {
            return new Editor() {
                @Override public Editor putString(String k, String v) { if (v == null) data.remove(k); else data.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { if (v == null) data.remove(k); else data.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { data.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { data.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { data.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { data.put(k, v); return this; }
                @Override public Editor remove(String k) { data.remove(k); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() { persist(); return true; }
                @Override public void apply() { persist(); }
            };
        }
    }
}
