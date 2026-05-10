package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.api.BudgetDto
import com.ser210.finalproject.data.api.RetrofitClient
import com.ser210.finalproject.data.api.TransactionSummaryDto
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.components.NavBarComponent
import com.ser210.finalproject.ui.components.NotificationBarComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import java.text.NumberFormat
import java.util.Calendar
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance()

@Composable
fun BudgetPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val summary: MutableState<TransactionSummaryDto?> = remember { mutableStateOf(null) }
    val budgets: MutableState<List<BudgetDto>> = remember { mutableStateOf(listOf()) }
    val loaded = remember { mutableStateOf(false) }

    if (!loaded.value && state.user.id > 0) {
        LaunchedEffect(state.user.id) {
            val cal = Calendar.getInstance()
            try {
                coroutineScope {
                    val summaryJob = async {
                        RetrofitClient.api.getTransactionSummary(
                            cal.get(Calendar.YEAR).toString(),
                            (cal.get(Calendar.MONTH) + 1).toString(),
                            user_id = state.user.id.toString(),
                        )
                    }
                    val budgetsJob = async { RetrofitClient.api.listBudgets(state.user.id) }
                    awaitAll(summaryJob, budgetsJob)
                    summary.value = summaryJob.await()
                    budgets.value = budgetsJob.await()
                }
            } catch (_: Exception) { }
            loaded.value = true
        }
    }

    Column(modifier.padding(horizontal = 10.dp)) {
        NotificationBarComponent(Modifier.fillMaxWidth())
        Text(
            text = "Spending",
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
        )
        summary.value?.let {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Earned", style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic)
                    Text(currencyFormat.format(it.earned), color = MaterialTheme.extendedColorSchemes.success.color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("Spent", style = MaterialTheme.typography.titleMedium, fontStyle = FontStyle.Italic)
                    Text(currencyFormat.format(it.spent), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            text = "Budgets",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        if (budgets.value.isEmpty()) {
            Text("No budgets set", fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.weight(1f)) {
            items(budgets.value) { b ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(b.category, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(currencyFormat.format(b.monthlyLimit), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
        NavBarComponent(Modifier, nav)
    }
}

@PreviewApp
@Composable
fun BudgetPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> BudgetPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
