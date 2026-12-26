package com.vegam

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun HoldSos(onConfirm: () -> Unit) {
    val text=UiStrings(LocalContext.current.resources)
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val confirm by rememberUpdatedState(onConfirm)
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(pressed) {
        progress = 0f
        if (pressed) {
            val start = android.os.SystemClock.elapsedRealtime()
            while (progress < 1f) {
                delay(20)
                progress = ((android.os.SystemClock.elapsedRealtime() - start) / 2000f).coerceAtMost(1f)
            }
            confirm()
        }
    }
    Button(onClick = {}, interactionSource = interactions,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)) { Text(text(R.string.hold_sos)) }
    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
}
