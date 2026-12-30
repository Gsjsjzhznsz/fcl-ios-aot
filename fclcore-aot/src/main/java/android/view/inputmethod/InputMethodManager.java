package android.view.inputmethod;
import android.os.IBinder;
import android.view.View;
public class InputMethodManager {
    public static final int SHOW_IMPLICIT = 1, SHOW_FORCED = 2;
    public boolean showSoftInput(View view, int flags) { return false; }
    public boolean hideSoftInputFromWindow(IBinder windowToken, int flags) { return false; }
    public void restartInput(View view) {}
    public void updateSelection(View view, int selStart, int selEnd, int candStart, int candEnd) {}
    public void updateCursorAnchorInfo(View view, CursorAnchorInfo info) {}


    public void updateExtractedText(View view, int token, ExtractedText text) {}



    public static final int HIDE_IMPLICIT_ONLY = 1, HIDE_NOT_ALWAYS = 2;



    public boolean isFullscreenMode() { return false; }

}
