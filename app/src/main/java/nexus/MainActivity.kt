package nexus

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private var enabled by mutableStateOf(false)

    override fun onResume() {
        super.onResume()
        enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Player.init(this)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { Screen() }
            }
        }
    }

    @Composable
    private fun Screen() {
        val p = Player.prefs
        val status by Player.status.collectAsState()
        var auto by remember { mutableStateOf(p.getBoolean("auto", true)) }
        var lang by remember { mutableStateOf(p.getString("lang", "Auto")) }
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("NEXUS Voice", style = MaterialTheme.typography.headlineMedium)
            Text(getString(R.string.why))
            Text(if (enabled) "Service is on. Open ChatGPT and chat normally." else "Service is off.")
            Button({ startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
                Text(if (enabled) "Accessibility settings" else "Enable Accessibility")
            }
            Row { Text("Auto Read", Modifier.weight(1f)); Switch(auto, {
                auto = it; p.edit().putBoolean("auto", it).apply(); if (!it) Player.stop()
            }) }
            Text("Playback: $status")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ Player.pause() }) { Text("Pause") }
                Button({ Player.resume() }) { Text("Resume") }
                Button({ Player.stop() }) { Text("Stop") }
            }
            Button({ sendBroadcast(Intent("nexus.READ").setPackage(packageName)) }, enabled = enabled) { Text("Read latest reply") }
            Text("Language: $lang")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Auto", "Bengali", "English").forEach {
                    OutlinedButton({ lang = it; p.edit().putString("lang", it).apply() }) { Text(it) }
                }
            }
            listOf("speed" to "Speed", "pitch" to "Pitch").forEach { (key, label) ->
                var v by remember { mutableFloatStateOf(p.getFloat(key, 1f)) }
                Text("$label ${"%.1f".format(v)}")
                Slider(v, { v = it; p.edit().putFloat(key, it).apply() }, valueRange = 0.5f..2f)
            }
            Button({ Player.stop(); Player.add("This is NEXUS. আমি আপনার উত্তর পড়ে শোনাব।") }) { Text("Test voice") }
        }
    }
}
