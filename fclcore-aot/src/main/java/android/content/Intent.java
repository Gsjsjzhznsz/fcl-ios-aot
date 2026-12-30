package android.content;
import android.net.Uri;
import android.os.Bundle;
import java.io.Serializable;
import java.util.*;

public class Intent {
    public static final String ACTION_VIEW = "android.intent.action.VIEW";
    public static final String ACTION_SEND = "android.intent.action.SEND";
    public static final String ACTION_MAIN = "android.intent.action.MAIN";
    public static final String ACTION_OPEN_DOCUMENT = "android.intent.action.OPEN_DOCUMENT";
    public static final String ACTION_GET_CONTENT = "android.intent.action.GET_CONTENT";
    public static final String CATEGORY_OPENABLE = "android.intent.category.OPENABLE";
    public static final String EXTRA_TEXT = "android.intent.extra.TEXT";
    public static final String EXTRA_STREAM = "android.intent.extra.STREAM";
    public static final String EXTRA_SUBJECT = "android.intent.extra.SUBJECT";
    public static final String EXTRA_TITLE = "android.intent.extra.TITLE";
    public static final String EXTRA_ALLOW_MULTIPLE = "android.intent.extra.ALLOW_MULTIPLE";
    public static final int FLAG_ACTIVITY_NEW_TASK = 0x10000000;
    public static final int FLAG_ACTIVITY_CLEAR_TOP = 0x04000000;
    public static final int FLAG_ACTIVITY_CLEAR_TASK = 0x00008000;
    public static final int FLAG_GRANT_READ_URI_PERMISSION = 1;
    public static final int FLAG_GRANT_WRITE_URI_PERMISSION = 2;

    private String action;
    private Uri data;
    private String type;
    private int flags;
    private final Bundle extras = new Bundle();

    public Intent() {}
    public Intent(String action) { this.action = action; }
    public Intent(String action, Uri uri) { this.action = action; this.data = uri; }
    public Intent(Context packageContext, Class<?> cls) {}
    public String getAction() { return action; }
    public Intent setAction(String action) { this.action = action; return this; }
    public Uri getData() { return data; }
    public Intent setData(Uri data) { this.data = data; return this; }
    public Intent setType(String type) { this.type = type; return this; }
    public Intent setDataAndType(Uri data, String type) { this.data = data; this.type = type; return this; }
    public Intent addCategory(String category) { return this; }
    public Intent addFlags(int flags) { this.flags |= flags; return this; }
    public Intent setFlags(int flags) { this.flags = flags; return this; }
    public Intent setPackage(String pkg) { return this; }
    public Intent setComponent(ComponentName cn) { this.component = cn; return this; }
    public Intent putExtra(String name, String value) { extras.putString(name, value); return this; }
    public Intent putExtra(String name, int value) { extras.putInt(name, value); return this; }
    public Intent putExtra(String name, long value) { extras.putLong(name, value); return this; }
    public Intent putExtra(String name, boolean value) { extras.putBoolean(name, value); return this; }
    public Intent putExtra(String name, Serializable value) { extras.putSerializable(name, value); return this; }
    public Intent putExtra(String name, android.os.Parcelable value) { extras.putParcelable(name, value); return this; }
    public Intent putExtra(String name, String[] value) { return this; }
    public Intent putExtras(Bundle b) { return this; }
    public Bundle getExtras() { return extras; }
    public String getStringExtra(String name) { return extras.getString(name); }
    public int getIntExtra(String name, int def) { return extras.getInt(name, def); }
    public long getLongExtra(String name, long def) { return extras.getLong(name, def); }
    public boolean getBooleanExtra(String name, boolean def) { return extras.getBoolean(name, def); }
    public Serializable getSerializableExtra(String name) { return extras.getSerializable(name); }
    public <T extends android.os.Parcelable> T getParcelableExtra(String name) { return extras.getParcelable(name); }
    public ClipData getClipData() { return null; }
    public static Intent createChooser(Intent target, CharSequence title) { return target; }


    public static final int FLAG_ACTIVITY_SINGLE_TOP = 0x20000000;
    public static final int FLAG_ACTIVITY_NO_ANIMATION = 0x00010000;



    public static final int FLAG_ACTIVITY_RESET_TASK_IF_NEEDED = 0x00200000;
    public static final String CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER";
    private ComponentName component;
    public ComponentName resolveActivity(android.content.pm.PackageManager pm) { return null; }
    public ComponentName getComponent() { return component; }



    public static final String CATEGORY_DEFAULT = "android.intent.category.DEFAULT";
    public static final String ACTION_DELETE = "android.intent.action.DELETE";
    public String getType() { return type; }
    public int getFlags() { return flags; }



    public boolean hasExtra(String name) { return extras.containsKey(name); }
    public <T extends android.os.Parcelable> java.util.ArrayList<T> getParcelableArrayListExtra(String name) {
        Object v = extras.get(name);
        return v instanceof java.util.ArrayList ? (java.util.ArrayList<T>) v : null;
    }
    public Intent putParcelableArrayListExtra(String name, java.util.ArrayList<? extends android.os.Parcelable> value) {
        extras.put(name, value);
        return this;
    }

}
