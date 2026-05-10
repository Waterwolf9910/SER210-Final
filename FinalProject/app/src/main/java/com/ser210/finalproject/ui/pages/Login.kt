package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.ErrorStatus
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.AppDests
import com.ser210.finalproject.ui.components.ErrorDialogComponent
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun LoginPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 300.dp
    val button_color = ButtonColors(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
    )

    val state = vm.state.collectAsStateWithLifecycle()
    var password_state = rememberTextFieldState("");
    var error = remember { mutableStateOf(ErrorStatus(true)) }
    val scope = rememberCoroutineScope()

    if (!error.value.is_ok) {
        ErrorDialogComponent(
            on_close = {
                error.value = ErrorStatus(true)
            },
            title = "Login",
            message = error.value.message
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
            painter = rememberVectorPainter(Icons.Default.Person),
            contentDescription = null,
            tint = MaterialTheme.extendedColorSchemes.success.color
        )

        TextField(
            value = state.value.email,
            readOnly = true,
            onValueChange = {}
        )
        SecureTextField(state = password_state, placeholder = {Text("Password")}, modifier = Modifier.padding(top = 15.dp))

        Button(
            modifier = Modifier.padding(36.dp),
            onClick = {
                scope.launch {
                    val result = vm.login(password_state.text.toString())
                    if (result.is_ok) {
                        nav.navigate(AppDests.MainMenu.name)
                    }
                    error.value = result;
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
fun LoginPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()
//    val state = viewModel.state.collectAsStateWithLifecycle()

    vm.setEmail("email@example.com")

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
                innerPadding -> LoginPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
