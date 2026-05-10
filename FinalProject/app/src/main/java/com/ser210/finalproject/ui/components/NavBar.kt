package com.ser210.finalproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ser210.finalproject.ui.AppDests
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

// TODO: Remove Button Colors When Done
@Composable
fun NavBarComponent(modifier: Modifier = Modifier, nav: NavController) {
    val rounding = 50.dp
    val button_color = ButtonColors(
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified,
        Color.Unspecified
    )

    Row(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(topStart = rounding, topEnd = rounding)
            )
            .fillMaxWidth()
            .height(75.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                nav.navigate(AppDests.MainMenu.name)
            },
            shape = RectangleShape,
            colors = button_color,
            enabled = nav.currentDestination?.route != AppDests.MainMenu.name
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    rememberVectorPainter(Icons.Default.People),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text("Accounts", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Button(
            modifier = Modifier.weight(1.2f),
            onClick = {
                nav.navigate(AppDests.AllTransactions.name)
            },
            shape = RectangleShape,
            colors = button_color,
            enabled = nav.currentDestination?.route != AppDests.AllTransactions.name
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    rememberVectorPainter(Icons.AutoMirrored.Filled.FormatListBulleted),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Transactions", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                nav.navigate(AppDests.Send.name)
            },
            shape = RectangleShape,
            colors = button_color,
            enabled = nav.currentDestination?.route != AppDests.Send.name
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    rememberVectorPainter(Icons.AutoMirrored.Filled.Send),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Send", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}


@PreviewApp
@Composable
fun Preview() {
    val nav = rememberNavController()
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) { innerPadding ->
            NavBarComponent(Modifier.padding(innerPadding), nav)
        }
    }
}