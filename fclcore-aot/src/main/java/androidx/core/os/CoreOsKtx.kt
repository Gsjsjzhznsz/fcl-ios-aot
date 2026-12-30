package androidx.core.os
import android.os.Handler
fun Handler.postDelayed(delayInMillis: Long, token: Any? = null, action: () -> Unit): Runnable {
    val r = Runnable { action() }
    this.postDelayed(r, delayInMillis)
    return r
}
