package androidx.core.splashscreen
import android.app.Activity
class SplashScreen {
    fun interface KeepOnScreenCondition { fun shouldKeepOnScreen(): Boolean }
    fun setKeepOnScreenCondition(condition: KeepOnScreenCondition) {}
    companion object {
        @JvmStatic fun Activity.installSplashScreen(): SplashScreen = SplashScreen()
    }
}
