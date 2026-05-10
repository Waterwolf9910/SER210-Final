package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.data.api.CreateAccountRequest
import com.ser210.finalproject.data.api.RetrofitClient
import com.ser210.finalproject.data.misc.createRandomAccount
import com.ser210.finalproject.data.misc.toAccount
import com.ser210.finalproject.ui.AppDests
import com.ser210.finalproject.ui.components.AccountListComponent
import com.ser210.finalproject.ui.components.ErrorDialogComponent
import com.ser210.finalproject.ui.components.InputDialogComponent
import com.ser210.finalproject.ui.components.NavBarComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlin.random.Random

@Composable
fun MainMenuPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 120.dp
    
//    val vm: MainViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val account_name_state = rememberTextFieldState("")
    val show_add_account = remember { mutableStateOf(false) }
    val error = remember { mutableStateOf(ErrorStatus(true)) }

    if (!error.value.is_ok) {
        ErrorDialogComponent(
            on_close = {
                error.value = ErrorStatus(true)
            },
            message = error.value.message
        )
    }
    
    if (show_add_account.value) {
        Dialog(
            onDismissRequest = {
                show_add_account.value = false
            }
        ) {
            InputDialogComponent(
                on_close = {
                    show_add_account.value = false
                },
                on_ok = {
                    scope.launch {
                        try {
                            val acc = RetrofitClient.api.createAccount(state.user.id, CreateAccountRequest(
                                name = account_name_state.text.toString(),
                                initialBalance = Random.nextDouble(30.0, 100000.0)
                            ))
                            vm.addAccount(acc.toAccount())
                        } catch (e: HttpException) {
                            error.value = ErrorStatus(false, "Unable to create account")
                        } catch (e: java.io.IOException) {
                            error.value = ErrorStatus(false, "Unable to connect to server")
                        }
                        show_add_account.value = false
                    }
                },
                title = "Add Account"
            ) {
                TextField(account_name_state, placeholder = {Text("Account Name")})
            }
        }
    }

    Column(modifier = modifier.padding(horizontal = 10.dp)) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Hello ${state.user.name}",
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End,
                style = MaterialTheme.typography.titleLarge
            )
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Accounts",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    painter = rememberVectorPainter(Icons.Outlined.CreditCard), contentDescription = null,
                    tint = MaterialTheme.extendedColorSchemes.success.color,
                    modifier = Modifier.width(icon_size).height(icon_size)
                )
            }
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Add Account",
                    style = MaterialTheme.typography.titleMedium
                )
                Icon(rememberVectorPainter(Icons.Default.Add), contentDescription = null,
                    tint = MaterialTheme.extendedColorSchemes.warning.color,
                    modifier = Modifier.clickable(
                        enabled = true,
                        onClick = {
                            show_add_account.value = true
                        }
                    )
                )
            }
            AccountListComponent(Modifier, state.accounts, on_click = {
                vm.setAccountId(it.first!!.id)
                nav.navigate(AppDests.Account.name)
            })
        }
        NavBarComponent(Modifier, nav)
    }
}

@PreviewApp
@Composable
fun MainMenuPreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> MainMenuPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}