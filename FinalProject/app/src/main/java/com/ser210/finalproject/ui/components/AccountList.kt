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
import com.ser210.finalproject.data.misc.Account
import com.ser210.finalproject.data.entity.Friend
import com.ser210.finalproject.data.misc.createRandomAccount
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun AccountListComponent(modifier: Modifier = Modifier, accounts: List<Account> = listOf(), friends: List<Friend> = listOf(), on_click: (account_friend: Pair<Account?, Friend?>) -> Unit = {}) {
    val thickness = 3.dp

    Column(modifier) {
        LazyColumn {
            items(accounts) {
                a -> Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
                    AccountComponent(Modifier, Pair(a, null), on_click)
                }
            }
            items(friends) {
                b -> Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
                    AccountComponent(Modifier, Pair(null, b), on_click)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = thickness)
    }
}

@PreviewApp
@Composable
fun AccountListComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> AccountListComponent(Modifier.padding(innerPadding), List<Account>(15, { createRandomAccount() }))
        }
    }
}
