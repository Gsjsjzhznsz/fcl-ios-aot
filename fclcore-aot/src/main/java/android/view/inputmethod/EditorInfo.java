package android.view.inputmethod;
public class EditorInfo implements android.text.InputType {
    public static final int IME_ACTION_DONE = 6, IME_ACTION_SEARCH = 3, IME_ACTION_SEND = 4, IME_FLAG_NO_EXTRACT_UI = 0x10000000;
    public int inputType, imeOptions, initialSelStart, initialSelEnd;
    public String packageName;


    public static final int IME_FLAG_NO_FULLSCREEN = 0x2000000;

}
