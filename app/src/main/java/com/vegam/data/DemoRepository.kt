package com.vegam.data

import android.content.Context
import android.os.SystemClock
import com.vegam.core.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/** One process-local serialized mutation owner; UI observes only committed snapshots. */
class DemoRepository(context: Context) {
    private val db = DemoDatabase.open(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private sealed interface Operation {
        data class Trace(val samples: List<GeoSample>) : Operation
        data class Apply(val command: Command) : Operation
        data class Delete(val result: CompletableDeferred<Boolean>) : Operation
    }
    private val commands = Channel<Operation>(Channel.UNLIMITED)
    private val reducer = Rescue()
    private val mutable = MutableStateFlow<State?>(null)
    val state = mutable.asStateFlow()
    val error = MutableStateFlow<String?>(null)
    val ready = MutableStateFlow(false)
    val audioStatus = MutableStateFlow<AudioResult?>(null)
    val explanation = MutableStateFlow<SelectedExplanation?>(null)
    // No native runtime is verified; null keeps inference unconditionally disabled.
    private val effects = SafetySession(AssetAudio(context.applicationContext), null,
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
        { audioStatus.value=it }, { explanation.value=it })
    fun foreground(value: Boolean) { effects.foreground(value) }
    fun lowMemory() { effects.interrupt() }
    fun explain() { effects.explain() }
    private val seed: List<Contact>
    val geometry: List<List<Pair<Double, Double>>>
    private val prevent: Prevent
    private val matcher: GeoMatcher
    init {
        val fixture = JSONObject(context.assets.open("demo_incident.json").bufferedReader().use { it.readText() })
        seed = fixture.getJSONArray("recipients").let { a -> (0 until a.length()).map {
            val c = a.getJSONObject(it)
            Contact(c.getString("id"), c.getString("name"), c.getString("relation") != "pending invite")
        } }
        val corridor = CorridorLoader.load(runCatching {
            context.assets.open("demo_corridor.geojson").bufferedReader().use { it.readText() }
        }.getOrNull())
        geometry=corridor.lines; prevent=Prevent(corridor.hazards)
        matcher=GeoMatcher(corridor.roads,java.util.UUID.randomUUID().toString())
        scope.launch {
            try {
                val saved = db.store().load()?.let { Codec.decode(it.json) } ?: State(contacts = seed)
                mutable.value = reducer.reduce(saved, Command.Restore, System.currentTimeMillis(), SystemClock.elapsedRealtime()).also { db.store().save(it) }
                ready.value = true
                for (operation in commands) {
                    val current = mutable.value ?: continue
                    if (operation is Operation.Delete) {
                        val pending = current.incident?.jobs?.any { it.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED) } == true
                        if (current.trip || current.incident?.active == true || pending) operation.result.complete(false)
                        else {
                            db.store().reset()
                            prevent.clear(); matcher.reset()
                            mutable.value = State(contacts = seed)
                            operation.result.complete(true)
                        }
                        continue
                    }
                    if (operation is Operation.Trace) {
                        if (!current.trip || current.incident?.active == true) continue
                        var cue: String? = null
                        val reasons = mutableListOf<Reason>()
                        for (sample in operation.samples.take(100)) {
                            val result=matcher.match(sample)
                            val approach=result.approach
                            if (approach != null) cue=prevent.evaluate(approach,false) ?: cue
                            else reasons += Reason("graph","sample-${sample.elapsed}",result.reason)
                        }
                        val next=current.copy(cue=cue, recap=(current.recap+prevent.reasons+reasons).distinct().takeLast(100))
                        db.store().save(next); mutable.value=next
                        continue
                    }
                    val cmd=(operation as Operation.Apply).command
                    if (cmd == Command.Start) { matcher.reset(); prevent.clear() }
                    val next = reducer.reduce(current, cmd, System.currentTimeMillis(), SystemClock.elapsedRealtime())
                    if (next != current) { db.store().save(next); mutable.value = next }
                }
            } catch (e: Exception) {
                // Fail closed: never replace unreadable data with a silently fresh incident.
                ready.value = false; error.value = "Local storage unavailable. Simulation stopped. Restart after checking storage."
            }
        }
        scope.launch(Dispatchers.Main.immediate) { state.collect { s -> if (s != null) effects.observe(s) } }
        scope.launch { while (isActive) { delay(1000); state.value?.incident?.let { send(Command.Tick(it.generation)) } } }
    }
    fun trace(samples: List<GeoSample>) { if (ready.value) commands.trySend(Operation.Trace(samples)) }
    fun send(c: Command) {
        // Tick calls do not touch owner-confined effects. UI commands cancel before disk I/O.
        if (c !is Command.Tick) effects.before(c)
        if (ready.value) commands.trySend(Operation.Apply(c))
    }
    fun view(actor: String): Incident? = state.value?.let { reducer.view(it, actor) }
    suspend fun deleteCompleted(): Boolean {
        if (!ready.value) return false
        effects.interrupt()
        val result = CompletableDeferred<Boolean>()
        commands.send(Operation.Delete(result))
        return withTimeoutOrNull(5_000) { result.await() } ?: false
    }
}
