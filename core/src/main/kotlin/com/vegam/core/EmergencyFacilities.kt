package com.vegam.core

/** Ranks only records already marked as hospitals; proximity is never described as capability or availability. */
class FacilityDiscovery(private val provider: InfrastructureProvider, private val router: RoutingProvider? = null) : EmergencyFacilityProvider {
    override suspend fun nearbyFacilities(fix: LocationFix, nowUtc: Long): ProviderResult<List<EmergencyFacility>> {
        if (!fix.valid) return ProviderResult.unavailable(ProviderState.FAILED, "Last known location is invalid")
        val rows = provider.nearby(fix.coordinate, setOf(InfrastructureCategory.HOSPITAL), 25_000.0)
        if (rows.value == null) return ProviderResult.unavailable(rows.state, rows.detail ?: "Hospital data unavailable")
        val facilities = rows.value.filter { it.category == InfrastructureCategory.HOSPITAL }.map { record ->
            val route = router?.route(fix.coordinate, record.coordinate)?.value
            EmergencyFacility(record, route?.distanceMeters, route?.durationSeconds, null,
                ((nowUtc - fix.capturedUtc).coerceAtLeast(0) / 1000), route != null)
        }.sortedWith(compareBy<EmergencyFacility> { it.routeDistanceMeters ?: Double.MAX_VALUE }.thenBy { distance(fix.coordinate, it.infrastructure.coordinate) })
        return ProviderResult(facilities, rows.state, rows.detail)
    }
}
