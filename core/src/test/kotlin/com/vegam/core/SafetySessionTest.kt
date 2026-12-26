package com.vegam.core

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
class SafetySessionTest {
    private class Audio : LocalAudio {
        var stopped=0; var played=0; var done: ((AudioResult)->Unit)?=null
        override fun play(cueId:String,language:String,done:(AudioResult)->Unit): AudioHandle {
            played++; this.done=done; return AudioHandle { stopped++ }
        }
    }
    private fun incident()=Incident("i",Phase.SUBMITTED,"MANUAL",0,null,emptyList())
    @Test fun A10_rescueCommandPreemptsBeforePersistenceAndRejectsCallback()=runBlocking {
        val audio=Audio(); val results=mutableListOf<AudioResult>()
        val session=SafetySession(audio,null,this,results::add,{})
        session.observe(State(trip=true,cue="School crossing ahead. Slow down."))
        assertEquals(1,audio.played)
        session.before(Command.Sample(impact=true)); assertEquals(1,audio.stopped)
        session.observe(State(trip=true,incident=incident().copy(phase=Phase.CHECKING)))
        audio.done!!(AudioResult.COMPLETED); assertTrue(results.isEmpty())
    }
    @Test fun A19_rescueCancelsRealSelectorWithFakeRuntime()=runBlocking {
        val response=CompletableDeferred<String?>(); val publications=mutableListOf<SelectedExplanation?>()
        val session=SafetySession(Audio(),SelectionRuntime { withContext(NonCancellable) { response.await() } },this,{},publications::add)
        session.observe(State(incident=incident())); session.explain(); yield()
        assertNotNull(publications.last())
        session.before(Command.Manual)
        session.observe(State(incident=incident().copy(id="new",phase=Phase.CHECKING)))
        response.complete("STATUS_ONLY"); yield()
        assertNull(publications.last())
    }
    @Test fun lifecycleAndMemoryStopWorkAndMovingCannotExplain()=runBlocking {
        var calls=0; val results=mutableListOf<SelectedExplanation?>()
        val session=SafetySession(Audio(),SelectionRuntime { calls++; "STATUS_ONLY" },this,{},results::add)
        session.observe(State(trip=true,incident=incident())); session.explain(); yield(); assertEquals(0,calls)
        session.foreground(false); session.observe(State(incident=incident())); session.explain(); yield(); assertEquals(0,calls)
        session.foreground(true); session.explain(); yield(); assertEquals(1,calls)
        session.interrupt(); assertNull(results.last())
    }
    @Test fun defaultOffPublishesImmediateTemplateWithoutRuntime()=runBlocking {
        val results=mutableListOf<SelectedExplanation?>()
        val session=SafetySession(Audio(),null,this,{},results::add)
        session.observe(State(incident=incident())); session.explain()
        assertEquals(Explanations.default(incident()),results.last()!!.value)
    }
}
