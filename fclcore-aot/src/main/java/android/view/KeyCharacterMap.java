package android.view;
public class KeyCharacterMap {
    public static final int VIRTUAL_KEYBOARD = -1;
    public static KeyCharacterMap load(int deviceId) { return new KeyCharacterMap(); }
    public int get(int keyCode, int metaState) { return 0; }


    public KeyEvent[] getEvents(char[] chars) { return new KeyEvent[0]; }

}
