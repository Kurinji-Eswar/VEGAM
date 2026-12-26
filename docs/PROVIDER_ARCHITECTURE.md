# Provider architecture

Core provider interfaces are provider-neutral and contain no Android or Mappls SDK object: `MapProvider`, `LocationProvider`, `RoutingProvider`, `InfrastructureProvider`, `EmergencyFacilityProvider`, `RoadMatchingProvider`, and `ConnectivityMonitor`.

| Build | Map/infrastructure path | Network boundary |
|---|---|---|
| `offlineDemo` | `OfflineMapProvider`, `LocalInfrastructureProvider`, bundled GeoJSON and local matching | No `INTERNET`, SMS, or call permission |
| `connectedPilot` | `MapplsMapProvider` / `MapplsInfrastructureProvider` bridge when an authorised SDK is staged | `INTERNET`, network state, and user-granted location only; no emergency transport |

Every provider operation returns `ProviderResult`, including `AVAILABLE`, `OFFLINE`, `AUTHENTICATION_FAILED`, `UNAVAILABLE`, `TIMED_OUT`, and `FAILED`. Callers must present a degraded state and retain local Rescue/Prevent behavior. A provider failure cannot mutate Rescue state.

`FacilityDiscovery` returns hospitals as sourced geographic records. Route distance/time is null unless a routing provider supplies it; `accessibilityKnown` is false in that case. It never reports ambulances, capacity, dispatch, or trauma capability.
