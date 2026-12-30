package com.google.android.material.dialog;
import android.content.Context;
import androidx.appcompat.app.AlertDialog;
public class MaterialAlertDialogBuilder extends AlertDialog.Builder {
    public MaterialAlertDialogBuilder(Context context) { super(context); }
    public MaterialAlertDialogBuilder(Context context, int overrideThemeResId) { super(context, overrideThemeResId); }
}
