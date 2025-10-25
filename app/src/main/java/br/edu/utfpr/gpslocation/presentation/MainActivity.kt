package br.edu.utfpr.gpslocation.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import br.edu.utfpr.gpslocation.presentation.ui.TrackingScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var hasPermission by remember { mutableStateOf(false) }
            val permissionLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    hasPermission = permissions.values.all { it }
                    if (hasPermission) startTracking()
                }

            val permissions = arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.FOREGROUND_SERVICE
            )

            LaunchedEffect(Unit) {
                hasPermission = permissions.all {
                    ContextCompat.checkSelfPermission(this@MainActivity, it) ==
                            PackageManager.PERMISSION_GRANTED
                }
                if (!hasPermission) permissionLauncher.launch(permissions)
            }

            TrackingScreen(
                onStartTracking = { startTracking() },
                onStopTracking = { stopTracking() }
            )
        }
    }

    private fun startTracking() {
        startService(Intent(this, TrackingService::class.java))
    }

    private fun stopTracking() {
        stopService(Intent(this, TrackingService::class.java))
    }
}
