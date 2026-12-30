package androidx.core.graphics
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color

fun createBitmap(width: Int, height: Int, config: Bitmap.Config = Bitmap.Config.ARGB_8888): Bitmap =
    Bitmap.createBitmap(width, height, config)

fun String.toColorInt(): Int = Color.parseColor(this)

inline fun Canvas.withTranslation(x: Float = 0f, y: Float = 0f, block: Canvas.() -> Unit) {
    save()
    translate(x, y)
    try { block() } finally { restore() }
}
