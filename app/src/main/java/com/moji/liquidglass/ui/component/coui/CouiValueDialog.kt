package com.moji.liquidglass.ui.component.coui

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.InputDialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.theme.CouiTheme
import com.moji.liquidglass.R
import com.moji.liquidglass.ui.screen.barstyle.BarValueEditor

/** 滑杆数值键盘输入弹窗（COUI InputDialog）：按显示单位预填、越界由 parse 收敛。 */
@Composable
internal fun CouiValueDialog(
    editor: BarValueEditor,
    onDismiss: () -> Unit,
) {
    // COUI 17.0.0 起 InputDialog 只接受 TextFieldState：预填当前值的纯数字文本并把光标放到末尾。
    val initial = editor.toEditable(editor.current)
    val state = rememberTextFieldState(
        initialText = initial,
        initialSelection = TextRange(initial.length),
    )
    val parsed = editor.parse(state.text.toString())
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported()) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    val cancelLabel = stringResource(R.string.action_cancel)
    val confirmLabel = stringResource(R.string.action_confirm)

    InputDialog(
        state = state,
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = confirmLabel,
            onClick = {
                parsed?.let {
                    editor.commit(it)
                    onDismiss()
                }
            },
            enabled = parsed != null,
            style = CouiDialogActionStyle.Primary,
            colors = CouiDialogDefaults.primaryActionColors(CouiTheme.colorScheme.accent),
        ),
        dark = dark,
        title = editor.title,
        message = stringResource(
            R.string.bar_value_edit_range,
            editor.format(editor.range.start),
            editor.format(editor.range.endInclusive),
        ),
        dismissAction = CouiDialogAction(cancelLabel, onDismiss),
        backdrop = backdrop,
        material = material,
        visible = true,
    )
}
