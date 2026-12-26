package com.vegam

import android.app.Activity
import androidx.compose.runtime.Composable
import com.vegam.data.DemoRepository

/** Offline variant intentionally contains no Mappls or Android location runtime dependency. */
interface PilotLocationController { fun start(); fun stop(); fun destroy() }
fun createPilotLocationController(activity: Activity, onFix: (com.vegam.core.Fix, Double?) -> Unit): PilotLocationController = object : PilotLocationController {
    override fun start() = Unit
    override fun stop() = Unit
    override fun destroy() = Unit
}
@Composable fun PilotMap(repo: DemoRepository) = Corridor(repo)
