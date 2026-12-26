package com.vegam.core
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
class AssistantTest {
    private val incident = Incident("i",Phase.QUEUED,"MANUAL",0,null,emptyList())
    @Test fun A16_missingAndCorruptRuntimeKeepImmediateTemplate() = runBlocking {
        for (runtime in listOf(null, SelectionRuntime { throw IllegalArgumentException("corrupt model") })) {
            val results=mutableListOf<Explanation>()
            AssistantSelector(runtime,this).explain(incident,{incident},results::add)
            assertEquals(listOf(Explanations.default(incident)),results)
            yield()
            assertTrue(results.all { it==Explanations.default(incident) })
        }
    }
    @Test fun A17_revisionChangesDiscardLateSelection() = runBlocking {
        val response=CompletableDeferred<String?>(); var current=incident
        val results=mutableListOf<Explanation>()
        AssistantSelector(SelectionRuntime { response.await() },this).explain(incident,{current},results::add)
        yield(); current=incident.copy(revision=2,phase=Phase.CANCELLED); response.complete("WAITING_NETWORK"); yield()
        assertEquals(1,results.size)
    }
    @Test fun A19_rescueCancellationDiscardsUncooperativeLateResult() = runBlocking {
        val response=CompletableDeferred<String?>(); val results=mutableListOf<Explanation>()
        val selector=AssistantSelector(SelectionRuntime { withContext(NonCancellable) { response.await() } },this)
        selector.explain(incident,{incident},results::add); yield(); selector.cancel(); response.complete("WAITING_NETWORK"); yield()
        assertEquals(1,results.size)
    }
    @Test fun slowRuntimeTimesOutWithoutBlockingTemplate() = runBlocking {
        val results=mutableListOf<Explanation>()
        AssistantSelector(SelectionRuntime { delay(10_000); "WAITING_NETWORK" },this).explain(incident,{incident},results::add)
        assertEquals(1,results.size)
        delay(2_100)
        assertTrue(results.all { it==Explanations.default(incident) })
    }
}
