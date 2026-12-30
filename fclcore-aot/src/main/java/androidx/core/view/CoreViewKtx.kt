package androidx.core.view
import android.view.View
import android.view.ViewGroup

var View.isVisible: Boolean
    get() = visibility == View.VISIBLE
    set(value) { visibility = if (value) View.VISIBLE else View.GONE }

inline fun ViewGroup.forEach(action: (View) -> Unit) {
    for (i in 0 until childCount) {
        action(getChildAt(i))
    }
}

fun View.postDelayed(delayInMillis: Long, action: () -> Unit): Runnable {
    val r = Runnable { action() }
    postDelayed(r, delayInMillis)
    return r
}
