package android.view.inputmethod;
import android.graphics.RectF;
public class EditorBoundsInfo {
    public static class Builder {
        public Builder setEditorBounds(RectF bounds) { return this; }
        public Builder setHandwritingBounds(RectF bounds) { return this; }
        public EditorBoundsInfo build() { return new EditorBoundsInfo(); }
    }
}
