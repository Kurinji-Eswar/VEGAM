package com.vegam.core

import org.junit.Assert.*
import org.junit.Test

class TracePreventTest {
    @Test fun parallelWrongHeadingAndDisconnectedNetworkAreSuppressedOrRecorded() {
        val matcher = GeoMatcher(FixtureRoads.edges, "trace")
        val prevent = Prevent(listOf(Hazard("school-a", "hw-1", 520.0, true)))
        val network = FixedConnectivityMonitor(ProviderState.OFFLINE)
        val engine = TracePreventEngine(matcher, prevent, network)
        val bad = LocationFix(Coordinate(FixtureRoads.edges[0].points[10].lat, FixtureRoads.edges[0].points[10].lon), 5.0, 1_000, 128.0)
        val reasons = engine.process(listOf(bad), false)
        assertTrue(reasons.any { it.code == "NO_MATCH" }); assertTrue(reasons.any { it.code == "OFFLINE_LOCAL_FALLBACK" })
    }
    @Test fun rescuePriorityDoesNotMutateWarningHistory() {
        val prevent = Prevent(listOf(Hazard("school-a", "hw-1", 520.0, true)))
        val engine = TracePreventEngine(GeoMatcher(FixtureRoads.edges, "trace"), prevent, FixedConnectivityMonitor())
        val good = LocationFix(Coordinate(FixtureRoads.edges[0].points[10].lat, FixtureRoads.edges[0].points[10].lon), 5.0, 1_000, 38.0)
        assertTrue(engine.process(listOf(good), true).isEmpty())
        assertTrue(prevent.reasons.isEmpty())
    }
    @Test fun duplicateTraceApproachDoesNotDuplicateConnectedWarning() {
        val prevent = Prevent(listOf(Hazard("school-a", "hw-1", 520.0, true)))
        val engine = TracePreventEngine(GeoMatcher(FixtureRoads.edges, "trace"), prevent, FixedConnectivityMonitor())
        val p = FixtureRoads.edges[0].points[10]
        engine.process(listOf(LocationFix(Coordinate(p.lat,p.lon),5.0,1_000,38.0)), false)
        engine.process(listOf(LocationFix(Coordinate(FixtureRoads.edges[0].points[11].lat,FixtureRoads.edges[0].points[11].lon),5.0,2_000,38.0)), false)
        assertEquals(1, prevent.reasons.count { it.code == "CONNECTED_APPROACH" })
    }
}
