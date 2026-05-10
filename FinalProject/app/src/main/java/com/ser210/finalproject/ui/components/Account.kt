package com.ser210.finalproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ser210.finalproject.data.entity.Friend
import com.ser210.finalproject.data.misc.Account
import com.ser210.finalproject.data.misc.createRandomAccount
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import java.text.NumberFormat

@Composable
fun AccountComponent(modifier: Modifier = Modifier, account_friend: Pair<Account?, Friend?>, on_click: (account_friend: Pair<Account?, Friend?>) -> Unit = {}) {

    val (account, friend) = account_friend;
    val padding = 20.dp
    Row(
        modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .fillMaxWidth()
            .padding(vertical = padding / 2)
            .clickable(
                enabled = true,
                onClick = { on_click(account_friend) }
            ),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = friend?.name ?: account!!.name,
            color = MaterialTheme.extendedColorSchemes.info.color,
            modifier = Modifier.padding(start = padding/2)
        )
        Text("-", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = friend?.number ?: NumberFormat.getCurrencyInstance().format(account!!.bal),
            color = if ((account != null && account.bal > 0) || friend != null) MaterialTheme.extendedColorSchemes.success.color else MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(end = padding/2)
        )
//        Column(Modifier.weight(1f).padding(start = padding)) {
//            Text(transaction.transact_id, color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.titleMedium)
//            Text(transaction.vendor_name, color = MaterialTheme.extendedColorSchemes.info.color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
//        }
//        Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = padding)) {
//            Text(NumberFormat.getCurrencyInstance().format(transaction.amount), color = if (transaction.amount > 0) MaterialTheme.extendedColorSchemes.success.color else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
//            Text(DateFormat.getDateInstance().format(transaction.date), color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.titleMedium)
//        }
    }
}

@PreviewApp
@Composable
fun AccountComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) { innerPadding ->
            Column(Modifier.padding(innerPadding)) {
                AccountComponent(account_friend = Pair(createRandomAccount(), null))
                AccountComponent(account_friend = Pair(null, Friend("Friend", "1234567890")))
            }
        }
    }
}