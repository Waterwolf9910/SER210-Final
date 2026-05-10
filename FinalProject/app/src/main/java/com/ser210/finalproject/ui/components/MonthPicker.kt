package com.ser210.finalproject.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp
import java.time.YearMonth

@Composable
fun MonthPickerComponent(modifier: Modifier, onChange: (month: YearMonth) -> Unit, inital_month: YearMonth = YearMonth.now()) {
//    DatePick
}

@PreviewApp
@Composable
fun MonthPickerComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) { innerPadding ->
            MonthPickerComponent(Modifier.padding(innerPadding), {})
        }
    }
}