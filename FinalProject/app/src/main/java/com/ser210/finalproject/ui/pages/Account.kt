package com.ser210.finalproject.ui.pages

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.Account
import com.ser210.finalproject.data.misc.Demo
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.data.misc.Transaction
import com.ser210.finalproject.data.api.RetrofitClient
import com.ser210.finalproject.data.api.TransactionSummaryDto
import com.ser210.finalproject.ui.components.ErrorDialogComponent
import com.ser210.finalproject.ui.components.HiddenTextComponent
import com.ser210.finalproject.ui.components.InputDialogComponent
import com.ser210.finalproject.ui.components.NavBarComponent
import com.ser210.finalproject.ui.components.NotificationBarComponent
import com.ser210.finalproject.ui.components.TransactionListComponent
import com.ser210.finalproject.ui.components.ValueGraphComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.File
import java.net.SocketTimeoutException
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date

private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance()
private val fileDateFormat: DateFormat = DateFormat.getDateInstance()

@Composable
private fun AccountInfo(account: Account, hide: Boolean = false) {
    HiddenTextComponent(Modifier, null, "Account #: {}", hide, account.accNum)
    HiddenTextComponent(Modifier, null, "Routing #: {}", hide, account.routeNum)
    HiddenTextComponent(Modifier, null, "Card #: {}", hide, account.cardNum)
}


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun AccountPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {

//    val vm: MainViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val account = state.accounts.firstOrNull({ acc -> acc.id == state.current_account_id})
    val ran_transaction = remember { mutableStateOf(false) }
    val file_location = remember { mutableStateOf("") }
    val transactions: MutableState<List<Transaction>> = remember { mutableStateOf(listOf()) }
    val summary = remember { mutableStateOf<TransactionSummaryDto?>(null) }
    val hide = remember { mutableStateOf(true) }

    val error = remember { mutableStateOf(ErrorStatus(true)) }

    if (!error.value.is_ok) {
        ErrorDialogComponent(
            on_close = {
                error.value = ErrorStatus(true)
            },
            message = error.value.message
        )
    }

    if (account == null) {
        Column(modifier = modifier) {
            Text(text = "No Account Found", color = MaterialTheme.colorScheme.error)
//            for (acc in state.accounts) {
//                Text(acc.id)
//            }
        }
        return
    }

    if (!ran_transaction.value) {
        LaunchedEffect(ran_transaction) {
            transactions.value = account.getTransactions()
            val cal = Calendar.getInstance()
            summary.value = RetrofitClient.api.getTransactionSummary(
                cal.get(Calendar.YEAR).toString(),
                (cal.get(Calendar.MONTH) + 1).toString(),
                account_id = account.id.toString(),
            )
            ran_transaction.value = true;
        }
    }

    if (!file_location.value.isEmpty()) {
        InputDialogComponent(
            on_ok = {
                file_location.value = "";
            },
            on_close = {
                file_location.value = "";
            }
        ) {
            Text("File Saved to ${file_location.value}")
        }
    }

    val context = LocalContext.current;

    Column(modifier.padding(horizontal = 10.dp)) {
        NotificationBarComponent(Modifier.fillMaxWidth())
        Text(
            text = account.name,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp, top = 25.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { AccountInfo(account, hide.value) }
            IconButton(onClick = { hide.value = !hide.value }) {
                Icon(rememberVectorPainter(if (hide.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff), null)
            }
        }
        summary.value?.let {
            Text(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                textAlign = TextAlign.Center,
                text = "Earned: ${currencyFormat.format(it.earned)}   Spent: ${currencyFormat.format(it.spent)}",
            )
        }
        ValueGraphComponent(transactions.value, Modifier.fillMaxWidth().height(120.dp).padding(vertical = 8.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        ) {
            Text(text = "Monthly Spreadsheet", fontStyle = FontStyle.Italic)
            IconButton(
                onClick = {
                    scope.launch {
                        val cal = Calendar.getInstance()
                        val file = File(context.filesDir, fileDateFormat.format(cal.time) + "-Transactions.csv")
                        try {
                            file.writeText(RetrofitClient.api.getAccountCSV(cal.get(Calendar.YEAR).toString(), (cal.get(Calendar.MONTH) + 1).toString(), account_id = account.id.toString()))
                            file_location.value = file.absolutePath;
                        } catch (e: HttpException) {
                            error.value = ErrorStatus(false, "Error downloading csv")
                        } catch (e: SocketTimeoutException) {
                            error.value = ErrorStatus(false, "Timeout downloading csv")
                        }
                    }
                },
                colors = IconButtonColors(MaterialTheme.colorScheme.surfaceVariant,MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Icon(rememberVectorPainter(Icons.Default.Download), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(
                onClick = {
                    scope.launch {
                        val cal = Calendar.getInstance()
                        try {
                            val csv = RetrofitClient.api.getAccountCSV(cal.get(Calendar.YEAR).toString(), (cal.get(Calendar.MONTH) + 1).toString(), account_id = account.id.toString())
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "${account.name} transactions")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(send, "Share transactions"))
                        } catch (e: HttpException) {
                            error.value = ErrorStatus(false, "Error sharing csv")
                        } catch (e: SocketTimeoutException) {
                            error.value = ErrorStatus(false, "Timeout sharing csv")
                        }
                    }
                },
                colors = IconButtonColors(MaterialTheme.colorScheme.surfaceVariant,MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Icon(rememberVectorPainter(Icons.Default.Share), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(modifier = Modifier.fillMaxHeight()) {
            TransactionListComponent(Modifier.weight(1f), transactions.value)
            Text(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                text = "Balance: ${NumberFormat.getCurrencyInstance().format(account.bal)}",
                color = if (account.bal > 0) MaterialTheme.extendedColorSchemes.success.color else MaterialTheme.extendedColorSchemes.warning.color
            )
            NavBarComponent(Modifier, nav)
        }
    }
}


@PreviewApp
@Composable
fun AccountPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()
    vm.setAccountId(Demo.Account.id)
    vm.addAccount(Demo.Account)

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> AccountPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
