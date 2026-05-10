package com.ser210.finalproject.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import com.ser210.finalproject.utils.PreviewApp

@Composable
fun NotificationBarComponent(modifier: Modifier = Modifier) {
    val vm: MainViewModel = viewModel()
    val state = vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setNotifications(granted)
    }

    LaunchedEffect(Unit) {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
        vm.setNotifications(granted)
    }

    Row(modifier = modifier, horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Enable Notifications", fontStyle = FontStyle.Italic, modifier = Modifier.padding(end = 4.dp))
        IconButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                    if (granted) vm.setNotifications(true) else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    vm.setNotifications(true)
                }
            },
            colors = IconButtonColors(MaterialTheme.colorScheme.surfaceVariant,MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.extraSmall
        ) {
            Icon(rememberVectorPainter(if (state.value.notification_enabled) Icons.Default.Check else Icons.Default.Close), null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@PreviewApp
@Composable
fun NotificationBarComponentPreview() {
    FinalProjectTheme {
        Scaffold(Modifier.fillMaxSize()) { innerPadding ->
            NotificationBarComponent(Modifier.padding(innerPadding))
        }
    }
}