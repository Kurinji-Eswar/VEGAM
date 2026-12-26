package com.vegam

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.vegam.core.*
import com.vegam.data.DemoRepository
import com.vegam.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    companion object { private var repository: DemoRepository? = null }
    private var pilotLocation: PilotLocationController? = null
    override fun onDestroy() { pilotLocation?.destroy(); super.onDestroy() }
    override fun onTrimMemory(level: Int) { super.onTrimMemory(level); repository?.lowMemory() }
    override fun onLowMemory() { super.onLowMemory(); repository?.lowMemory() }
    override fun onStart() { super.onStart(); repository?.foreground(true) }
    override fun onStop() {
        repository?.foreground(false)
        super.onStop()
        if (!isChangingConfigurations) repository?.send(Command.Restore)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = repository ?: DemoRepository(applicationContext).also { repository = it }
        pilotLocation = createPilotLocationController(this) { fix, speed -> repo.send(Command.Sample(speed = speed, fix = fix)) }
        setContent { LocalisedDemo(repo) { Demo(repo, pilotLocation!!) } }
    }
}

@Composable
private fun Action(label: String, urgent: Boolean = false, onClick: () -> Unit) {
    Button(onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = if (urgent) LocalVegamColors.current.red else LocalVegamColors.current.teal)) {
        Text(label)
    }
}
@Composable private fun Heading(text: String) { Text(text, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() }) }
@Composable private fun Panel(text: String) {
    Surface(shape = MaterialTheme.shapes.large, border = BorderStroke(1.dp,LocalVegamColors.current.line), modifier = Modifier.fillMaxWidth()) {
        Text(text, Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge)
    }
}
private fun ist(at: Long) = DateTimeFormatter.ofPattern("HH:mm 'IST'").withZone(ZoneId.of("Asia/Kolkata")).format(Instant.ofEpochMilli(at))

@Composable
private fun Demo(repo: DemoRepository, pilotLocation: PilotLocationController) {
    val text=UiStrings(LocalContext.current.resources)
    val state by repo.state.collectAsState()
    val error by repo.error.collectAsState()
    val audioStatus by repo.audioStatus.collectAsState()
    val selection by repo.explanation.collectAsState()
    var screen by remember { mutableStateOf("welcome") }
    var confirm by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val s = state
    val i = s?.incident
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) { while (true) { delay(250); now = SystemClock.elapsedRealtime() } }
    val checking = i?.phase in setOf(Phase.CHECKING, Phase.INTERRUPTED)
    val colors = LocalVegamColors.current
    val view = LocalView.current
    LaunchedEffect(i?.id, i?.phase) {
        if (i?.phase == Phase.CHECKING && s.haptics) view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
    }
    Column(Modifier.fillMaxSize().background(colors.canvas).systemBarsPadding()) {
        Text(text(R.string.demo_banner), Modifier.fillMaxWidth().background(colors.amberTint).padding(12.dp),
            color = colors.amberInk, style = MaterialTheme.typography.bodySmall)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            if (s?.language == "ta") Panel(text(R.string.draft_tamil))
            if (error != null) { Heading(text(R.string.simulation_stopped)); Panel(error!!) }
            else if (s == null) { Heading(text(R.string.opening_demo)) }
            else if (checking && i != null) {
                Panel(text(R.string.check_evidence))
                Heading(if (i.phase == Phase.INTERRUPTED) text(R.string.check_interrupted) else text(R.string.check_question))
                if (i.phase == Phase.CHECKING) {
                    val seconds = ((i.deadline - now + 999) / 1000).coerceAtLeast(0)
                    Box(Modifier.fillMaxWidth().heightIn(min = 220.dp).padding(24.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.matchParentSize()) {
                            val diameter=minOf(size.width,size.height)-20.dp.toPx()
                            val origin=Offset((size.width-diameter)/2,(size.height-diameter)/2)
                            drawArc(colors.surfaceSunk,0f,360f,false,origin,androidx.compose.ui.geometry.Size(diameter,diameter),style=Stroke(12.dp.toPx()))
                            drawArc(colors.red,-90f,360f*seconds/20f,false,origin,androidx.compose.ui.geometry.Size(diameter,diameter),style=Stroke(12.dp.toPx()))
                        }
                        Column(Modifier.padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                            Text("0:${seconds.toString().padStart(2, '0')}",style=MaterialTheme.typography.displayLarge,
                                modifier=Modifier.semantics { contentDescription=text(R.string.countdown_label) })
                            Text(text(R.string.until_queue),textAlign=TextAlign.Center,style=MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (seconds in listOf(20L, 10L, 5L)) Text(text(R.string.countdown_remaining,seconds), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                } else Panel(text(R.string.interrupted_detail))
                Action(text(R.string.safe)) { repo.send(Command.Safe) }
                Spacer(Modifier.height(8.dp))
                Action(text(R.string.need_help), urgent = true) { repo.send(Command.Help); screen = "incident" }
                if (i.phase == Phase.INTERRUPTED) Action(text(R.string.fresh_check)) { repo.send(Command.Resume) }
            } else when (screen) {
                "welcome" -> {
                    Heading(text(R.string.brand))
                    Text(text(R.string.tagline), style = MaterialTheme.typography.headlineMedium)
                    Panel(text(R.string.welcome_detail))
                    Action(text(R.string.explore)) { screen = "permissions" }
                }
                "permissions" -> {
                    Heading(text(R.string.capabilities))
                    Panel(text(R.string.capabilities_detail))
                    Action(text(R.string.review_recipients)) { screen = "recipients" }
                }
                "recipients" -> {
                    Heading(text(R.string.recipients))
                    s.contacts.forEach { Panel("${it.name}\n${if (it.eligible) text(R.string.consent_accepted) else text(R.string.consent_excluded)}") }
                    Action(text(R.string.continue_home)) { screen = "home" }
                }
                "home" -> {
                    Heading(text(R.string.ready_question))
                    Panel(text(R.string.ready_detail,s.contacts.count { it.eligible }))
                    Action(text(R.string.start_trip)) { repo.send(Command.Start); pilotLocation.start(); screen = "trip" }
                    if (i != null) Action(text(R.string.view_incident,i.phase)) { screen = "incident" }
                    Action(text(R.string.manual_sos), urgent = true) { screen = "sos" }
                    Action(text(R.string.settings)) { screen = "settings" }
                }
                "trip" -> {
                    Heading(if (s.trip) text(R.string.journey_active) else text(R.string.trip_ended))
                    Panel(if (s.trip) text(R.string.replay_speed,s.speed?.let { text(R.string.speed_known,it.toInt()) } ?: text(R.string.speed_unknown)) else text(R.string.replay_stopped))
                    s.cue?.let { Panel(text(if (it.startsWith("School")) R.string.school_cue else R.string.road_cue)) }
                    PilotMap(repo)
                    if (s.trip) Action(text(R.string.end_trip)) { pilotLocation.stop(); repo.send(Command.End); screen = "recap" }
                    Action(text(R.string.manual_sos), urgent = true) { screen = "sos" }
                    if (i != null) Action(text(R.string.open_incident,i.phase)) { screen = "incident" }
                    Action(text(R.string.scenario_controls)) { screen = "controls" }
                    Action(text(R.string.home)) { screen = "home" }
                }
                "controls" -> {
                    Heading(text(R.string.scenarios))
                    Panel(text(R.string.scenarios_detail))
                    Action(text(R.string.moving_impact)) { repo.send(Command.Sample(true, true, false, true, 20.0, Fix(10.7905,78.7047,35.0,System.currentTimeMillis()))); screen = "incident" }
                    Action(text(R.string.stationary_impact)) { repo.send(Command.Sample(true, false, true, true)); screen = "incident" }
                    Action(text(R.string.braking)) { repo.send(Command.Sample(speedLoss = true, changedMotion = true, speed = 5.0)) }
                    Action(text(R.string.gps_lost)) { repo.send(Command.Sample()) }
                    Action(if (s.online) text(R.string.offline) else text(R.string.reconnect)) { repo.send(Command.Network(!s.online)) }
                    Action(text(R.string.arun_failure,s.failArun)) { repo.send(Command.FailArun(!s.failArun)) }
                    Action(text(R.string.approach_school)) { repo.trace(listOf(GeoSample(GeoPoint(10.788840,78.703405),38.0,10.0,SystemClock.elapsedRealtime()))) }
                    Action(text(R.string.ambiguous_roads)) { repo.trace(listOf(GeoSample(GeoPoint(10.79136,78.70665),38.0,80.0,SystemClock.elapsedRealtime()))) }
                    Action(text(R.string.return_trip)) { screen = "trip" }
                }
                "sos" -> {
                    Heading(text(R.string.manual_sos))
                    Panel(text(R.string.sos_detail))
                    // Accessible confirmation is available independently of gesture capability.
                    HoldSos { repo.send(Command.Manual); screen = "incident" }
                    Action(text(R.string.confirm_alternative), urgent = true) { confirm = true }
                    Action(text(R.string.cancel)) { screen = if (s.trip) "trip" else "home" }
                }
                "incident" -> {
                    Heading(text(R.string.incident_status))
                    if (s.clockQuarantined) {
                        Panel(text(R.string.clock_quarantine))
                        Action(text(R.string.discard_quarantine)) { repo.send(Command.DiscardQuarantined) }
                    }
                    if (i == null) Panel(text(R.string.no_incident)) else {
                        Panel(text(R.string.incident_summary,i.phase,i.trigger,ist(i.at),i.jobs.count { it.kind == "ALERT" && it.status == Delivery.ACKNOWLEDGED },i.recipients.size))
                        Panel(i.fix?.let { text(R.string.last_location,it.lat,it.lon,ist(it.capturedUtc),it.accuracy.toInt()) } ?: text(R.string.location_unavailable))
                        i.jobs.forEach { j ->
                            Panel("${s.contacts.firstOrNull { it.id == j.recipient }?.name ?: text(R.string.contact)}\n${j.kind}: ${j.status}")
                            if (j.status == Delivery.FAILED) Action(text(R.string.retry_delivery)) { repo.send(Command.Retry(j.recipient)) }
                        }
                        if (!s.trip) {
                            val chosen=if (s.clockQuarantined) Explanation.STATUS_ONLY else selection?.takeIf { it.incidentId==i.id && it.revision==i.revision }?.value ?: Explanations.default(i)
                            Panel(text(explanationResource(chosen)))
                            Action(text(R.string.explain_status)) { repo.explain() }
                        }
                        if (i.active && i.phase != Phase.CORRECTED) Action(if (i.jobs.any { it.acceptedAt != null }) text(R.string.send_correction) else text(R.string.cancel_before_send)) { repo.send(Command.Safe) }
                        Action(if (s.online) text(R.string.offline) else text(R.string.reconnect)) { repo.send(Command.Network(!s.online)) }
                        Action(text(R.string.view_meena)) { screen = "demo-contact-1" }
                        Action(text(R.string.view_arun)) { screen = "demo-contact-2" }
                        Action(text(R.string.test_unauthorised)) { screen = "demo-contact-3" }
                        Action(text(R.string.close_incident)) { repo.send(Command.Close) }
                        Panel(i.events.joinToString("\n") { "${ist(it.at)} · ${it.kind}" })
                    }
                    Action(text(R.string.home)) { screen = "home" }
                }
                "demo-contact-1", "demo-contact-2", "demo-contact-3" -> {
                    val visible = repo.view(screen)
                    if (visible == null) { Heading(text(R.string.access_denied)); Panel(text(R.string.access_detail)) }
                    else {
                        Heading(text(R.string.inbox))
                        Panel("${visible.trigger} · ${ist(visible.at)}\n${visible.fix?.let { text(R.string.contact_location,it.lat,it.lon,it.accuracy.toInt()) } ?: text(R.string.location_unavailable)}")
                        visible.jobs.forEach { j ->
                            Panel("${j.kind}: ${j.status}")
                            if (j.status == Delivery.DELIVERED) Action(text(R.string.acknowledge,j.kind.lowercase())) { repo.send(Command.Acknowledge(screen,visible.id,j.version)) }
                        }
                        Panel(text(R.string.ack_detail))
                    }
                    Action(text(R.string.back_rider)) { screen = "incident" }
                }
                "settings" -> {
                    Heading(text(R.string.settings))
                    Panel(text(R.string.assistant_unavailable))
                    Action(if (s.language == "ta") text(R.string.language_ta) else text(R.string.language_en)) { repo.send(Command.Settings(if (s.language == "ta") "en" else "ta",s.haptics)) }
                    Action(if (s.haptics) text(R.string.haptics_on) else text(R.string.haptics_off)) { repo.send(Command.Settings(s.language,!s.haptics)) }
                    s.contacts.forEach { c -> Action(text(R.string.consent_action,c.name,if (c.eligible) text(R.string.revoke) else text(R.string.accept))) { repo.send(Command.Consent(c.id,!c.eligible)) } }
                    Action(text(R.string.delete_history), urgent = true) { delete = true }
                    Action(text(R.string.scenario_controls)) { screen = "controls" }
                    Action(text(R.string.home)) { screen = "home" }
                }
                "recap" -> {
                    Heading(text(R.string.trip_ended))
                    Panel(text(R.string.trip_ended_detail))
                    s.recap.forEach { Panel(text(R.string.recap_reason,it.hazard,it.code)) }
                    Action(text(R.string.home)) { screen = "home" }
                }
            }
            if (audioStatus == AudioResult.MISSING_RECORDING) Panel(text(R.string.audio_missing))
            if (audioStatus == AudioResult.FAILED) Panel(text(R.string.audio_failed))
            message?.let { Panel(it) }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text(text(R.string.demo_banner)) },
        text = { Text(text(R.string.create_sos_question)) }, confirmButton = { TextButton(onClick = { confirm = false; repo.send(Command.Manual); screen = "incident" }) { Text(text(R.string.create_sos)) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(text(R.string.cancel)) } })
    if (delete) AlertDialog(onDismissRequest = { delete = false }, title = { Text(text(R.string.demo_banner)) },
        text = { Text(text(R.string.delete_question)) }, confirmButton = { TextButton(onClick = {
            delete = false; scope.launch { if (repo.deleteCompleted()) { screen = "welcome"; message = null } else message = text(R.string.resolve_before_delete) }
        }) { Text(text(R.string.delete)) } }, dismissButton = { TextButton(onClick = { delete = false }) { Text(text(R.string.keep)) } })
}

@Composable fun Corridor(repo: DemoRepository) {
    val text=UiStrings(LocalContext.current.resources)
    val colors = LocalVegamColors.current
    if (repo.geometry.isEmpty()) { Panel(text(R.string.graph_missing)); return }
    Canvas(Modifier.fillMaxWidth().height(220.dp).background(colors.mapLand).semantics {
        contentDescription = text(R.string.map_summary)
    }) {
        repo.geometry.forEachIndexed { index, line ->
            val path = Path()
            line.forEachIndexed { n, xy ->
                val x = ((xy.first - 78.700) / .011 * size.width).toFloat()
                val y = size.height - ((xy.second - 10.786) / .010 * size.height).toFloat()
                if (n == 0) path.moveTo(x,y) else path.lineTo(x,y)
            }
            drawPath(path, if (index == 2) colors.mapBarrier else colors.mapRoadEdge, style = Stroke(if (index == 2) 3.dp.toPx() else 12.dp.toPx()))
            if (index != 2) drawPath(path, colors.mapRoad, style = Stroke(8.dp.toPx()))
        }
    }
    Text(text(R.string.map_credit), style = MaterialTheme.typography.bodySmall)
}
