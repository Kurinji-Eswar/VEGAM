package com.vegam.core

import kotlinx.coroutines.CoroutineScope

data class SelectedExplanation(val incidentId: String, val revision: Int, val value: Explanation)

/** Owner-dispatcher coordinator. Model output and audio callbacks can never dispatch Rescue commands. */
class SafetySession(audioBackend: LocalAudio, runtime: SelectionRuntime?, scope: CoroutineScope,
    reportAudio: (AudioResult)->Unit, private val publish: (SelectedExplanation?)->Unit) {
    private val audio=AudioGate(audioBackend,reportAudio)
    private val assistant=AssistantSelector(runtime,scope)
    private var state=State()
    private var foreground=true
    private var lastCue: String?=null
    fun interrupt() { audio.stop(); assistant.cancel(); publish(null) }
    fun foreground(value: Boolean) {
        foreground=value
        if (!value) interrupt()
        audio.block(!value || state.incident?.active==true)
    }
    fun before(command: Command) {
        if (command in setOf(Command.Restore,Command.Start,Command.End,Command.Manual,Command.Help) ||
            command is Command.Sample && command.impact || command is Command.Settings) interrupt()
    }
    fun observe(next: State) {
        if (next.incident?.id!=state.incident?.id || next.incident?.revision!=state.incident?.revision || next.trip!=state.trip) {
            assistant.cancel(); publish(null)
        }
        state=next
        audio.block(!foreground || next.incident?.active==true)
        val cue=next.cue
        if (cue==null) audio.stop()
        else if (cue!=lastCue && foreground && next.incident?.active!=true)
            audio.play(if (cue.startsWith("School")) "school_crossing" else "road_conflict",next.language)
        lastCue=cue
    }
    fun explain() {
        val i=state.incident ?: return
        if (!foreground || state.trip || i.phase in setOf(Phase.CHECKING,Phase.INTERRUPTED)) return
        if (state.clockQuarantined) { publish(SelectedExplanation(i.id,i.revision,Explanation.STATUS_ONLY)); return }
        assistant.explain(i,{state.incident}) { publish(SelectedExplanation(i.id,i.revision,it)) }
    }
}
