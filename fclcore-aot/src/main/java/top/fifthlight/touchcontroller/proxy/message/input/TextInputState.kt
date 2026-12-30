package top.fifthlight.touchcontroller.proxy.message.input
data class TextRange(val start: Int, val length: Int = 0) {
    val end: Int get() = start + length
    companion object { val EMPTY = TextRange(0, 0) }
}
data class TextInputState(
    val text: String = "",
    val composition: TextRange = TextRange.EMPTY,
    val selection: TextRange = TextRange.EMPTY,
    val selectionLeft: Boolean = false
)
val TextInputState.compositionText: String get() = ""
val TextInputState.selectionText: String get() = ""
fun TextInputState.doArrowLeft(): TextInputState = this
fun TextInputState.doArrowRight(): TextInputState = this
fun TextInputState.doBackspace(): TextInputState = this
fun TextInputState.doDelete(): TextInputState = this
fun TextInputState.doShiftLeft(): TextInputState = this
fun TextInputState.doShiftRight(): TextInputState = this
fun TextInputState.commitText(text: String): TextInputState = this
fun TextInputState.selectAll(): TextInputState = this
fun TextInputState.copy(): Pair<TextInputState, String> = this to ""
fun TextInputState.cut(): Pair<TextInputState, String> = this to ""
fun TextInputState.paste(text: String): TextInputState = this
