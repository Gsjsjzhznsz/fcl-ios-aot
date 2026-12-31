package android.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import java.util.ArrayList;
import java.util.List;

public class EditText extends TextView {
    private final List<TextWatcher> watchers = new ArrayList<>();
    private int selectionStart = 0, selectionEnd = 0;

    public EditText(Context context) { this(context, null); }
    public EditText(Context context, AttributeSet attrs) { this(context, attrs, 0); }
    public EditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setPadding(10, 7, 10, 7);
        setMinimumHeight(34);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w > 0 && h > 0 && backgroundColor == 0 && getBackground() == null) {
            canvas.drawRoundRect(0, 0, w, h, 8f, 8f, 0xECFFFFFF);
            canvas.strokeRoundRect(0, 0, w, h, 8f, 8f, 0x33000000, 1f);
        }
        super.onDraw(canvas);
    }

    public Editable getTextEditable() { return new Editable.SimpleEditable(getText() != null ? getText().toString() : ""); }
    public void addTextChangedListener(TextWatcher watcher) { watchers.add(watcher); }
    public void removeTextChangedListener(TextWatcher watcher) { watchers.remove(watcher); }
    public void setSelection(int index) { selectionStart = selectionEnd = index; }
    public void setSelection(int start, int stop) { selectionStart = start; selectionEnd = stop; }
    public int getSelectionStart() { return selectionStart; }
    public int getSelectionEnd() { return selectionEnd; }
    public void setImeOptions(int imeOptions) {}
    public void setOnEditorActionListener(TextView.OnEditorActionListener l) {}
    public void selectAll() {}
}
