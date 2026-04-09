package co.mesquitalabs.accel_donut

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import co.mesquitalabs.accel_donut.services.AccelService
import co.mesquitalabs.accel_donut.ui.screens.HomeScreen
import co.mesquitalabs.accel_donut.ui.theme.Accel_donutTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkPermissionsAndStartService()

        setContent {
            Accel_donutTheme {
                HomeScreen()
            }
        }
    }

    private fun checkPermissionsAndStartService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            } else {
                startAccelService()
            }
        } else {
            startAccelService()
        }
    }

    private fun startAccelService() {
        val serviceIntent = Intent(this, AccelService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }
}
