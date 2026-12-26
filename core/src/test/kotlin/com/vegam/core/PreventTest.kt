package com.vegam.core
import org.junit.Assert.*
import org.junit.Test
class PreventTest {
    private fun engine() = Prevent(listOf(Hazard("school-a","hw-1",520.0,true),Hazard("school-b","svc-1",null,false)))
    @Test fun A09_onlyConnectedGate() { val p=engine(); assertNotNull(p.evaluate(Approach("hw-1",400.0,1,false,"a"),false)); assertTrue(p.reasons.any { it.hazard=="school-b" && it.code=="BARRIER" }); assertNull(p.evaluate(Approach("svc-1",400.0,1,false,"b"),false)) }
    @Test fun A18_reverseAmbiguousPassedAndDeduplicated() { val p=engine(); val a=Approach("hw-1",620.0,-1,false,"a"); assertNotNull(p.evaluate(a,false)); assertNull(p.evaluate(a,false)); assertNull(p.evaluate(a.copy(id="b",ambiguous=true),false)); assertNull(p.evaluate(a.copy(id="c",direction=1),false)) }
    @Test fun missingGraphAndRescueAreSilent() { assertNull(Prevent(emptyList()).evaluate(Approach("hw-1",400.0,1,false,"a"),false)); assertNull(engine().evaluate(Approach("hw-1",400.0,1,false,"a"),true)) }
    @Test fun A16_invalidOrMissingModelOutputUsesTemplate() { val i=Incident("i",Phase.QUEUED,"MANUAL",0,null,emptyList()); listOf(null,"","RECEIVED","medical advice").forEach { assertEquals(Explanations.default(i),Explanations.select(i,i.revision,it)) } }
    @Test fun A17_staleOrContradictoryOutputRejected() { val i=Incident("i",Phase.CANCELLED,"MANUAL",0,null,emptyList(),revision=3); assertNotEquals(Explanation.DELIVERY_NOT_HELP,Explanations.select(i,2,"DELIVERY_NOT_HELP")); assertNotEquals(Explanation.WAITING_NETWORK,Explanations.select(i,3,"WAITING_NETWORK")) }
}
