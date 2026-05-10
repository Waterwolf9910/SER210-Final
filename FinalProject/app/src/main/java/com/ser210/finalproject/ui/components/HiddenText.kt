package com.ser210.finalproject.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun HiddenTextComponent(modifier: Modifier = Modifier, style: TextStyle? = null, template: String, hidden_args: Boolean = false, vararg args: String) {
    var render = template;

    for (arg in args) {
        render = render.replaceFirst("{}", if (hidden_args) "*".repeat(arg.length) else arg);
    }

    if (style != null) {
        Text(render, modifier, style = style);
    } else {
        Text(render, modifier, color = MaterialTheme.colorScheme.primary);
    }
}


@PreviewApp
@Composable
fun HiddenTextComponentPreview() {
    FinalProjectTheme {
        Scaffold() {
            ip ->
            Column(Modifier.padding(ip)) {
                HiddenTextComponent(Modifier, null, "Hello {}", false, "World")
                HorizontalDivider(thickness = 6.dp)
                HiddenTextComponent(Modifier, null, "Hello {}", true, "World")
            }
        }
    }
}