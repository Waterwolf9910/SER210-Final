package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.AppDests
import com.ser210.finalproject.ui.components.ErrorDialogComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar

//data class SignupError(val a: boolean)

@Composable
fun SignupPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 160.dp
    val button_color = ButtonColors(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
    )

//    val vm: MainViewModel = viewModel()
    val state = vm.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val username_state = rememberTextFieldState("");
    val password_state = rememberTextFieldState("");
    val password_validate_state = rememberTextFieldState("");
    val date_state = rememberDatePickerState(Calendar.getInstance().timeInMillis)
    val date_open = remember { mutableStateOf(false) }
    val number_state = rememberTextFieldState()
    val server_error = remember { mutableStateOf(ErrorStatus(true)) }

    if (!server_error.value.is_ok) {
        ErrorDialogComponent(
            on_close = {
                server_error.value = ErrorStatus(true)
            },
            title = "Signup",
            message = server_error.value.message
        )
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Money Manager",
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.displaySmall
        )
        Icon(
            modifier = Modifier.size(icon_size),
//                .rotate(180f),
            painter = rememberVectorPainter(Icons.Outlined.Person),
            contentDescription = null,
            tint = MaterialTheme.extendedColorSchemes.success.color
        )


        TextField(
            state = username_state,
            placeholder = {Text("Enter Username")},
            modifier = Modifier.padding(top = 15.dp)
        )
//        TextField(
//            state = name_state,
//            placeholder = {Text("Enter Name")},
//            modifier = Modifier.padding(top = 15.dp)
//        )
        SecureTextField(
            state = password_state,
            placeholder = {Text("Enter Password")},
            modifier = Modifier.padding(top = 15.dp)
        )
        SecureTextField(
            state = password_validate_state,
            placeholder = {Text("Reenter Password")},
            modifier = Modifier.padding(top = 15.dp)
        )
        Column(
            modifier = Modifier
                .height(60.dp + 30.dp)
                .fillMaxWidth()
                .padding(top = 15.dp, start = 52.dp, end = 52.dp)
                .clickable(enabled = true, onClick = { date_open.value = true }),
        ) {
            Text("Date of Birth", textAlign = TextAlign.Left, modifier = Modifier.padding(bottom = 5.dp))
            Column(modifier = Modifier.background(TextFieldDefaults.colors().unfocusedContainerColor)) {
                Text(
                    text = DateFormat.getDateInstance().format(date_state.selectedDateMillis),
                    color = TextFieldDefaults.colors().unfocusedTextColor,
                    modifier = Modifier.weight(1f)
                        .padding(start = 16.dp, top = 10.dp),
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = TextFieldDefaults.colors().unfocusedTextColor
                )
            }
        }
        TextField(
            state = number_state,
            modifier = Modifier.padding(top = 15.dp),
            placeholder = { Text("Enter Phone Number") }
        )

        if (date_open.value) {
//            Dialog(onDismissRequest = {
//                date_open.value = false
//            }) {
//                DatePicker(state = date_state, )
//            }
            DatePickerDialog(
                onDismissRequest = { date_open.value = false },
                confirmButton = {
                    TextButton(
                        onClick = { date_open.value = false }
                    ) { Text("Select") }
                }
            ) {
                DatePicker(state = date_state)
            }
        }

        Button(
            modifier = Modifier.padding(36.dp),
            onClick = {
                scope.launch {
                    val password = password_state.text.toString()
                    val validator = password_validate_state.text.toString()
                    val dob = date_state.selectedDateMillis
                    val num = number_state.text.toString()

                    if (password != validator) {
                        server_error.value = ErrorStatus(false, "Passwords to not match")
                        return@launch
                    }
                    if (num.isEmpty()) {
                        server_error.value = ErrorStatus(false, "Invalid Phone Number")
                        return@launch
                    }

                    val result = vm.signup(username_state.text.toString(), password, num, dob)

                    if (result.is_ok) {
                        nav.navigate(AppDests.MainMenu.name)
                    }

                    server_error.value = result;
                }

            },
            colors = button_color
        ) {
            Text(
                text = "Sign In",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@PreviewApp
@Composable
fun SignupPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> SignupPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
