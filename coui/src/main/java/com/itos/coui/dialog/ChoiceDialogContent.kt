package com.itos.coui.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
internal fun ChoiceDialogContent(
    title: String,
    message: String?,
    actionRows: List<List<CouiDialogAction>>,
    colors: CouiDialogColors,
    dark: Boolean,
    material: Boolean,
    themeTint: Color,
    interactive: Boolean,
    choices: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        DialogTitle(title, colors.title)
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            if (!message.isNullOrBlank()) {
                DialogText(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = CouiDialogDefaults.contentPadding)
                        .padding(bottom = CouiDialogDefaults.messageBottom),
                    text = message,
                    kind = DialogTextKind.Message,
                    color = colors.message,
                )
            }
            choices()
        }
        if (actionRows.isNotEmpty()) {
            DialogActions(
                actionRows = actionRows,
                colors = colors,
                dark = dark,
                material = material,
                themeTint = themeTint,
                interactive = interactive,
            )
        }
    }
}
