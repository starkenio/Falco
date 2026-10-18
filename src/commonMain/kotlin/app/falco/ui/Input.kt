package app.falco.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

class InputContext(val value: String, val blur: () -> Unit)

/**
 * Port of components/Input.
 *
 * Display mode: rendered text; clicking (or tabbing into) it switches to edit mode.
 * Edit mode: text field; the change is committed on blur or on Enter (single-line inputs).
 */
@Composable
fun Input(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    id: String? = null,
    textStyle: TextStyle = Type.text,
    textColor: Color? = null,
    strikethrough: Boolean = false,
    multiline: Boolean = false,
    placeholder: String = "",
    autoFocus: Boolean = true,
    tabbable: Boolean = true,
    textRender: TextRender = TextRender.MARKDOWN,
    offsetX: Dp = (-6).dp,
    offsetY: Dp = (-4).dp,
    onStartEditing: (() -> Unit)? = null,
    onPasteLines: ((String) -> Unit)? = null,
    onKeyDown: ((KeyEvent, InputContext) -> Boolean)? = null,
) {
    var isEditing by remember { mutableStateOf(autoFocus && value.isEmpty()) }
    val colors = LocalColors.current
    val color = textColor ?: colors.text
    val shape = RoundedCornerShape(Dimens.radius)
    val currentOnStartEditing by rememberUpdatedState(onStartEditing)

    if (!isEditing) {
        val startEditing = {
            isEditing = true
            currentOnStartEditing?.invoke()
        }

        if (id != null) {
            DisposableEffect(id) {
                val handler: () -> Unit = { startEditing() }
                FocusRegistry.register(id, handler)
                onDispose { FocusRegistry.unregister(id, handler) }
            }
        }

        val interaction = remember { MutableInteractionSource() }
        val base = modifier
            .offset(offsetX, offsetY)
            .fillMaxWidth()
            .clip(shape)
            .pointerHoverIcon(PointerIcon.Hand)

        val interactive = if (tabbable) {
            // Tab key focus == start editing (the original used tabIndex + onFocus)
            base
                .onFocusChanged { if (it.isFocused) startEditing() }
                .clickable(interactionSource = interaction, indication = null) { startEditing() }
        } else {
            base.pointerInput(Unit) { detectTapGestures { startEditing() } }
        }

        Text(
            text = renderText(value, textRender),
            style = textStyle.copy(
                color = color,
                textDecoration = if (strikethrough) TextDecoration.LineThrough else null,
            ),
            modifier = interactive
                .heightIn(min = textStyle.lineHeight.value.dp)
                .padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 3.dp),
        )
        return
    }

    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var hadFocus by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val currentOnChange by rememberUpdatedState(onChange)

    DisposableEffect(Unit) {
        InputState.editing += 1
        onDispose { InputState.editing -= 1 }
    }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    fun commit(result: String) {
        if (finished) return
        finished = true
        isEditing = false
        currentOnChange(result)
    }

    BasicTextField(
        value = field,
        onValueChange = { field = it },
        textStyle = textStyle.copy(color = color),
        cursorBrush = SolidColor(color),
        singleLine = false,
        modifier = modifier
            .offset(offsetX, offsetY)
            .fillMaxWidth()
            .clip(shape)
            .background(colors.boxBackground)
            .border(1.dp, colors.border, shape)
            .focusRequester(focusRequester)
            .onFocusChanged {
                if (it.isFocused) {
                    hadFocus = true
                } else if (hadFocus) {
                    commit(field.text.trim()) // onBlur -> onChange(value.trim())
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                var consumed = false

                // Pasting several lines creates several todos/bookmarks
                if (!multiline && onPasteLines != null && event.isCmd && event.key == Key.V) {
                    val pasted = clipboard.getText()?.text.orEmpty()
                    if (pasted.contains('\n')) {
                        onPasteLines(pasted)
                        focusManager.clearFocus()
                        return@onPreviewKeyEvent true
                    }
                }

                if (!multiline && event.key == Key.Enter) {
                    commit(field.text)
                    consumed = true
                }

                val context = InputContext(field.text) { focusManager.clearFocus() }
                if (onKeyDown?.invoke(event, context) == true) consumed = true

                consumed
            }
            .padding(start = 5.dp, end = 5.dp, top = 1.dp, bottom = 2.dp),
        decorationBox = { inner ->
            Box {
                if (field.text.isEmpty() && placeholder.isNotEmpty()) {
                    Text(placeholder, style = textStyle, color = colors.silent)
                }
                inner()
            }
        },
    )
}
