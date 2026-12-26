# VEGAM | Technical design

**v0.2 · 17 December 2026 · Proposed architecture**  
Companion to PRD.md. No performance figures, detector parameters or integrations are validated for emergency use.

## Offline release architecture | P0

Build one Android application with a local data layer. Sections describing HTTP, providers, cloud deployment, dashboards, real sensors and relay are future boundaries. Keep their dependencies out of demo builds. [Offline plan](OFFLINE_PLAN.md) defines packaging and evidence.

### Event flow and data ownership

1. Import design/fixtures/demo_incident.json as a scenario seed, never as a reusable primary key. Ravi has two eligible simulated recipients, Meena and Arun. Kavya is pending. Store instants in UTC, render IST and retain fix accuracy and capture time. Use a separate replay trace for motion because the fixture supplies an incident outcome only.
2. ReplaySource feeds ordered samples to pure Rescue and Prevent reducers. Rescue has priority. Use a single serialized mutation path and reject stale timer generations. Use 20 seconds for check-in, 2 seconds for hold, 600 seconds for queue expiry and 2 seconds for simulated accepted-to-delivered. Inject clock and scheduler. Test expiry before submission at the exact boundary.
3. Room stores trip, incident, consent snapshot, append-only events, outbox, inbox receipts and advisory reasons. In a single transaction update phase, append event and insert eligible rows with UNIQUE(incidentId, recipientId, kind, version). Simulated delivery reads only this database. Acknowledge once per authorised recipient and version. Check identity before querying details or mutating, including deep links. A role switch demonstrates scope only and provides no real authentication.
4. Map all eight fixture states to UI. Keep original delivery facts when showing CORRECTED as a linked update. Cancel unsent rows atomically. For partial submission, stop pending originals and correct only previously submitted recipients. Recheck expiry, consent and version on every retry. Restore Interrupted after lost check-in ownership. Never auto-send on boot.
5. Parse the eight GeoJSON features locally. Match direction and connected edge before distance. Use hw-1 and svc-1 as separate edges. Gate A at 520 m is reachable on hw-1. Gate B is separated. Hours are unknown. Draw bundled geometry with Compose Canvas for P0. No remote tiles, glyphs or geocoder. Missing graph disables advisories only. Record reason codes per approach, suppress repeated cues and stop audio on Rescue.

### Local inference contract

Proposed experiment: Qwen2.5-0.5B-Instruct GGUF Q4_K_M via llama.cpp JNI on arm64. Verify provenance, redistribution terms, tokenizer, native compatibility and actual size before bundling. No performance or Tamil quality assumption. Ship a separate offline assistant build with weights included and a model-free core build.

Expose suspend selectExplanation(context, allowedIds) returning an enum only. Pass a bounded list of typed facts such as DELIVERED, ACK_PENDING, EDGE_MATCH and BARRIER plus a question category. No names, free text from fixtures, coordinates, raw traces or contacts. Use constrained decoding to select an allowed ID, then independently check its predicates against the current event version. Render reviewed locale resources with deterministic slots. Unknown, conflicting or stale outputs fall back to the default explanation. Never render raw tokens. E.g. QUEUED permits WAITING_NETWORK and CANCEL_BEFORE_SEND when cancellable, never RECEIVED.

Run lazy inference in a separate private process with one request at a time, no tools or database access. Show the template first. Provisional limits are 512 context tokens, 16 output tokens and a 2 s request deadline including load. Abort native work on timeout, trip start, Rescue, thermal or memory pressure. Drop late callbacks by request ID and event revision. No model work on the timer, audio or sensor threads. Disable inference on unsupported devices. Record aggregate timings and fallback counts only. Require measurable benefit over template selection before enabling by default.

## 1. Architecture and ownership

Ship an offline Android demonstration first. Keep incident decisions on the handset so a network outage cannot prevent a check-in. The pilot service owns contact authorisation, durable message submission and recipient acknowledgements. Prevent consumes trip data read-only. A failed map lookup must never block Rescue.

| Boundary | Proposed implementation | Owns |
| --- | --- | --- |
| Android shell | Kotlin, Jetpack Compose, ViewModel, StateFlow | Permissions, readiness, navigation and accessibility |
| Trip runtime | Foreground service, coroutines, Android location and SensorManager adapters | Sample lifecycle, clocks, health and bounded memory |
| Rescue core | Pure Kotlin state machine | Evidence, confirmation, deadlines, incident transitions |
| Prevent core | Kotlin, local road graph, MapLibre display | Direction, conflict lookup and advisory suppression |
| Persistence | Room, Keystore-backed field encryption | Trip state, incident journal, outbox and consent snapshots |
| P0 transport | Local fake inbox and deterministic clock | Synthetic receipts, failure injection, replay |
| P1 service | FastAPI, PostgreSQL/PostGIS, transactional worker | Access checks, idempotency, incident events and geospatial queries |
| P1 dashboard | Next.js over authenticated HTTPS | Scoped operator views and review decisions |
| Research pipeline | Python, GeoPandas, scikit-learn, optional ONNX Runtime | Offline feature evaluation and signed model artifacts |

Keep the pilot a modular monolith. Start with PostgreSQL-backed jobs. Add Redis or distributed processing only after measuring contention. AWS is a deployment option, not a dependency for local testing.

## 2. Suggested repository layout

| Path | Responsibility |
| --- | --- |
| android/app | Compose screens, foreground service, dependency wiring |
| android/core/trip | Sample types, fake clock, quality flags and replay |
| android/core/rescue | Pure reducer, incident invariants, unit tests |
| android/core/prevent | Map matching, exposure rules, warning priority |
| android/data | Room migrations, encryption, transport adapters |
| services/api | FastAPI endpoints, contracts, authorisation |
| services/worker | Notification jobs, expiry and reconciliation |
| web/operator | Pilot dashboard and access tests |
| data/fixtures | Synthetic traces, road graph and expected events |
| research | Label definitions, splits, evaluation and model cards |
| docs | ADRs, API schema, privacy decisions and release evidence |

Use separate demo and pilot application IDs, databases and signing configurations. The demo has no live provider bindings or network permission. Bundle local map fixtures. Verify the merged manifest in CI. Never ship a toggle that converts a demo into a live sender.

## 3. Android runtime

Start a trip from a visible user action. Check location grants, notification availability, device sensors and selected recipients before declaring readiness. Start the location foreground service while the app is visible. Show an ongoing status notification with end-trip and manual SOS actions. Audit target SDK requirements on each supported Android release before pilot distribution.

Use the foreground UI when visible and an actionable notification when backgrounded. Do not assume unrestricted screen launch, audio playback or lock-screen access. Hide precise coordinates from lock-screen content. Warn before enabling monitoring if the check-in cannot be presented reliably.

Register callbacks on a dedicated dispatcher. Convert readings to canonical units at ingestion. Keep detection off the UI thread. A single serial reducer processes commands and sensor events. Persist transitions before emitting UI effects. Stop listeners on trip end and handle permission revocation, battery restrictions and process loss explicitly.

### Sample contracts

| Record | Required fields | Missing-data policy |
| --- | --- | --- |
| Fix | monotonic timestamp, UTC capture time, latitude, longitude, horizontal accuracy m | Speed m/s, bearing and speed accuracy nullable |
| Motion | monotonic timestamp, sensor kind, x/y/z, unit and accuracy | Missing gyroscope sets degraded mode |
| Evidence | event ID, time bounds, valid feature mask, source, rule version | Never zero-fill missing evidence |
| RoadContext | directed edge, confidence, hazard IDs, source revision and expiry | No specific advice on uncertain match |
| IncidentEvent | event ID, incident ID, sequence, kind, actor, timestamp | Duplicate IDs ignored, stale sequence reconciled |

Use elapsed time for intervals and UTC for audit. Never compare elapsed times across boots. Prototype budgets are 1 Hz location, 50 Hz motion and a 15-second rolling pre-event buffer. Record actual cadence and gaps. Tune using physical-device power and fidelity tests. Discard raw samples after feature extraction unless separately consented.

## 4. Rescue detection design

### Feature extraction

1. Reject invalid timestamps, out-of-order samples, impossible coordinates and untrusted speed readings. Preserve rejection reasons.
2. Estimate pre-event speed from a robust median of recent valid fixes. Compute signed speed change over actual elapsed seconds. GPS speed change is an interval estimate, not peak impact force.
3. Compute acceleration magnitude from all three axes. Record peak, duration, saturation and deviation from the estimated gravity baseline. Integrate angular-rate magnitude over the same window as a rotation feature.
4. Compare post-event motion variation and subsequent valid speed with the pre-event baseline. A dropped phone can also remain still. Stillness is supporting evidence only.
5. Return one of insufficient evidence, continue monitoring or request check-in. Freeze the feature schema and rule version on the event.

### P0 replay rules

Synthetic fixtures supply labelled feature flags through an explicit replay adapter. These flags test orchestration. They cannot establish real-world crash accuracy.

~~~text
if manualConfirmed:
    escalate(reason = MANUAL)
else if incidentOpen:
    appendEvidenceWithoutResettingDeadline()
else if impact and ((credibleSpeedLoss and changedMotion)
                    or (strongRotation and changedMotion)):
    beginCheckIn()
else:
    continueMonitoringWithQualityFlags()
~~~

The second path allows stationary-impact scenarios without a GPS speed drop. Both paths can miss collisions. Test abrupt braking, phone drops, potholes, low-speed impacts, continued sliding, stationary strikes, GPS gaps and changes in phone placement. P1 begins in shadow mode with no automatic external sends. Promote only after independent evaluation.

### Incident state machine

~~~mermaid
stateDiagram-v2
    [*] --> Monitoring
    Monitoring --> Checking : Evidence
    Monitoring --> Queued : Manual SOS
    Checking --> Cancelled : Safe
    Checking --> Queued : Help or active timeout
    Checking --> Interrupted : Runtime lost
    Interrupted --> Checking : Fresh confirmation
    Interrupted --> Cancelled : Safe
    Queued --> Cancelled : Cancel before claim
    Queued --> Expired : Deadline passed
    Queued --> Submitted : Service accepts
    Submitted --> Corrected : Safety update
    Submitted --> Closed : Explicit resolution
~~~

Incident phase and per-recipient delivery are independent. Acknowledgement never resolves an incident automatically. After terminal resolution, resume monitoring only if the trip remains active.

**Race handling.** Store versioned transitions and pending outbox entries in one Room transaction. A timeout carries the check-in generation and succeeds only if that generation is still checking. A safe action committed first invalidates the timer. If a worker has claimed the message, treat delivery as uncertain, reconcile by event ID and queue a correction where needed. Never promise cancellation of an in-flight request.

**Recovery.** Restore the persisted phase after restart. A lost active timer enters Interrupted and requests a fresh decision. Re-rendering the screen must not reset an active deadline. Use a monotonic timer for the proposed 20-second demo countdown. Persist a UTC expiry for queued work, provisionally 10 minutes from escalation. On unreliable time after reboot, quarantine pending sends for review.

## 5. Pilot delivery and offline operation (P1 only)

1. Create a client incident UUID and immutable escalation event UUID once. Persist one local submission record with recipient references.
2. Attempt immediate submission while active. Use scheduled work only for durable retries, never as a precise check-in timer.
3. Validate credentials, trip ownership, contact consent, expiry and payload size server-side. Store the incident, event and one job per authorised recipient atomically.
4. Workers claim jobs with leases. Recheck cancellation, consent and expiry before each attempt. Use the same provider idempotency key for retries. For ambiguous provider timeouts, reconcile status before resending.
5. Apply capped exponential backoff with jitter to retryable errors. Stop at expiry. Treat invalid destinations as permanent failures. Surface partial failures per recipient.
6. Accept signed delivery receipts and authenticated contact acknowledgements separately. Deduplicate callbacks and reject state regressions.

Guarantee one logical alert per incident, recipient and event kind/version. External exactly-once delivery is not guaranteed. An HTTP acceptance response never means a contact was notified. Corrections must reference the original event and preserve history.

For P2 iTantra experiments use an authenticated, recipient-encrypted envelope with random packet ID, expiry, hop limit and replay cache. Forward only with participant consent. Never broadcast plaintext coordinates or medical details. Relay receipt is separate from destination receipt. Do not require a nearby phone to approve an individual SOS.

## 6. Pilot service contract

Base path /v1. Require scoped bearer authentication. Mutations carry Idempotency-Key and a request ID. Return the original result for identical retries and 409 for mismatched payload reuse. Use UTC ISO 8601 timestamps and WGS84 coordinates.

| Method and route | Behaviour |
| --- | --- |
| POST /contacts/invitations | Create short-lived, single-use opt-in invitation |
| POST /contacts/{id}/accept | Bind authenticated contact to invitation |
| DELETE /contacts/{id} | Revoke access and suppress pending sends |
| POST /incidents | Create incident and outbox jobs, return 202 |
| GET /incidents/{id} | Return authorised summary, version and recipient states |
| POST /incidents/{id}/events | Add correction, cancellation request or resolution with expected version |
| POST /incidents/{id}/acknowledgements | Acknowledge as authenticated recipient |
| POST /providers/{provider}/receipts | Verify signature, timestamp and replay ID |
| GET /corridors/{id}/manifest | Retrieve reviewed, versioned map package metadata |

Example synthetic request for POST /incidents

~~~json
{
  "incident_id": "6f1a53b7-bc90-4e04-8606-1234567890ab",
  "event_id": "7c7a1b30-a254-46da-aab6-000000000002",
  "reason": "CHECK_TIMEOUT",
  "occurred_at": "2026-12-16T09:00:00Z",
  "expires_at": "2026-12-16T09:10:00Z",
  "location": null,
  "location_status": "UNAVAILABLE",
  "recipient_ids": ["demo-contact-1"],
  "rule_version": "replay-v1"
}
~~~

A location object requires lat, lon, accuracy_m and captured_at. Reject conflicting statuses. Example response

~~~json
{"version":1,"phase":"SUBMITTED","recipients":[{"id":"demo-contact-1","status":"PENDING"}]}
~~~

Return 401 for missing identity, 404 for inaccessible incidents, 409 for version conflicts, 410 for expired submissions, 422 for invalid input and 429 with Retry-After for throttling. Never include sensitive payloads in error strings.

## 7. Storage and security

| Table | Keys and constraints |
| --- | --- |
| contacts | owner_id, recipient_id, consent_version, accepted_at, revoked_at |
| trips | device-local trip_id, started_at, ended_at, capability flags |
| incidents | id, owner_id, phase, version, expiry, encrypted location |
| incident_events | event_id primary key, unique incident_id plus sequence |
| delivery_jobs | unique event_id plus recipient_id, lease_until, attempts, next_attempt_at |
| receipts | unique provider plus external_event_id, verified_at |
| road_edges | directed edge ID, revision, geometry, limit provenance |
| hazards | feature ID, access edge, direction, hours, confidence, review status |
| review_log | actor, purpose, entity reference, action, timestamp |

Index active delivery jobs by status and next attempt. Use GiST spatial indexes on public road geometry. Keep identifiable incidents separate from the analytical map dataset. Do not expose precise incident coordinates in metrics, logs, URLs or push previews.

Use TLS, managed server encryption keys, short-lived access tokens and revocable sessions. Require object-level checks for every read and write. Contacts see only addressed incidents. Operators need assigned scope and audited access. Research exports require separate approval and aggregation. P0 fixtures reset locally. Before P1 configure retention, backup expiry, deletion jobs and recovery tests. Block deployment until these values are approved.

## 8. Prevent engine

Build a directed corridor graph from reviewed map extracts. Store entrances, crossings, side-road connections, barriers, grade separation and applicable direction. Preserve provenance and expiry. A missing barrier tag is unknown evidence.

1. Match the recent fix sequence to edges using distance, heading and graph continuity. Withhold precise advice if competing roads remain plausible.
2. Traverse the planned route ahead. For an unknown turn, warn only about conflicts common to plausible paths.
3. Find conflicts by reachable entrance and along-route distance. A nearby school behind a barrier does not automatically create a highway crossing.
4. Use verified schedules in local time. Retain uncertainty for holidays, stale data and missing weather. Avoid assuming pedestrian absence.
5. Select one highest-priority cue, deduplicate by approach and interrupt instantly on Rescue. Rearm only after leaving and reapproaching the segment.
6. Display a numerical advisory only for a reviewed vehicle class, direction, segment and valid limit. Cap the advisory at the applicable verified limit. If a necessary input is unknown, use a qualitative warning. Do not calculate a speed from an arbitrary weighted score.

Cache signed corridor bundles with version and checksum. Install atomically and retain the last known valid version. On expiry, suppress stale numerical guidance. A rejected package cannot affect Rescue.

Verified incident clusters enter a review queue. Deduplicate shared crashes, account for traffic exposure and exclude raw personal identifiers. Publish changed road guidance only after reviewer approval and a versioned release.

## 9. Verification and rollout

| Suite | PRD coverage | Technique |
| --- | --- | --- |
| Detector replay | A01–A02 | Fixed-clock traces, missing samples and noisy sensors |
| Reducer | A03–A05, A08 | Boundary-time cancellation, manual bypass, reboot and repeated impacts |
| Delivery | A06–A07, A11–A12 | Offline cancellation, timeout after commit, duplicate receipt, expiry and correction |
| Road graph and audio | A09–A10 | Parallel roads, reversed direction, stale bundles, audio preemption |
| Lifecycle and access | A13–A14 | Listener teardown, cross-account requests, contact revocation |

Planned CI runs formatting, Kotlin unit tests, Android lint, debug assembly, fixture schema checks and demo-manifest inspection. Add emulator UI tests, physical-device screen-off trials, database migration tests and provider sandbox tests before P1. Exercise low-memory termination, battery saver, loss of notification permission and intermittent connectivity.

For model evaluation split by participant, trip and site before windowing. Keep incident duplicates together. Compare GPS-only, motion-only and fused baselines. Report event-level recall, false prompts and escalations per monitored hour, latency percentiles and battery drain. Separate simulated from independently verified events. Never deliberately stage hazardous road incidents.

**Rollout order** — local replay, internal shadow monitoring, consented provider sandbox, independently reviewed limited pilot. Maintain separate switches for automatic submission, map updates and model promotion. If delivery reliability or false escalations breach agreed thresholds, disable external automation, expose degraded status and preserve manual contact options. No release gate is satisfied by this design document alone.
