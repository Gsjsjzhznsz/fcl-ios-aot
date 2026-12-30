package android.view.inputmethod;
import android.graphics.Matrix;
public class CursorAnchorInfo {
    public static final int FLAG_HAS_VISIBLE_REGION = 1;
    public static class Builder {
        public Builder setSelectionRange(int newStart, int newEnd) { return this; }
        public Builder setComposingText(int start, CharSequence text) { return this; }
        public Builder setMatrix(Matrix m) { return this; }
        public Builder setEditorBoundsInfo(EditorBoundsInfo info) { return this; }
        public Builder setInsertionMarkerLocation(float h, float top, float base, float bot, int flags) { return this; }
        public CursorAnchorInfo build() { return new CursorAnchorInfo(); }
    }
}
