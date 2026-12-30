package android.view.inputmethod;
import android.view.KeyEvent;
import android.view.View;
public class BaseInputConnection implements InputConnection {
    public BaseInputConnection(View targetView, boolean fullEditor) {}
    @Override public boolean commitText(CharSequence text, int pos) { return true; }
    @Override public boolean setComposingText(CharSequence text, int pos) { return true; }
    @Override public boolean finishComposingText() { return true; }
    @Override public boolean deleteSurroundingText(int b, int a) { return true; }
    @Override public boolean sendKeyEvent(KeyEvent event) { return true; }
    public boolean setSelection(int start, int end) { return true; }
    public boolean setComposingRegion(int start, int end) { return true; }
    public boolean requestCursorUpdates(int cursorUpdateMode) { return false; }
    public int getCursorCapsMode(int reqModes) { return 0; }
    public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) { return null; }
    public CharSequence getTextBeforeCursor(int n, int flags) { return ""; }
    public CharSequence getTextAfterCursor(int n, int flags) { return ""; }
    public CharSequence getSelectedText(int flags) { return ""; }
    public boolean performContextMenuAction(int id) { return false; }
    public boolean beginBatchEdit() { return false; }
    public boolean endBatchEdit() { return false; }
    public void closeConnection() {}


    @Override public boolean deleteSurroundingTextInCodePoints(int b, int a) { return true; }
    @Override public boolean clearMetaKeyStates(int states) { return true; }
    @Override public boolean commitCompletion(CompletionInfo text) { return true; }
    @Override public boolean commitContent(InputContentInfo info, int flags, android.os.Bundle opts) { return false; }
    @Override public boolean commitCorrection(CorrectionInfo info) { return true; }
    @Override public android.os.Handler getHandler() { return null; }
    @Override public boolean performEditorAction(int editorAction) { return false; }
    @Override public boolean performPrivateCommand(String action, android.os.Bundle data) { return false; }
    @Override public boolean reportFullscreenMode(boolean enabled) { return false; }

}
