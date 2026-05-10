package com.ser210.finalproject.ui.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun StartPage(modifier: Modifier = Modifier, nav: NavController, vm: MainViewModel) {
    val icon_size = 300.dp
    val button_color = ButtonColors(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.primary,
    )
//    val vm: MainViewModel = viewModel()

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
            style = MaterialTheme.typography.displayMedium
        )
        Icon(
            modifier = Modifier.size(icon_size),
//                .rotate(180f),
            painter = rememberVectorPainter(Icons.Outlined.Wallet),
            contentDescription = null,
            tint = MaterialTheme.extendedColorSchemes.success.color
        )
        Text(text = "Check overall spending")
        Text(text = "Send money to friends")
        Text(text = "Keep Budgets Easier")

        Button(
            modifier = Modifier.padding(36.dp),
            onClick = {
                nav.navigate(AppDests.Email.name)
            },
            colors = button_color
        ) {
            Text(
                text = "Get Started",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@PreviewApp
@Composable
fun StartPagePreview() {
    val nav = rememberNavController()
    val vm: MainViewModel = viewModel()

    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) {
            innerPadding -> StartPage(Modifier.padding(innerPadding), nav, vm)
        }
    }
}
