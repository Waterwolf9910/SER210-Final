package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.data.misc.createRandomAccount
import com.ser210.finalproject.ui.components.NavBarComponent
import com.ser210.finalproject.ui.components.NotificationBarComponent
import com.ser210.finalproject.ui.components.TransactionListComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun AllTransactionsPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
//    val vm: MainViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val query = rememberTextFieldState("")
    val q = query.text.toString()
    val filtered = state.getAllTransactions().filter {
        q.isEmpty() || it.vendor_name.contains(q, ignoreCase = true)
    }

    Column(modifier) {
        NotificationBarComponent(Modifier.fillMaxWidth())
        TextField(
            state = query,
            placeholder = { Text("Search vendor") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        )
        Column(Modifier.weight(1f).padding(vertical = 16.dp)) {
            TransactionListComponent(Modifier, filtered)
        }
        NavBarComponent(Modifier, nav)
    }
}

@PreviewApp
@Composable
fun AllTransactionsPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> AllTransactionsPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
