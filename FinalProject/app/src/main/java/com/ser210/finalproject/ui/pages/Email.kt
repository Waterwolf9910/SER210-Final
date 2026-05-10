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
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.AppDests
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.ui.theme.extendedColorSchemes
import com.ser210.finalproject.utils.PreviewApp
import kotlinx.coroutines.launch

@Composable
fun EmailPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 300.dp
    val button_color = ButtonColors(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
    )

//    val vm: MainViewModel = viewModel()
    val state = vm.state.collectAsState()
    val email_state = rememberTextFieldState()
    val scope = rememberCoroutineScope()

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
//        Text("If an account does not exist for this email, you will be directed to the signup screen", Modifier.width(270.dp))
        TextField(state = email_state, placeholder = {Text("Enter Email")})
        Button(
            modifier = Modifier.padding(36.dp),
            onClick = {
                scope.launch {
                    val email = email_state.text.toString();
                    vm.setEmail(email)
                    val exists = vm.loginExists(email)

                    if (exists) {
                        nav.navigate(AppDests.Login.name)
                    } else {
                        nav.navigate(AppDests.Signup.name)
                    }
                }
            },
            colors = button_color
        ) {
            Text(
                text = "Sign In/Up",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@PreviewApp
@Composable
fun EmailPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> EmailPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
