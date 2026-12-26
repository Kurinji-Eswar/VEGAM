# Provider architecture

The `:core` module defines provider-neutral contracts: `MapProvider`, `LocationProvider`, `RoutingProvider`, `InfrastructureProvider`, `EmergencyFacilityProvider`, `RoadMatchingProvider`, and `ConnectivityMonitor`. Contracts do not expose Android or Mappls SDK types.

| App | Map and data path | Network boundary |
|---|---|---|
| `:app` (`offlineDemo`) | Local fixtures and offline map/infrastructure implementations | No `INTERNET`, SMS, or call permission; no external transport |
| `:pilot` | Separate Android application with Mappls SDK dependencies and native map view | Network and user-granted location access; no emergency transport |

The `:pilot` module is a standalone app, not a product flavor of `:app`. It must be tested and configured separately. Its current Mappls integration has not established successful authentication, map tiles, routing, or location fixes; see [Mappls integration](MAPPLS_INTEGRATION.md).

Provider operations use `ProviderResult` states such as `AVAILABLE`, `OFFLINE`, `AUTHENTICATION_FAILED`, `UNAVAILABLE`, `TIMED_OUT`, and `FAILED`. Callers must present degraded states and keep local Rescue/Prevent behavior independent of provider results.

`FacilityDiscovery` returns hospitals as sourced geographic records. Route distance/time is null unless a routing provider supplies it; `accessibilityKnown` is false in that case. It never reports ambulances, capacity, dispatch, or trauma capability.
