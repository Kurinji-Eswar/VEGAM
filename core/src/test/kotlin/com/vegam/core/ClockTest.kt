package com.vegam.core
import org.junit.Assert.*
import org.junit.Test
class ClockTest {
    private val engine=Rescue { "clock-test" }
    private fun queued()=engine.reduce(State(contacts=listOf(Contact("m","M",true))),Command.Manual,10000,1000)
    @Test fun rollbackQuarantinesReconnectAndRetry() {
        val s=engine.reduce(queued(),Command.Network(true),9999,2000)
        assertTrue(s.clockQuarantined); assertTrue(s.incident!!.jobs.all { it.acceptedAt==null })
        val later=engine.reduce(s,Command.Network(true),20000,3000)
        assertTrue(later.clockQuarantined); assertNull(later.incident!!.jobs.first().acceptedAt)
    }
    @Test fun legacyPendingWithoutCheckpointIsQuarantined() {
        assertTrue(engine.reduce(queued().copy(lastUtc=0),Command.Restore,20000,0).clockQuarantined)
    }
    @Test fun cancelledQuarantineCannotSendAfterRestart() {
        var s=engine.reduce(queued(),Command.Restore,5000,0)
        s=engine.reduce(s,Command.Safe,5000,0)
        s=engine.reduce(s,Command.Network(true),20000,1000)
        assertTrue(s.incident!!.jobs.all { it.status==Delivery.CANCELLED })
    }
    @Test fun explicitDiscardPreservesAcceptanceAndAllowsDeletion() {
        var s=engine.reduce(queued(),Command.Network(true),10000,1000)
        s=engine.reduce(s,Command.Restore,5000,0)
        s=engine.reduce(s,Command.DiscardQuarantined,5000,0)
        assertFalse(s.incident!!.active)
        assertEquals(10000L,s.incident!!.jobs.first().acceptedAt)
        assertEquals(Delivery.EXPIRED,s.incident!!.jobs.first().status)
        assertTrue(s.incident!!.events.last().kind.contains("NOT_RECALLED"))
    }
    @Test fun normalRestoreDoesNotQuarantineAndExpiryStillWins() {
        val s=engine.reduce(queued(),Command.Restore,610000,0)
        assertFalse(s.clockQuarantined); assertEquals(Delivery.EXPIRED,s.incident!!.jobs.first().status)
    }
}
