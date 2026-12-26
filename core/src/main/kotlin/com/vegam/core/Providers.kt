package com.vegam.core

/** Provider-neutral location and map contracts. They contain no Mappls SDK types. */
enum class ProviderState { AVAILABLE, OFFLINE, AUTHENTICATION_FAILED, UNAVAILABLE, TIMED_OUT, FAILED }
enum class InfrastructureCategory { SCHOOL, COLLEGE, HOSPITAL, POLICE_STATION, FIRE_STATION, MARKET, BUS_STOP, FUEL_STATION, JUNCTION, ROAD_CROSSING, SERVICE_ROAD }
enum class VerificationStatus { VERIFIED, SOURCE_REPORTED, UNVERIFIED, UNKNOWN }
enum class DataSource { BUNDLED_GEOJSON, MAPPLS, INDEPENDENTLY_LICENSED_OFFLINE }
data class ProviderResult<T>(val value: T? = null, val state: ProviderState = ProviderState.AVAILABLE, val detail: String? = null) {
    companion object { fun <T> unavailable(state: ProviderState, detail: String) = ProviderResult<T>(null, state, detail) }
}
data class Coordinate(val latitude: Double, val longitude: Double) {
    val valid get() = latitude.isFinite() && longitude.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0
}
data class LocationFix(val coordinate: Coordinate, val accuracyMeters: Double, val capturedUtc: Long, val headingDegrees: Double? = null) {
    val valid get() = coordinate.valid && accuracyMeters.isFinite() && accuracyMeters > 0
}
data class Route(val polyline: List<Coordinate>, val distanceMeters: Double?, val durationSeconds: Long?, val source: DataSource)
data class MapFrame(val center: Coordinate?, val route: Route?, val state: ProviderState, val provider: String)
data class RoadMatch(val segmentId: String, val positionMeters: Double, val direction: Int, val confidence: Double, val source: DataSource)
data class InfrastructureRecord(
    val id: String, val category: InfrastructureCategory, val coordinate: Coordinate,
    val roadSegmentId: String? = null, val accessDirection: Int? = null, val distanceAlongRouteMeters: Double? = null,
    val source: DataSource, val lastUpdatedUtc: Long, val confidence: Double,
    val verification: VerificationStatus = VerificationStatus.UNKNOWN,
    val expiresUtc: Long? = null
)
data class EmergencyFacility(
    val infrastructure: InfrastructureRecord, val routeDistanceMeters: Double?, val estimatedTravelSeconds: Long?,
    val reverseGeocode: String?, val locationFreshnessSeconds: Long?, val accessibilityKnown: Boolean
)

interface MapProvider { suspend fun frame(center: Coordinate?, route: Route?): ProviderResult<MapFrame> }
interface LocationProvider { suspend fun lastKnown(): ProviderResult<LocationFix> }
interface RoutingProvider { suspend fun route(from: Coordinate, to: Coordinate): ProviderResult<Route> }
interface InfrastructureProvider { suspend fun nearby(center: Coordinate, categories: Set<InfrastructureCategory>, radiusMeters: Double): ProviderResult<List<InfrastructureRecord>> }
interface EmergencyFacilityProvider { suspend fun nearbyFacilities(fix: LocationFix, nowUtc: Long): ProviderResult<List<EmergencyFacility>> }
interface RoadMatchingProvider { suspend fun match(trace: List<LocationFix>): ProviderResult<RoadMatch> }
interface ConnectivityMonitor { fun current(): ProviderState; fun isConnected(): Boolean = current() == ProviderState.AVAILABLE }

/** Local provider used by offlineDemo. It never performs I/O and reports an empty map if no fixture exists. */
class OfflineMapProvider(private val fixtureRoute: Route? = null) : MapProvider {
    override suspend fun frame(center: Coordinate?, route: Route?) = ProviderResult(MapFrame(center, route ?: fixtureRoute, ProviderState.OFFLINE, "Bundled corridor only"), ProviderState.OFFLINE)
}
class LocalInfrastructureProvider(private val records: List<InfrastructureRecord>, private val now: () -> Long) : InfrastructureProvider {
    override suspend fun nearby(center: Coordinate, categories: Set<InfrastructureCategory>, radiusMeters: Double): ProviderResult<List<InfrastructureRecord>> {
        if (!center.valid || !radiusMeters.isFinite() || radiusMeters <= 0) return ProviderResult.unavailable(ProviderState.FAILED, "Invalid infrastructure query")
        val rows = records.filter { it.category in categories && (it.expiresUtc == null || it.expiresUtc >= now()) && distance(center, it.coordinate) <= radiusMeters }
        return ProviderResult(rows, ProviderState.OFFLINE, "Bundled/local records")
    }
}
/** Mappls SDK is deliberately behind this adapter. A caller supplies an authorised SDK bridge after console activation. */
fun interface MapplsBridge { suspend fun render(center: Coordinate?, route: Route?): MapFrame }
class MapplsMapProvider(private val bridge: MapplsBridge?) : MapProvider {
    override suspend fun frame(center: Coordinate?, route: Route?): ProviderResult<MapFrame> = try {
        if (bridge == null) ProviderResult.unavailable(ProviderState.UNAVAILABLE, "Mappls SDK bridge is not installed or authorised")
        else ProviderResult(bridge.render(center, route))
    } catch (_: SecurityException) { ProviderResult.unavailable(ProviderState.AUTHENTICATION_FAILED, "Map provider authentication failed")
    } catch (_: kotlinx.coroutines.TimeoutCancellationException) { ProviderResult.unavailable(ProviderState.TIMED_OUT, "Map provider timed out")
    } catch (_: Exception) { ProviderResult.unavailable(ProviderState.FAILED, "Map provider failed") }
}
fun interface MapplsInfrastructureBridge { suspend fun search(center: Coordinate, categories: Set<InfrastructureCategory>, radiusMeters: Double): List<InfrastructureRecord> }
class MapplsInfrastructureProvider(private val bridge: MapplsInfrastructureBridge?) : InfrastructureProvider {
    override suspend fun nearby(center: Coordinate, categories: Set<InfrastructureCategory>, radiusMeters: Double): ProviderResult<List<InfrastructureRecord>> = try {
        if (bridge == null) ProviderResult.unavailable(ProviderState.UNAVAILABLE, "Mappls infrastructure API is not activated")
        else ProviderResult(bridge.search(center, categories, radiusMeters).filter { it.coordinate.valid })
    } catch (_: SecurityException) { ProviderResult.unavailable(ProviderState.AUTHENTICATION_FAILED, "Infrastructure API authentication failed")
    } catch (_: kotlinx.coroutines.TimeoutCancellationException) { ProviderResult.unavailable(ProviderState.TIMED_OUT, "Infrastructure API timed out")
    } catch (_: Exception) { ProviderResult.unavailable(ProviderState.FAILED, "Infrastructure API failed") }
}
class FixedConnectivityMonitor(private var state: ProviderState = ProviderState.OFFLINE) : ConnectivityMonitor { fun update(next: ProviderState) { state = next }; override fun current() = state }
fun distance(a: Coordinate, b: Coordinate): Double {
    val lat = Math.toRadians(b.latitude - a.latitude); val lon = Math.toRadians(b.longitude - a.longitude)
    val x = lon * kotlin.math.cos(Math.toRadians((a.latitude + b.latitude) / 2)); return 6_371_000.0 * kotlin.math.hypot(lat, x)
}
