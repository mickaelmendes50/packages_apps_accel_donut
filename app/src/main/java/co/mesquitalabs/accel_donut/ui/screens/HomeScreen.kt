package co.mesquitalabs.accel_donut.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import co.mesquitalabs.accel_donut.services.AccelService
import java.util.Locale

@Composable
fun HomeScreen() {
    var accelText by remember { mutableStateOf("Aguardando dados...") }
    val context = LocalContext.current

    DisposableEffect(context) {
        val accelReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val x = intent?.getFloatExtra("accelX", 0f) ?: 0f
                val y = intent?.getFloatExtra("accelY", 0f) ?: 0f
                val z = intent?.getFloatExtra("accelZ", 0f) ?: 0f
                accelText = String.format(Locale.getDefault(), "X: %.2f, Y: %.2f, Z: %.2f", x, y, z)
            }
        }

        val filter = IntentFilter(AccelService.ACTION_READ_ACCEL)

        context.registerReceiver(accelReceiver, filter, Context.RECEIVER_NOT_EXPORTED)

        onDispose {
            context.unregisterReceiver(accelReceiver)
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = accelText, style = MaterialTheme.typography.headlineMedium)
        }
    }
}