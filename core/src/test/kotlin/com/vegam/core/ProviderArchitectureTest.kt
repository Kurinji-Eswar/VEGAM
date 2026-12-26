package com.vegam.core

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ProviderArchitectureTest {
    private val point = Coordinate(10.0, 78.0)
    @Test fun offlineProviderStartsWithoutNetworkOrMapplsSdk() = runBlocking {
        val monitor = FixedConnectivityMonitor()
        assertFalse(monitor.isConnected())
        val result = OfflineMapProvider().frame(point, null)
        assertEquals(ProviderState.OFFLINE, result.state)
        assertEquals("Bundled corridor only", result.value!!.provider)
    }
    @Test fun mapplsUnavailableAndAuthenticationFailureAreExplicit() = runBlocking {
        assertEquals(ProviderState.UNAVAILABLE, MapplsMapProvider(null).frame(point, null).state)
        val rejected = MapplsMapProvider(MapplsBridge { _, _ -> throw SecurityException() }).frame(point, null)
        assertEquals(ProviderState.AUTHENTICATION_FAILED, rejected.state)
    }
    @Test fun missingAttributesRemainUnknownAndExpiredRowsAreExcluded() = runBlocking {
        val now = 1_000L
        val local = LocalInfrastructureProvider(listOf(
            InfrastructureRecord("near", InfrastructureCategory.SCHOOL, point, source = DataSource.BUNDLED_GEOJSON, lastUpdatedUtc = now, confidence = .7, verification = VerificationStatus.UNKNOWN),
            InfrastructureRecord("old", InfrastructureCategory.SCHOOL, Coordinate(10.0001,78.0), source = DataSource.BUNDLED_GEOJSON, lastUpdatedUtc = 0, confidence = .2, expiresUtc = 999)
        )) { now }
        val rows = local.nearby(point, setOf(InfrastructureCategory.SCHOOL), 100.0).value!!
        assertEquals(listOf("near"), rows.map { it.id }); assertNull(rows.single().roadSegmentId); assertNull(rows.single().accessDirection)
    }
    @Test fun facilityDiscoveryDoesNotClaimRouteAccessibilityWithoutRouter() = runBlocking {
        val hospital = InfrastructureRecord("h", InfrastructureCategory.HOSPITAL, Coordinate(10.001,78.0), source=DataSource.BUNDLED_GEOJSON, lastUpdatedUtc=0, confidence=.5)
        val finder = FacilityDiscovery(LocalInfrastructureProvider(listOf(hospital)) { 1_000 })
        val found = finder.nearbyFacilities(LocationFix(point,10.0,900),1_000).value!!.single()
        assertFalse(found.accessibilityKnown); assertNull(found.routeDistanceMeters); assertNull(found.estimatedTravelSeconds)
    }
}
