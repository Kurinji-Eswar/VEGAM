package com.vegam.core
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class GeoMatcherTest {
    private fun matcher()=GeoMatcher(FixtureRoads.edges,"test")
    private fun sample(index: Int, time: Long=1000, heading: Double=38.0, accuracy: Double=5.0)=
        GeoSample(FixtureRoads.edges.first().points[index],heading,accuracy,time)
    @Test fun fixtureProvenance() {
        val bytes=File("../design/fixtures/demo_corridor.geojson").readBytes()
        assertEquals(FixtureRoads.hash,MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) })
    }
    @Test fun A09_forwardConnectedGateAndBarrier() {
        val match=matcher().match(sample(10)).approach!!
        assertEquals("hw-1",match.edge); assertEquals(1,match.direction)
        val p=Prevent(listOf(Hazard("school-a","hw-1",520.0,true),Hazard("school-b","svc-1",null,false)))
        assertNotNull(p.evaluate(match,false)); assertTrue(p.reasons.any { it.code=="BARRIER" })
    }
    @Test fun A18_reverseApproach() {
        val a=matcher().match(sample(16,heading=218.0)).approach!!
        assertEquals(-1,a.direction)
        assertNotNull(Prevent(listOf(Hazard("school-a","hw-1",520.0,true))).evaluate(a,false))
    }
    @Test fun parallelUncertaintySuppressesRatherThanSnaps() {
        val a=FixtureRoads.edges[0].points[21]; val b=FixtureRoads.edges[1].points[2]
        val mid=GeoPoint((a.lat+b.lat)/2,(a.lon+b.lon)/2)
        assertEquals("AMBIGUOUS",matcher().match(GeoSample(mid,38.0,80.0,1000)).reason)
    }
    @Test fun continuityRejectsDisconnectedServiceRoadAndTeleport() {
        val m=matcher(); assertNotNull(m.match(sample(20)).approach)
        assertEquals("DISCONNECTED",m.match(GeoSample(FixtureRoads.edges[1].points[1],38.0,5.0,2000)).reason)
        assertEquals("DISCONTINUITY",m.match(sample(40,3000)).reason)
    }
    @Test fun invalidMissingAndWrongHeadingAreSilent() {
        val m=matcher()
        for (s in listOf(sample(10).copy(point=GeoPoint(Double.NaN,0.0)),sample(10,accuracy=0.0), sample(10,heading=Double.NaN)))
            assertEquals("INVALID_SAMPLE",m.match(s).reason)
        assertEquals("MISSING_GRAPH",GeoMatcher(emptyList(),"x").match(sample(10)).reason)
        assertEquals("NO_MATCH",matcher().match(sample(10,heading=128.0)).reason)
    }
    @Test fun orderedSamplesAndRepeatedApproaches() {
        val m=matcher(); val p=Prevent(listOf(Hazard("school-a","hw-1",520.0,true)))
        val first=m.match(sample(10)).approach!!; assertNotNull(p.evaluate(first,false))
        assertEquals("INVALID_SAMPLE",m.match(sample(10)).reason)
        val next=m.match(sample(11,3000)).approach!!; assertEquals(first.id,next.id); assertNull(p.evaluate(next,false))
        m.match(sample(16,10000))
        val reverse=m.match(sample(16,12000,218.0)).approach!!
        assertNotEquals(first.id,reverse.id); assertNotNull(p.evaluate(reverse,false))
    }
    @Test fun reasonBufferIsBoundedAndRescueRemainsSilent() {
        val p=Prevent(listOf(Hazard("school-a","hw-1",520.0,true)))
        repeat(200) { p.evaluate(Approach("hw-1",400.0,1,false,"$it"),false) }
        assertEquals(100,p.reasons.size)
        assertNull(p.evaluate(Approach("hw-1",400.0,1,false,"rescue"),true))
    }
}
