# Infrastructure data and freshness

`InfrastructureRecord` preserves ID, category, coordinates, road segment, access direction, route distance, source, last update, confidence, verification, and optional expiry. Missing values remain null/`UNKNOWN`; they are not inferred.

Supported categories are school, college, hospital, police station, fire station, market, bus stop, fuel station, junction, road crossing, and service road. The current bundled corridor only supplies the fictional data that its GeoJSON actually contains. It does not establish school entrances, hours, speed limits, barriers beyond fixture geometry, restrictions, hospital capability, or route accessibility.

Room v3 adds `infrastructure_cache`. `RoomInfrastructureRepository` writes provider records only when its caller explicitly passes `persistenceAllowed=true`; it expires rows at read/write time. This is intentionally a policy gate, not a claim that Mappls licensing allows persistence. Use `BUNDLED_GEOJSON` for the demo and `INDEPENDENTLY_LICENSED_OFFLINE` only after licence review.

Pass 6 did not exercise a Mappls nearby/POI/directions/reverse-geocode/distance API because no authenticated device/runtime result exists. These calls must remain behind `InfrastructureProvider`/`RoutingProvider`; a provider error or missing entitlement is `UNAVAILABLE`/`AUTHENTICATION_FAILED`, not an empty-road conclusion.

The Prevent trace path requires a valid point, accuracy, heading, local edge match, direction, and reachable hazard edge. Ambiguous/parallel, disconnected, invalid, wrong-heading, and offline-local-fallback reasons are retained in bounded history. A nearby school on a service road is suppressed unless access-edge evidence exists. Numerical speed advice remains disabled.
