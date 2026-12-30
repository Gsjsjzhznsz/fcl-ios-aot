package android.widget;
import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.AttributeSet;
import java.util.ArrayList;
import java.util.List;

public class EditText extends TextView {
    private final List<TextWatcher> watchers = new ArrayList<>();
    private int selectionStart = 0, selectionEnd = 0;
    public EditText(Context context) { super(context); }
    public EditText(Context context, AttributeSet attrs) { super(context, attrs); }
    public EditText(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public Editable getTextEditable() { return new Editable.SimpleEditable(getText() != null ? getText().toString() : ""); }
    public void addTextChangedListener(TextWatcher watcher) { watchers.add(watcher); }
    public void removeTextChangedListener(TextWatcher watcher) { watchers.remove(watcher); }
    public void setSelection(int index) { selectionStart = selectionEnd = index; }
    public void setSelection(int start, int stop) { selectionStart = start; selectionEnd = stop; }
    public int getSelectionStart() { return selectionStart; }
    public int getSelectionEnd() { return selectionEnd; }
    
    
    public void setImeOptions(int imeOptions) {}
    public void setSingleLine(boolean singleLine) {}
    
    public void setHint(CharSequence hint) {}
    public void setHint(int resid) {}
    public void setHintTextColor(int color) {}
    public void setOnEditorActionListener(TextView.OnEditorActionListener l) {}
    public void selectAll() {}
}
