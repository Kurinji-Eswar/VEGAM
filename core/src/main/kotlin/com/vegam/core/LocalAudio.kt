package com.vegam.core

fun interface AudioHandle { fun cancel() }
enum class AudioResult { COMPLETED, MISSING_RECORDING, FAILED }
interface LocalAudio { fun play(cueId: String, language: String, done: (AudioResult) -> Unit): AudioHandle }

/** All calls/callbacks are owner-dispatcher confined. Generation fences even a broken late backend. */
class AudioGate(private val backend: LocalAudio, private val report: (AudioResult) -> Unit) {
    private var generation=0L
    private var handle: AudioHandle?=null
    private var blocked=false
    fun stop() { generation++; val old=handle; handle=null; old?.cancel() }
    fun block(value: Boolean) { blocked=value; if (value) stop() }
    fun play(cue: String, language: String) {
        stop()
        if (blocked) return
        val id=generation
        var finished=false
        val next=try { backend.play(cue,language) {
            if (id==generation && !blocked) { finished=true; handle=null; report(it) }
        } } catch (_: Exception) { report(AudioResult.FAILED); return }
        if (finished || id!=generation || blocked) next.cancel() else handle=next
    }
}
