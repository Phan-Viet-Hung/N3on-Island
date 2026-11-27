package com.n3on.island

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(this)) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF111115))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "N3ON ISLAND CONTROL",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (hasOverlay) "Overlay Permission: GRANTED" else "Overlay Permission: REQUIRED",
                    color = if (hasOverlay) Color(0xFF22C55E) else Color(0xFFEF4444),
                    fontSize = 14.sp
                )

                Button(
                    onClick = {
                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        } else {
                            hasOverlay = true
                            startIslandService(null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (hasOverlay) "Start / Keep Island Running" else "Grant Overlay Permission")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            IslandEventBus.pushMedia("Night Drive", "N3ON", 0.64f)
                            startIslandService("media_test")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Media")
                    }
                    Button(
                        onClick = {
                            IslandEventBus.pushTimer("Focus Block", 180, 600)
                            startIslandService("timer_test")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Timer")
                    }
                    Button(
                        onClick = {
                            IslandEventBus.pushAlert("System Ping", "Live state expanded")
                            startIslandService("alert_test")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Alert")
                    }
                }

                Button(
                    onClick = { stopService(Intent(this@MainActivity, IslandOverlayService::class.java)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Stop Overlay Service")
                }
            }
        }
    }

    private fun startIslandService(cmd: String?) {
        val intent = Intent(this, IslandOverlayService::class.java).apply {
            if (cmd != null) putExtra("cmd", cmd)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
