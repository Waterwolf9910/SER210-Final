package com.ser210.finalproject.ui.pages

import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ser210.finalproject.R
import com.ser210.finalproject.data.Database
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.api.RetrofitClient
import com.ser210.finalproject.data.api.TransferRequest
import com.ser210.finalproject.data.entity.Friend
import com.ser210.finalproject.data.misc.Account
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.data.misc.createRandomAccount
import com.ser210.finalproject.ui.components.AccountComponent
import com.ser210.finalproject.ui.components.AccountListComponent
import com.ser210.finalproject.ui.components.ErrorDialogComponent
import com.ser210.finalproject.ui.components.InputDialogComponent
import com.ser210.finalproject.ui.components.NavBarComponent
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import java.io.File
import java.text.DateFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 120.dp

//    val vm: MainViewModel = viewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val error = remember { mutableStateOf(ErrorStatus(true)) }
    val dropdown_expanded = remember { mutableStateOf(false) }
    val show_add_target = remember { mutableStateOf(false) }
    val send_target = remember { mutableStateOf(Pair<Account?, Friend?>(null, null)) }

    val amount_state = rememberTextFieldState("")
    val phone_state = rememberTextFieldState("")
    val target_state = rememberTextFieldState("")

    val selection = remember { mutableStateOf(Pair<Account?, Friend?>(null, null)) }
//    val ctx = LocalContext.current

//    val isPreview = LocalInspectionMode.current
//    val db = remember(isPreview) {
//        if (isPreview) {
//            val database = Room.inMemoryDatabaseBuilder(ctx, Database::class.java)
//                .allowMainThreadQueries()
//                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
//                .build()
//
////            database.friendDao().insertAll(Friend("hello", "1234567890"))
//            database
//        } else {
//            Room.databaseBuilder(ctx, Database::class.java, "friends")
////                .createFromResource("raw/demo_friends.db")
//                .createFromInputStream{Resources.getSystem().openRawResource(R.raw.demo_friends)}
//                .allowMainThreadQueries()
//                .build()
//        }
//    }

//    val friends = remember { mutableStateOf(listOf<Friend>()) }


//    LaunchedEffect(isPreview, db) {
//        if (isPreview) {
//            friends.value = listOf(Friend("Preview Friend", "123456789"))
//            return@LaunchedEffect
//        }
//        try {
//            val dap = db.friendDao()
//            friends.value = dap.getAll()
//        } catch (e: Exception) {
//            error.value = ErrorStatus(false, e.message ?: "Unknown error")
//        }
//    }

    if (!error.value.is_ok) {
        ErrorDialogComponent(
            on_close = {
                error.value = ErrorStatus(true)
            },
            message = error.value.message
        )
    }

    if (show_add_target.value) {
        InputDialogComponent(
            on_close = { show_add_target.value = false },
            on_ok = {

                scope.launch {
                    vm.addFriend(Friend(target_state.text.toString(), phone_state.text.toString()))
                    show_add_target.value = false
                }
            },
            title = "Add Target"
        ) {
            TextField(state = target_state, placeholder = { Text("Recipient Name") })
            TextField(state = phone_state, placeholder = { Text("Recipient phone") })
        }
    }

    if (selection.value.first != null || selection.value.second != null) {
        InputDialogComponent(
            on_close = {
                if (!it) {
                    selection.value = Pair(null, null)
                }
            },
            on_ok = {
                val from: Pair<Account?, Friend?> = selection.value

                val amt = amount_state.text.toString().toDoubleOrNull()
                if (amt == null || amt <= 0 || (send_target.value.first == null && send_target.value.second == null)) {
                    error.value = ErrorStatus(false, "Enter a valid amount and account")
                    return@InputDialogComponent
                }
                scope.launch {
                    try {
                        if (selection.value.first != null) {
                            RetrofitClient.api.transfer(
                                TransferRequest(
                                    fromAccountId = from.first!!.id,
                                    toUserNum = send_target.value.second?.number,
                                    toAccountId = send_target.value.first?.id,
                                    amount = amt
                                )
                            )
                        } else {
                            RetrofitClient.api.transfer(
                                TransferRequest(
                                    fromAccountId = from.second!!.id,
                                    toAccountId = send_target.value.first?.id,
                                    toUserNum = send_target.value.second?.number,
                                    amount = amt
                                )
                            )
                        }
                    } catch (e: HttpException) {
                        error.value = ErrorStatus(false, "Transfer failed (${e.code()})")
                    } catch (e: java.io.IOException) {
                        error.value = ErrorStatus(false, "Unable to connect to server")
                    }
                    selection.value = Pair(null, null)
                }
            },
            title = "Send Money"
        ) {

//                TextField(
//                    readOnly = true,
//                    value = if (send_target.value.first != null) send_target.value.first!!.name else (if (send_target.value.second != null) {
//                        send_target.value.second!!.name
//                    } else ""),
//                    label = {Text("Select a user")},
//                    onValueChange = {})
            Text("Sending from ${(selection.value.first?.name ?: selection.value.second?.name)}", modifier = Modifier.padding(bottom = 10.dp))
            Box() {
                Column(
                    modifier = Modifier
                        .background(TextFieldDefaults.colors().unfocusedContainerColor)
                        .clickable(true, onClick = { dropdown_expanded.value = true })
                ) {
                    Text(
                        text = if (send_target.value.first != null) send_target.value.first!!.name else (if (send_target.value.second != null) {
                            send_target.value.second!!.name
                        } else "Click to select an Account/Friend"),
                        color = TextFieldDefaults.colors().unfocusedTextColor,
                        modifier = Modifier
                            .padding(start = 16.dp, top = 10.dp, bottom = 10.dp),
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = TextFieldDefaults.colors().unfocusedTextColor
                    )
                }
                DropdownMenu(expanded = dropdown_expanded.value, onDismissRequest = {
                    dropdown_expanded.value = false
                }) {
                    for (friend in state.user.getFriends()) {
                        DropdownMenuItem({ Text(friend.name) }, onClick = {
                            send_target.value = Pair(null, friend)
                            dropdown_expanded.value = false;
                        })
                    }
                    for (account in state.accounts) {
                        DropdownMenuItem({ Text(account.name) }, onClick = {
                            send_target.value = Pair(account, null)
                            dropdown_expanded.value = false;
                        })
                    }

                }
            }
            TextField(amount_state, placeholder = { Text("Enter Amount") })
        }
    }

    Column(modifier = modifier.padding(horizontal = 10.dp)) {
        Column(Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Send",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    painter = rememberVectorPainter(Icons.Outlined.CompareArrows),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .width(icon_size)
                        .height(icon_size)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp), horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Add Target",
                    style = MaterialTheme.typography.titleMedium
                )
                Icon(
                    rememberVectorPainter(Icons.Default.Add), contentDescription = null,
                    tint = MaterialTheme.extendedColorSchemes.warning.color,
                    modifier = Modifier.clickable(
                        enabled = true,
                        onClick = { show_add_target.value = true }
                    )
                )
            }
            if (state.accounts.isEmpty()) {
                Text(
                    text = "No accounts to transfer from/to",
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            if (state.user.getFriends().isEmpty() && state.accounts.count() <= 1) {
                Text(
                    text = "No saved friends and accounts not enough accounts",
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
            LazyColumn() {
                items(items = state.user.getFriends()) {
//                    Row(
//                        modifier = Modifier.fillMaxWidth().clickable {
//                            amount_state.clearText()
//                            phone_state.clearText()
////                            phone_state.setTextAndPlaceCursorAtEnd(it.name)
//                            show_send.value = true
//                        }.padding(vertical = 8.dp, horizontal = 4.dp)
//                    ) {
//                        Text(it.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
//                        Text("Send", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.extendedColorSchemes.warning.color)
//                    }
                    Column() {
                        HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = 3.dp)
                        AccountComponent(account_friend = Pair(null, it), on_click = {
                            selection.value = it
                        })
                    }
                }
                items(items = state.accounts) {
                    Column() {
                        HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = 3.dp)
                        AccountComponent(account_friend = Pair(it, null), on_click = {
                            selection.value = it
                        })

                    }
//                    Row(
//                        modifier = Modifier.fillMaxWidth().clickable {
//                            amount_state.clearText()
//                            phone_state.clearText()
////                            phone_state.setTextAndPlaceCursorAtEnd(it.name)
//                            show_send.value = true
//                        }.padding(vertical = 8.dp, horizontal = 4.dp)
//                    ) {
//                        Text(it.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
//                        Text("Send", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.extendedColorSchemes.warning.color)
//                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.secondary, thickness = 3.dp)

        }
        NavBarComponent(Modifier, nav)
    }
}

@PreviewApp
@Composable
fun SendPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())
    vm.addAccount(createRandomAccount())

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) { innerPadding ->
            SendPage(Modifier.padding(innerPadding), nav, vm)
        }
    }

}
