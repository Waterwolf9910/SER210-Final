package com.ser210.finalproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ser210.finalproject.data.misc.Demo
import com.ser210.finalproject.data.misc.Transaction
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import java.text.DateFormat
import java.text.NumberFormat

private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance()
private val dateTimeFormat: DateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)

@Composable
fun TransactionComponent(modifier: Modifier = Modifier, transaction: Transaction) {
    val padding = 10.dp
    Row(modifier
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .fillMaxWidth()
        .padding(vertical = padding/2)
    ) {
        Column(Modifier.weight(1f).padding(start = padding)) {
            Text(transaction.transact_id, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
            Text(transaction.vendor_name, color = MaterialTheme.extendedColorSchemes.info.color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = padding)) {
            Text(currencyFormat.format(transaction.amount), color = if (transaction.amount > 0) MaterialTheme.extendedColorSchemes.success.color else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(dateTimeFormat.format(transaction.date), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@PreviewApp
@Composable
fun TransactionComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> Column(Modifier.padding(innerPadding)) {
                TransactionComponent(Modifier, Demo.Transaction)
                TransactionComponent(Modifier, Transaction(
                    Demo.Transaction.transact_id.reversed(),
                    Demo.Transaction.vendor_name,
                    -Demo.Transaction.amount,
                    Demo.Transaction.date
                ))
            }
        }
    }
}