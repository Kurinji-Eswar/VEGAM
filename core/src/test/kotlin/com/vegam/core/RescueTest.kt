package com.vegam.core

import org.junit.Assert.*
import org.junit.Test

class RescueTest {
    private val engine = Rescue { "test-incident" }
    private val contacts = listOf(Contact("demo-contact-1","Meena",true), Contact("demo-contact-2","Arun",true), Contact("demo-contact-3","Kavya",false))
    private var s = State(contacts = contacts)
    private var now = 1_000_000L
    private fun send(c: Command) { s = engine.reduce(s,c,now,now) }
    private fun impact() { send(Command.Start); send(Command.Sample(true,true,false,true)) }
    private fun tick(ms: Long) { now += ms; send(Command.Tick(s.incident?.generation ?: 0)) }
    @Test fun A01_brakingIsNotImpact() { send(Command.Start); send(Command.Sample(speedLoss=true,changedMotion=true)); assertNull(s.incident) }
    @Test fun A02_missingGpsIsNotZero() { send(Command.Start); send(Command.Sample()); assertNull(s.speed); assertNull(s.incident) }
    @Test fun A03_safeWinsTimeoutRace() { impact(); val generation=s.incident!!.generation; send(Command.Safe); now+=20_000; send(Command.Tick(generation)); assertTrue(s.incident!!.jobs.isEmpty()) }
    @Test fun A04_timeoutHasExactlyTwoLogicalRows() { impact(); tick(20_000); tick(1); assertEquals(2,s.incident!!.jobs.size); assertEquals(Phase.QUEUED,s.incident!!.phase) }
    @Test fun A05_manualWithoutFix() { send(Command.Manual); assertNull(s.incident!!.fix); assertEquals("MANUAL",s.incident!!.trigger) }
    @Test fun A06_cancelCannotSendLater() { send(Command.Manual); send(Command.Safe); send(Command.Network(true)); tick(2000); assertTrue(s.incident!!.jobs.all { it.status==Delivery.CANCELLED }) }
    @Test fun A07_duplicateAckAddsOneEvent() { send(Command.Manual); send(Command.Network(true)); tick(2000); repeat(2) { send(Command.Acknowledge("demo-contact-1","test-incident")) }; assertEquals(1,s.incident!!.events.count { it.kind.startsWith("ACK:") }) }
    @Test fun A08_restoreInterruptsAndRejectsOldTimer() { impact(); val generation=s.incident!!.generation; send(Command.Restore); now+=30_000; send(Command.Tick(generation)); assertEquals(Phase.INTERRUPTED,s.incident!!.phase); assertTrue(s.incident!!.jobs.isEmpty()) }
    @Test fun A10_rescuePreemptsCueThroughSubmission() { send(Command.Start); send(Command.Cue("cue")); assertNotNull(s.cue); impact(); assertNull(s.cue); send(Command.Help); send(Command.Cue("cue")); assertNull(s.cue); send(Command.Network(true)); send(Command.Cue("cue")); assertNull(s.cue) }
    @Test fun A11_correctionPreservesOriginals() { send(Command.Manual); send(Command.Network(true)); tick(2000); send(Command.Safe); send(Command.Safe); assertEquals(4,s.incident!!.jobs.size); assertEquals(2,s.incident!!.jobs.count { it.kind=="ALERT" && it.status==Delivery.DELIVERED }); assertEquals(Phase.CORRECTED,s.incident!!.phase) }
    @Test fun A12_exactExpiryPrecedesReconnect() { send(Command.Manual); now+=600_000; send(Command.Network(true)); assertTrue(s.incident!!.jobs.all { it.status==Delivery.EXPIRED }) }
    @Test fun A13_endStopsReplay() { send(Command.Start); send(Command.End); send(Command.Sample(true,true,false,true)); assertFalse(s.trip); assertNull(s.incident) }
    @Test fun A14_repositoryScopeAndRevocation() { send(Command.Manual); send(Command.Network(true)); tick(2000); assertNull(engine.view(s,"demo-contact-3")); send(Command.Acknowledge("demo-contact-3","test-incident")); assertTrue(s.incident!!.events.none { it.kind.startsWith("ACK:") }); assertEquals(1,engine.view(s,"demo-contact-1")!!.jobs.size); send(Command.Consent("demo-contact-1",false)); assertNull(engine.view(s,"demo-contact-1")) }
    @Test fun stationaryImpactAndRepeatedImpactDoNotResetDeadline() { send(Command.Start); send(Command.Sample(true,false,true,true)); val deadline=s.incident!!.deadline; now+=1000; send(Command.Sample(true,true,false,true)); assertEquals(deadline,s.incident!!.deadline) }
    @Test fun staleGenerationCannotEscalateFreshCheck() { impact(); send(Command.Restore); send(Command.Resume); now+=30_000; send(Command.Tick(1)); assertEquals(Phase.CHECKING,s.incident!!.phase) }
    @Test fun partialFailureCorrectsOnlyAcceptedRecipients() { send(Command.FailArun(true)); send(Command.Manual); send(Command.Network(true)); send(Command.Safe); assertEquals(listOf("demo-contact-1"),s.incident!!.jobs.filter { it.kind=="CORRECTION" }.map { it.recipient }) }
    @Test fun consentRecheckedBeforeAcceptance() { send(Command.Manual); send(Command.Consent("demo-contact-2",false)); send(Command.Network(true)); assertEquals(Delivery.CANCELLED,s.incident!!.jobs.single { it.recipient=="demo-contact-2" }.status) }
}
