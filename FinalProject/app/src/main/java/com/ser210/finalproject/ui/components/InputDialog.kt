package com.ser210.finalproject.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun InputDialogComponent(modifier: Modifier = Modifier, on_close: (dismissed: Boolean) -> Unit, on_ok: () -> Unit, title: String = "Input", content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = {on_close(true)}
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .height(375.dp)
                .padding(16.dp),
            colors = CardColors(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceDim,MaterialTheme.colorScheme.onSurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column() {
                Column(modifier = Modifier
                    .weight(1f)
                    .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = title, style = MaterialTheme.typography.displayMedium)
                    HorizontalDivider(thickness = 6.dp, modifier = Modifier.padding(vertical = 8.dp))
                    content()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { on_close(false) }
                    ) {
                        Text("Close")
                    }
                    TextButton(
                        onClick = on_ok
                    ) {
                        Text("Ok")
                    }
                }
            }
        }
    }
}


@PreviewApp
@Composable
fun InputDialogComponentPreview() {
    FinalProjectTheme {
        Scaffold() { ip ->
            Column(Modifier.padding(ip)) {
                InputDialogComponent(on_close = {}, on_ok = {}) {
                    TextField("hello", onValueChange = {})
                }
                Column() {
                    Text("Hello World")
                    Icon(rememberVectorPainter(Icons.Default.DateRange), null)
                }
            }
        }
    }
}