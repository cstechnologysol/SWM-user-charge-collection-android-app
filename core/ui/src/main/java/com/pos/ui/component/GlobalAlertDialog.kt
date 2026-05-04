package com.pos.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pos.ui.theme.PosSecondary
import com.pos.utils.PrinterStatus

@Composable
fun GlobalAlertDialog(
    modifier: Modifier = Modifier,
    title: String,
    text: String,
    icon: ImageVector,
    onConfirmClick: () -> Unit
) {
    AlertDialog(
        modifier = modifier,
        icon = {
            Icon(
                modifier = Modifier.size(40.dp),
                imageVector = icon,
                contentDescription = "Example Icon",
                tint = PosSecondary
            )
        },
        title = { Text(text = title, fontSize = 18.sp) },
        text = {
            Text(
                text = text, fontSize = 15.sp, modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        onDismissRequest = { },
        confirmButton = {
            if (text != PrinterStatus.PRINTER_PRINTING) {
                TextButton(
                    onClick = { onConfirmClick() }
                ) {
                    Text(if (text == PrinterStatus.PRINTER_PAPER_LACK) "Print" else "Ok")
                }
            }
        }
    )
}