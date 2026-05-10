package com.ser210.finalproject.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ser210.finalproject.data.misc.Transaction
import com.ser210.finalproject.data.misc.createRandomTransaction
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun TransactionListComponent(modifier: Modifier = Modifier, transactions: List<Transaction>) {
    val thickness = 2.dp

    Column(modifier) {
        HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
        LazyColumn(modifier) {
            items(transactions) {
                t -> Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
                    TransactionComponent(Modifier, t)
                    HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
    }
}

@PreviewApp
@Composable
fun TransactionListComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> TransactionListComponent(Modifier.padding(innerPadding), List<Transaction>(15, { createRandomTransaction() }))
        }
    }
}
