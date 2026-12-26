# Mappls integration status

Mappls is isolated in the standalone `:pilot` Android app (`in.vegam.demo.pilot`). The `:app` module remains the `offlineDemo` app and does not package the Mappls SDK or configuration. The earlier unconfigured `app/src/connectedPilot` sources have been removed.

The pilot declares Mappls SDK and services dependencies, processes local Mappls configuration through the module's build setup, and hosts a native MapView with lifecycle handling, diagnostics, recentering, and explicitly started/stopped GPS sampling. Configuration files and credentials are local inputs and must not be committed.

## Recorded device status

The pass-6 implementation notes report an Android 15 phone session in which the pilot registered and removed a location request. It returned zero GPS fixes, and the MapView remained blank/loading. There is no verified successful authentication, rendered tile, location fix, directions, search, nearby/POI, reverse-geocoding, or routing response. Build/configuration success alone does not establish API access.

The pilot has no SMS, call, or other emergency-message transport. The offline demo's alerts remain local simulations.

## Before relying on live services

1. Confirm the current Mappls SDK, account entitlements, package/signing configuration, and credential setup against official provider instructions.
2. Use a dedicated device with valid credentials and network access to verify authentication, rendered maps, location fixes, and each enabled API independently.
3. Record sanitized device output and distinguish provider failures from local demo behavior. Do not place credentials or raw configuration files in the repository.
4. Keep emergency messaging and safety claims out of scope unless separately designed, reviewed, and validated.

See [provider architecture](PROVIDER_ARCHITECTURE.md) and [acceptance evidence](ACCEPTANCE_EVIDENCE.md) for the current module boundary and evidence limits.
