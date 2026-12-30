package androidx.core.graphics.drawable
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
fun Bitmap.toDrawable(resources: Resources = Resources.getSystem()): BitmapDrawable = BitmapDrawable(resources, this)
fun Int.toDrawable(): ColorDrawable = ColorDrawable(this)
