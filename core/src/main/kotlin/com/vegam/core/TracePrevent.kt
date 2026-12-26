package com.vegam.core

/** Provider-independent trace adapter: local matcher is authoritative when connected services fail. */
class TracePreventEngine(
    private val matcher: GeoMatcher,
    private val prevent: Prevent,
    private val connectivity: ConnectivityMonitor
) {
    fun process(samples: List<LocationFix>, rescueActive: Boolean): List<Reason> {
        if (rescueActive) return emptyList()
        samples.sortedBy { it.capturedUtc }.forEach { fix ->
            val heading = fix.headingDegrees
            if (!fix.valid || heading == null || !heading.isFinite()) {
                prevent.reasons += Reason("trace", fix.capturedUtc.toString(), "INVALID_LOCATION")
                return@forEach
            }
            val result = matcher.match(GeoSample(GeoPoint(fix.coordinate.latitude, fix.coordinate.longitude), heading, fix.accuracyMeters, fix.capturedUtc))
            val approach = result.approach
            if (approach == null) prevent.reasons += Reason("trace", fix.capturedUtc.toString(), result.reason)
            else prevent.evaluate(approach, false)
        }
        if (!connectivity.isConnected()) prevent.reasons += Reason("provider", "connectivity", "${connectivity.current()}_LOCAL_FALLBACK")
        return prevent.reasons.takeLast(100)
    }
}
