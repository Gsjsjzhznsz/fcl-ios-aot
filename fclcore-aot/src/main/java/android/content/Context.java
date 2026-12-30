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

    public static File getIosDataRoot() {
        String prop = System.getProperty("fcl.ios.data_dir");
        if (prop != null && !prop.isEmpty()) {
            File d = new File(prop);
            if (!d.exists()) d.mkdirs();
            return d;
        }
        String home = System.getProperty("user.home", "/tmp");
        File docs = new File(home, "Documents/FCL");
        if (!docs.exists()) docs.mkdirs();
        return docs;
    }

    public File getFilesDir() {
        File d = new File(getIosDataRoot(), "files");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public File getCacheDir() {
        File d = new File(getIosDataRoot(), "cache");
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


    public static final String CLIPBOARD_SERVICE = "clipboard";
    public static final String WINDOW_SERVICE = "window";
    public static final String INPUT_METHOD_SERVICE = "input_method";
    public static final String DISPLAY_SERVICE = "display";
    public static final String SENSOR_SERVICE = "sensor";
    public static final String AUDIO_SERVICE = "audio";
    public static final String VIBRATOR_SERVICE = "vibrator";
    public static final String VIBRATOR_MANAGER_SERVICE = "vibrator_manager";
    public static final String CONNECTIVITY_SERVICE = "connectivity";
    public static final String WIFI_SERVICE = "wifi";
    public static final String NOTIFICATION_SERVICE = "notification";
    public static final String POWER_SERVICE = "power";
    public static final String INPUT_SERVICE = "input";
    public static final String USB_SERVICE = "usb";
    public static final String BLUETOOTH_SERVICE = "bluetooth";
    public static final String LAYOUT_INFLATER_SERVICE = "layout_inflater";

    private final android.content.pm.PackageManager pm = new android.content.pm.PackageManager();
    private final android.content.pm.ApplicationInfo appInfo = new android.content.pm.ApplicationInfo();
    private final android.content.res.AssetManager assetManager = new android.content.res.AssetManager();

    public String getPackageName() { return "com.tungsten.fcl"; }
    public android.content.pm.PackageManager getPackageManager() { return pm; }
    public android.content.pm.ApplicationInfo getApplicationInfo() { return appInfo; }
    public android.content.res.AssetManager getAssets() { return assetManager; }
    public android.content.res.Resources.Theme getTheme() { return getResources().newTheme(); }
    public android.content.res.TypedArray obtainStyledAttributes(int[] attrs) { return new android.content.res.TypedArray(); }
    public android.content.res.TypedArray obtainStyledAttributes(android.util.AttributeSet set, int[] attrs) { return new android.content.res.TypedArray(); }
    public android.content.res.TypedArray obtainStyledAttributes(android.util.AttributeSet set, int[] attrs, int defStyleAttr, int defStyleRes) { return new android.content.res.TypedArray(); }
    public void startActivity(Intent intent) {}
    public void sendBroadcast(Intent intent) {}
    public Intent registerReceiver(BroadcastReceiver r, IntentFilter f) { return null; }
    public Intent registerReceiver(BroadcastReceiver r, IntentFilter f, int flags) { return null; }
    public void unregisterReceiver(BroadcastReceiver r) {}
    public ComponentName startService(Intent service) { return null; }
    public boolean stopService(Intent service) { return true; }
    public File getExternalCacheDir() { return getCacheDir(); }
    public File getDir(String name, int mode) { File d = new File(getFilesDir(), name); d.mkdirs(); return d; }
    public File getDatabasePath(String name) { return new File(getFilesDir(), name); }
    public int getColor(int id) { return getResources().getColor(id); }
    public android.graphics.drawable.Drawable getDrawable(int id) { return getResources().getDrawable(id); }
    public android.content.res.ColorStateList getColorStateList(int id) { return android.content.res.ColorStateList.valueOf(getColor(id)); }
    public Context createConfigurationContext(android.content.res.Configuration overrideConfig) { return this; }
    public int checkSelfPermission(String permission) { return 0; }



    @SuppressWarnings("unchecked")
    public <T> T getSystemService(Class<T> serviceClass) {
        if (serviceClass == android.net.ConnectivityManager.class) return (T) new android.net.ConnectivityManager();
        if (serviceClass == android.view.inputmethod.InputMethodManager.class) return (T) new android.view.inputmethod.InputMethodManager();
        if (serviceClass == android.content.ClipboardManager.class) return (T) new android.content.ClipboardManager();
        if (serviceClass == android.app.NotificationManager.class) return (T) new android.app.NotificationManager();
        if (serviceClass == android.os.Vibrator.class) return (T) new android.os.Vibrator();
        if (serviceClass == android.os.VibratorManager.class) return (T) new android.os.VibratorManager();
        if (serviceClass == android.os.PowerManager.class) return (T) new android.os.PowerManager();
        return null;
    }



    public ComponentName startForegroundService(Intent service) { return null; }



    public android.content.res.TypedArray obtainStyledAttributes(int resid, int[] attrs) {
        return new android.content.res.TypedArray();
    }

}
