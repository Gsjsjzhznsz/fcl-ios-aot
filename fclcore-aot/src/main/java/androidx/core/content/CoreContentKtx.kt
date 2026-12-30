package androidx.core.content
import android.content.Context
import android.content.SharedPreferences
import android.content.res.TypedArray
import android.util.AttributeSet

inline fun SharedPreferences.edit(commit: Boolean = false, action: SharedPreferences.Editor.() -> Unit) {
    val editor = edit()
    action(editor)
    if (commit) editor.commit() else editor.apply()
}

inline fun <reified T> Context.getSystemService(): T? = ContextCompat.getSystemService(this, T::class.java)

inline fun Context.withStyledAttributes(
    set: AttributeSet? = null,
    attrs: IntArray,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
    block: TypedArray.() -> Unit
) {
    val ta = obtainStyledAttributes(set, attrs, defStyleAttr, defStyleRes)
    try { block(ta) } finally { ta.recycle() }
}
