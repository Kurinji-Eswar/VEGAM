package com.vegam.core

import kotlinx.coroutines.*

/** Inference adapter receives IDs only: never coordinates, names, fixture prose or raw traces. */
fun interface SelectionRuntime {
    suspend fun select(allowedIds: Set<String>): String?
}
class AssistantSelector(private val runtime: SelectionRuntime?, private val scope: CoroutineScope) {
    private var request = 0L
    private var work: kotlinx.coroutines.Job? = null
    fun cancel() { request++; work?.cancel(); work = null }
    /** Call on one owner dispatcher. The template is synchronous, model selection is optional. */
    fun explain(incident: Incident, current: () -> Incident?, publish: (Explanation) -> Unit) {
        cancel()
        publish(Explanations.default(incident))
        val adapter = runtime ?: return
        val id = request
        work = scope.launch {
            val selected = try {
                withTimeoutOrNull(2_000) { adapter.select(Explanations.allowed(incident).map { it.name }.toSet()) }
            } catch (cancelled: CancellationException) { throw cancelled }
              catch (_: Exception) { null }
            val latest = current()
            if (id == request && latest?.id == incident.id && latest.revision == incident.revision)
                publish(Explanations.select(latest, incident.revision, selected))
        }
    }
}
