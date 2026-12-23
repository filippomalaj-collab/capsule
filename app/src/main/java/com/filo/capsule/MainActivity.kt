package com.filo.capsule

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat

class MainActivity : ComponentActivity() {
    private var tick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SetupScreen(tick) }
    }

    override fun onResume() {
        super.onResume()
        tick++
    }
}

@Composable
fun SetupScreen(tick: Int) {
    val ctx = LocalContext.current
    val scheme = if (Build.VERSION.SDK_INT >= 31) dynamicDarkColorScheme(ctx) else darkColorScheme()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize()) {
            val overlayOk = remember(tick) { Settings.canDrawOverlays(ctx) }
            val listenerOk = remember(tick) {
                NotificationManagerCompat.getEnabledListenerPackages(ctx).contains(ctx.packageName)
            }
            Column(
                Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Capsule", style = MaterialTheme.typography.displaySmall)
                Text("Mostra timer, musica e navigazione in cima allo schermo.")

                Text(if (overlayOk) "1. Mostra sopra altre app: attivo" else "1. Mostra sopra altre app: da attivare")
                Button(
                    onClick = {
                        ctx.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${ctx.packageName}")
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Concedi permesso overlay") }

                Text(if (listenerOk) "2. Accesso alle notifiche: attivo" else "2. Accesso alle notifiche: da attivare")
                Button(
                    onClick = {
                        ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Concedi accesso notifiche") }

                Button(
                    onClick = {
                        ctx.startForegroundService(Intent(ctx, OverlayService::class.java))
                    },
                    enabled = overlayOk && listenerOk,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Avvia Capsule") }

                OutlinedButton(
                    onClick = { ctx.stopService(Intent(ctx, OverlayService::class.java)) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ferma Capsule") }
            }
        }
    }
}
