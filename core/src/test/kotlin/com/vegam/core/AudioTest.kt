package com.vegam.core
import org.junit.Assert.*
import org.junit.Test
class AudioTest {
    private class Fake : LocalAudio {
        var cancelled=0; var calls=0
        val callbacks=mutableListOf<(AudioResult)->Unit>()
        override fun play(cueId: String, language: String, done: (AudioResult)->Unit): AudioHandle {
            calls++; callbacks+=done; return AudioHandle { cancelled++ }
        }
    }
    @Test fun A10_checkInStopsPlaybackAndIgnoresLateCallback() {
        val fake=Fake(); val results=mutableListOf<AudioResult>(); val gate=AudioGate(fake,results::add)
        gate.play("school_crossing","en"); gate.block(true)
        fake.callbacks.first()(AudioResult.COMPLETED)
        assertEquals(1,fake.cancelled); assertTrue(results.isEmpty())
        gate.play("school_crossing","en"); assertEquals(1,fake.calls)
    }
    @Test fun A19_interruptionStopsAndReplacementRejectsOldCallbacks() {
        val fake=Fake(); val results=mutableListOf<AudioResult>(); val gate=AudioGate(fake,results::add)
        gate.play("a","en"); gate.stop(); gate.play("b","ta")
        fake.callbacks[0](AudioResult.FAILED); assertTrue(results.isEmpty())
        fake.callbacks[1](AudioResult.COMPLETED); assertEquals(listOf(AudioResult.COMPLETED),results)
    }
    @Test fun backendFailureCannotCrashSafetyCoordinator() {
        val results=mutableListOf<AudioResult>()
        val gate=AudioGate(object: LocalAudio {
            override fun play(cueId:String,language:String,done:(AudioResult)->Unit):AudioHandle = error("device failure")
        },results::add)
        gate.play("school_crossing","en"); assertEquals(listOf(AudioResult.FAILED),results)
    }
    @Test fun missingRecordingIsExplicitAndSynchronousCompletionReleasesHandle() {
        var released=false; val results=mutableListOf<AudioResult>()
        val gate=AudioGate(object: LocalAudio { override fun play(cueId:String,language:String,done:(AudioResult)->Unit):AudioHandle {
            done(AudioResult.MISSING_RECORDING); return AudioHandle { released=true }
        } },results::add)
        gate.play("a","ta"); assertTrue(released); assertEquals(listOf(AudioResult.MISSING_RECORDING),results)
    }
}
