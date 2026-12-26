# Mappls integration boundary (pass 5)

## Verified locally

- `app/app1797495033325i1315394306.a.conf` and `app/app1797495033325i1315394306.a.olf` exist. Their contents were not read, printed, copied, packaged into evidence, or committed.
- The offline build application ID is `in.vegam.demo`. The connected pilot application ID is `in.vegam.demo.pilot`.
- The local Android debug signing certificate SHA-1 is `88:C9:10:EB:EB:39:90:D1:5B:3E:0B:FE:AD:B4:5B:4A:23:03:2F:BE`; SHA-256 is `F2:2C:74:61:DA:5D:E4:F5:5A:9F:AE:FD:73:3B:6B:16:91:78:7C:52:8A:D1:90:47:36:E4:C6:AC:DE:21:68:37`.

## Integration status

Pass 5 staged the official supplied artifacts through `https://maven.mappls.com/repository/mappls/`: `com.mappls.services:mappls-services:1.0.0`, Mappls BOM `2.0.0`, and its resolved `com.mappls.sdk:mappls-android-sdk:9.0.0`. Android SDK Platform 35 and Build Tools 35.0.0 were installed. The official `com.mappls.services.android` plugin is now applied **only** in the separate `:pilot` Android application module because applying it to the original flavor module wrote `mappls-conf.txt` into the offline APK. The offline APK was cleaned/rebuilt and verified to contain no Mappls runtime or configuration asset.

`:pilot` uses application ID `in.vegam.demo.pilot`, processes the existing configuration files through symlinks without reading or printing them, hosts a native `MapView` in Compose, reports `OnMapReadyCallback`/map errors, supports recentering, and starts/stops GPS sampling only from its explicit Start/End trip control. It has no message transport, SMS, or call permission. Its actual APK signer SHA-256 is `F2:2C:74:61:DA:5D:E4:F5:5A:9F:AE:FD:73:3B:6B:16:91:78:7C:52:8A:D1:90:47:36:E4:C6:AC:DE:21:68:37`, matching the supplied debug signing identity.

No device reached a booted/ADB-online state, so map authentication, tiles, live GPS, directions, search, nearby/POI, reverse geocoding, and routing APIs were **not exercised**. A successful Gradle configuration-processing task is not API authentication.

`connectedPilot` has an explicit provider boundary (`MapplsMapProvider` and `MapplsInfrastructureProvider`), network/location permissions, and a distinct application ID. It does **not** declare a guessed Mappls Maven coordinate or SDK version: no Mappls Android SDK artifact was staged in the offline Gradle cache, and no official dependency/version or console entitlement was supplied to this workspace. Adding an unverified coordinate would make the build non-reproducible and could bind the wrong SDK.

The adapters therefore accept a future, authorised SDK bridge and return typed `UNAVAILABLE`, `AUTHENTICATION_FAILED`, `TIMED_OUT`, or `FAILED` results instead of fabricating map/API results. The app continues to use the bundled corridor and Rescue never depends on a provider.

## Required before real rendering

1. Obtain the current official Mappls Android SDK documentation, Maven repository/coordinate/version, licence terms, and supported configuration installation procedure from Mappls.
2. Register the actual connected-pilot signing certificate/package with the Mappls console and activate Maps plus each authorised Search/nearby/route API. Debug credentials do not establish release entitlement.
3. Stage the exact SDK and transitive artifacts in the approved offline dependency mirror, pin versions/checksums, and wire the bridge with no credentials in source control.
4. On a dedicated device, grant location permission, test authentication/network loss/timeouts, and observe traffic. No emergency delivery permission may be added.

Pass 6 added MapView lifecycle forwarding and local diagnostic handling to the pilot activity, but did not authenticate or exercise an API. No API response, road restriction, route, map tile, facility capability, nearby search, directions, or reverse-geocode result was invented.
