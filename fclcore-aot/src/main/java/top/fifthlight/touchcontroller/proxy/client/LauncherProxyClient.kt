package top.fifthlight.touchcontroller.proxy.client
import top.fifthlight.touchcontroller.proxy.message.FloatRect
import top.fifthlight.touchcontroller.proxy.message.VibrateMessage
import top.fifthlight.touchcontroller.proxy.message.input.TextInputState

class LauncherProxyClient(
    val transport: Any? = null,
    val capabilities: Set<PlatformCapability> = emptySet()
) {
    fun interface VibrationHandler { fun vibrate(kind: VibrateMessage.Kind) }
    interface InputHandler {
        fun updateState(state: TextInputState?)
        fun updateCursor(cursorRect: FloatRect?)
        fun updateArea(areaRect: FloatRect?)
    }
    var vibrationHandler: VibrationHandler? = null
    var inputHandler: InputHandler? = null
    fun run() {}
    fun close() {}
    fun addPointer(id: Int, x: Float, y: Float) {}
    fun removePointer(id: Int) {}
    fun clearPointer() {}
    fun moveView(absolute: Boolean, dx: Float, dy: Float) {}
    fun moveView(dx: Float, dy: Float) {}
    fun updateTextInputState(state: TextInputState) {}
}
