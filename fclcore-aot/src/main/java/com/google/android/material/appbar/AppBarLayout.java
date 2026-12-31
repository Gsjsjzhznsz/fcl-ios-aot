package com.google.android.material.appbar;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

public class AppBarLayout extends LinearLayout {
    public AppBarLayout(Context context) { super(context); setOrientation(VERTICAL); }
    public AppBarLayout(Context context, AttributeSet attrs) { super(context, attrs); setOrientation(VERTICAL); }
    public AppBarLayout(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); setOrientation(VERTICAL); }
}
