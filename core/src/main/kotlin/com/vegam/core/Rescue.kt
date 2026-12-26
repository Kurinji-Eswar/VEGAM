package com.vegam.core

import java.util.UUID

enum class Phase { CHECKING, INTERRUPTED, QUEUED, SUBMITTED, CANCELLED, EXPIRED, CORRECTED, CLOSED }
enum class Delivery { QUEUED_OFFLINE, ACCEPTED, DELIVERED, ACKNOWLEDGED, FAILED, EXPIRED, CANCELLED, CORRECTED }
data class Fix(val lat: Double, val lon: Double, val accuracy: Double, val capturedUtc: Long)
data class Contact(val id: String, val name: String, val eligible: Boolean)
data class Job(val recipient: String, val kind: String = "ALERT", val version: Int = 1,
    val status: Delivery = Delivery.QUEUED_OFFLINE, val acceptedAt: Long? = null)
data class Event(val sequence: Int, val kind: String, val at: Long)
data class Incident(val id: String, val phase: Phase, val trigger: String, val at: Long,
    val fix: Fix?, val recipients: List<String>, val generation: Int = 1,
    val deadline: Long = 0, val expiry: Long = 0, val revision: Int = 1,
    val jobs: List<Job> = emptyList(), val events: List<Event> = emptyList()) {
    val active get() = phase in setOf(Phase.CHECKING, Phase.INTERRUPTED, Phase.QUEUED, Phase.SUBMITTED) ||
        jobs.any { it.kind == "CORRECTION" && it.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED) }
}
data class State(val trip: Boolean = false, val speed: Double? = null, val fix: Fix? = null,
    val incident: Incident? = null, val contacts: List<Contact> = emptyList(),
    val online: Boolean = false, val failArun: Boolean = false, val cue: String? = null,
    val lastUtc: Long = 0, val clockQuarantined: Boolean = false,
    val recap: List<Reason> = emptyList(), val language: String = "en", val haptics: Boolean = true)

sealed interface Command {
    data class Settings(val language: String, val haptics: Boolean) : Command
    data object Start : Command
    data object End : Command
    data class Sample(val impact: Boolean = false, val speedLoss: Boolean = false,
        val rotation: Boolean = false, val changedMotion: Boolean = false,
        val speed: Double? = null, val fix: Fix? = null) : Command
    data object Manual : Command
    data object DiscardQuarantined : Command
    data object Safe : Command
    data object Help : Command
    data class Tick(val generation: Int) : Command
    data object Restore : Command
    data object Resume : Command
    data class Retry(val recipient: String) : Command
    data object Close : Command
    data class Network(val enabled: Boolean) : Command
    data class FailArun(val enabled: Boolean) : Command
    data class Consent(val id: String, val eligible: Boolean) : Command
    data class Acknowledge(val actor: String, val incidentId: String, val version: Int = 1) : Command
    data class Cue(val text: String?) : Command
}

/** Pure synthetic orchestration, not a collision detector. nowElapsed is never persisted across boots. */
class Rescue(private val newId: () -> String = { UUID.randomUUID().toString() }) {
    fun reduce(s: State, command: Command, nowUtc: Long, nowElapsed: Long): State {
        val pending = s.incident?.jobs?.any { it.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED, Delivery.FAILED) } == true
        val uncertain = nowUtc < s.lastUtc || (command == Command.Restore && s.lastUtc == 0L && pending)
        var state = s.copy(lastUtc = maxOf(nowUtc, s.lastUtc), clockQuarantined = s.clockQuarantined || uncertain)
        var i = s.incident
        fun record(next: Incident, kind: String): Incident = next.copy(revision = next.revision + 1,
            events = next.events + Event(next.events.size + 1, kind, nowUtc))
        fun create(phase: Phase, trigger: String) = Incident(newId(), phase, trigger, nowUtc, s.fix,
            s.contacts.filter { it.eligible }.map { it.id }, deadline = nowElapsed + 20_000)
        fun escalate(current: Incident): Incident = record(current.copy(phase = Phase.QUEUED,
            expiry = nowUtc + 600_000, jobs = current.recipients.filter { id ->
                s.contacts.any { it.id == id && it.eligible }
            }.map { Job(it) }), "QUEUED")
        when (command) {
            is Command.Settings -> state = state.copy(language = if (command.language == "ta") "ta" else "en", haptics = command.haptics)
            Command.Start -> state = state.copy(trip = true, cue = null)
            Command.End -> state = state.copy(trip = false, speed = null, cue = null)
            is Command.Sample -> if (s.trip) {
                state = state.copy(speed = command.speed, fix = command.fix)
                if (i?.active != true && command.impact && command.changedMotion &&
                    (command.speedLoss || command.rotation)) {
                    i = record(create(Phase.CHECKING, "POSSIBLE_CRASH").copy(fix = command.fix), "CHECKING")
                }
            }
            Command.Manual -> if (i?.active != true) i = escalate(create(Phase.QUEUED, "MANUAL"))
            Command.Help -> if (i?.phase in setOf(Phase.CHECKING, Phase.INTERRUPTED)) i = escalate(i!!)
            Command.Resume -> if (i?.phase == Phase.INTERRUPTED) i = record(i.copy(
                phase = Phase.CHECKING, generation = i.generation + 1, deadline = nowElapsed + 20_000), "RESUMED")
            Command.Restore -> {
                state = state.copy(trip = false, speed = null, cue = null, online = false)
                if (i?.phase == Phase.CHECKING) i = record(i.copy(phase = Phase.INTERRUPTED,
                    generation = i.generation + 1), "INTERRUPTED")
            }
            Command.DiscardQuarantined -> if (state.clockQuarantined && i != null &&
                i.jobs.any { it.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED, Delivery.FAILED) }) {
                // Preserve acceptance timestamps and audit history; this is expiry, not a recall.
                i = record(i.copy(phase = Phase.EXPIRED, jobs = i.jobs.map {
                    if (it.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED, Delivery.FAILED)) it.copy(status = Delivery.EXPIRED) else it
                }), "QUARANTINE_DISCARDED_NOT_RECALLED")
            }
            Command.Safe -> if (i?.active == true && i.phase != Phase.CORRECTED) {
                val submitted = i.jobs.filter { it.kind == "ALERT" && it.acceptedAt != null }
                val originals = i.jobs.map { if (it.acceptedAt == null) it.copy(status = Delivery.CANCELLED) else it }
                i = record(i.copy(phase = if (submitted.isEmpty()) Phase.CANCELLED else Phase.CORRECTED,
                    generation = i.generation + 1, jobs = originals + submitted.map {
                        Job(it.recipient, "CORRECTION", 2)
                    }), if (submitted.isEmpty()) "CANCELLED" else "CORRECTED")
            }
            is Command.Retry -> if (i != null) {
                val jobs = i.jobs.map { if (it.recipient == command.recipient && it.status == Delivery.FAILED)
                    it.copy(status = Delivery.QUEUED_OFFLINE) else it }
                if (jobs != i.jobs) i = record(i.copy(jobs = jobs), "RETRY")
            }
            Command.Close -> if (i != null && i.phase != Phase.CHECKING && i.phase != Phase.INTERRUPTED &&
                i.jobs.none { it.status == Delivery.QUEUED_OFFLINE || it.status == Delivery.ACCEPTED })
                i = record(i.copy(phase = Phase.CLOSED), "CLOSED")
            is Command.Network -> state = state.copy(online = command.enabled)
            is Command.FailArun -> state = state.copy(failArun = command.enabled)
            is Command.Consent -> state = state.copy(contacts = s.contacts.map {
                if (it.id == command.id) it.copy(eligible = command.eligible) else it
            })
            is Command.Cue -> state = state.copy(cue = if (s.trip && i?.active != true) command.text else null)
            is Command.Acknowledge -> {
                if (i == null || command.incidentId != i.id || !canRead(state, command.actor)) return state
                val jobs = i.jobs.map {
                    if (it.recipient == command.actor && it.version == command.version &&
                        it.status == Delivery.DELIVERED) it.copy(status = Delivery.ACKNOWLEDGED) else it
                }
                if (jobs != i.jobs) i = record(i.copy(jobs = jobs), "ACK:${command.actor}:${command.version}")
            }
            is Command.Tick -> if (i?.phase == Phase.CHECKING && command.generation == i.generation &&
                nowElapsed >= i.deadline) i = escalate(i.copy(trigger = "CHECK_TIMEOUT"))
        }
        // Every retry rechecks consent and expiry BEFORE simulated acceptance.
        if (i != null) {
            val jobs = i.jobs.map { job ->
                when {
                    state.clockQuarantined && job.status in setOf(Delivery.QUEUED_OFFLINE, Delivery.ACCEPTED) -> job
                    job.status == Delivery.QUEUED_OFFLINE && nowUtc >= i!!.expiry -> job.copy(status = Delivery.EXPIRED)
                    job.status == Delivery.QUEUED_OFFLINE && state.contacts.none { it.id == job.recipient && it.eligible } -> job.copy(status = Delivery.CANCELLED)
                    job.status == Delivery.QUEUED_OFFLINE && state.online -> if (state.failArun && job.recipient == "demo-contact-2")
                        job.copy(status = Delivery.FAILED) else job.copy(status = Delivery.ACCEPTED, acceptedAt = nowUtc)
                    job.status == Delivery.ACCEPTED && nowUtc >= (job.acceptedAt ?: nowUtc) + 2_000 -> job.copy(status = Delivery.DELIVERED)
                    else -> job
                }
            }
            if (jobs != i.jobs) {
                val phase = when {
                    i.phase == Phase.CORRECTED -> Phase.CORRECTED
                    jobs.any { it.acceptedAt != null } -> Phase.SUBMITTED
                    jobs.any { it.status == Delivery.EXPIRED } -> Phase.EXPIRED
                    else -> i.phase
                }
                i = record(i.copy(jobs = jobs, phase = phase), "DELIVERY_UPDATED")
            }
        }
        return state.copy(incident = i, cue = if (i?.active == true) null else state.cue)
    }
    fun canRead(s: State, actor: String): Boolean = actor == "rider" ||
        (s.contacts.any { it.id == actor && it.eligible } &&
            s.incident?.jobs?.any { it.recipient == actor && it.acceptedAt != null } == true)
    fun view(s: State, actor: String): Incident? {
        if (!canRead(s, actor)) return null
        return s.incident?.let { if (actor == "rider") it else it.copy(
            recipients = listOf(actor), jobs = it.jobs.filter { j -> j.recipient == actor },
            events = it.events.filter { e -> !e.kind.startsWith("ACK:") || e.kind.startsWith("ACK:$actor:") }) }
    }
}
