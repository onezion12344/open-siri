package com.opensiri.agent.bootstrap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFBEB1FD),
                background = Color(0xFF12101B),
                surface = Color(0xFF181525),
            )) {
                PreviewScreen(
                    edition = if (BuildConfig.FLAVOR == "complete") "Complete" else "Bootstrap",
                    verify = {
                        PreviewIntegrity.check(
                            open = { assets.open("bootstrap-aarch64.zip") },
                            size = 30542758L, sha256 = BuildConfig.BOOTSTRAP_SHA,
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PreviewScreen(edition: String, verify: () -> PreviewIntegrity.Result) {
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<PreviewIntegrity.Result?>(null) }
    val scope = rememberCoroutineScope()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text("OPEN SIRI  /  ANDROID", color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge)
            Text("Setup preview", style = MaterialTheme.typography.headlineLarge)
            Text("$edition edition · Validation build", style = MaterialTheme.typography.titleMedium)
            Text("Inspect this package without installing or starting an agent.")
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Packaged ARM64 archive", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when {
                            busy -> "Checking archive integrity…"
                            result == PreviewIntegrity.Result.MATCH -> "Archive verified. No files were extracted."
                            result == PreviewIntegrity.Result.MISSING -> "Archive missing. This package is incomplete."
                            result == PreviewIntegrity.Result.MISMATCH -> "Archive did not match the pinned release."
                            result == PreviewIntegrity.Result.UNREADABLE -> "The archive could not be read."
                            else -> "Ready for an offline integrity check."
                        },
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    Button(
                        enabled = !busy,
                        onClick = {
                            busy = true
                            scope.launch {
                                try {
                                    result = withContext(Dispatchers.IO) { verify() }
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    ) { Text("Verify archive") }
                }
            }
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Runtime not enabled", style = MaterialTheme.typography.titleMedium)
                    Text("No internet, microphone, accessibility service, boot jobs, or provider sign-in in this build.")
                    if (edition == "Complete") {
                        Text("The complete offline runtime is not packaged. This edition verifies the shared archive only.")
                    }
                }
            }
        }
    }
}
