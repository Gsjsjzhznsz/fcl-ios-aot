package androidx.appcompat.app;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;

public class AlertDialog extends AppCompatDialog {
    public AlertDialog(Context context) { super(context); }
    public AlertDialog(Context context, int theme) { super(context, theme); }

    public static class Builder {
        private final Context context;
        private View view;
        private CharSequence title, message;
        public Builder(Context context) { this.context = context; }
        public Builder(Context context, int themeResId) { this.context = context; }
        public Context getContext() { return context; }
        public Builder setTitle(CharSequence title) { this.title = title; return this; }
        public Builder setTitle(int titleId) { this.title = context.getString(titleId); return this; }
        public Builder setMessage(CharSequence message) { this.message = message; return this; }
        public Builder setMessage(int messageId) { this.message = context.getString(messageId); return this; }
        public Builder setView(View view) { this.view = view; return this; }
        public Builder setView(int layoutResId) { return this; }
        public Builder setCancelable(boolean cancelable) { return this; }
        public Builder setPositiveButton(CharSequence text, DialogInterface.OnClickListener l) { return this; }
        public Builder setPositiveButton(int textId, DialogInterface.OnClickListener l) { return this; }
        public Builder setNegativeButton(CharSequence text, DialogInterface.OnClickListener l) { return this; }
        public Builder setNegativeButton(int textId, DialogInterface.OnClickListener l) { return this; }
        public Builder setNeutralButton(CharSequence text, DialogInterface.OnClickListener l) { return this; }
        public Builder setNeutralButton(int textId, DialogInterface.OnClickListener l) { return this; }
        public Builder setItems(CharSequence[] items, DialogInterface.OnClickListener l) { return this; }
        public Builder setSingleChoiceItems(CharSequence[] items, int checkedItem, DialogInterface.OnClickListener l) { return this; }
        public Builder setOnDismissListener(DialogInterface.OnDismissListener l) { return this; }
        public Builder setOnCancelListener(DialogInterface.OnCancelListener l) { return this; }
        public AlertDialog create() {
            AlertDialog d = new AlertDialog(context);
            if (view != null) d.setContentView(view);
            return d;
        }
        public AlertDialog show() {
            AlertDialog d = create();
            d.show();
            return d;
        }
    }
}
