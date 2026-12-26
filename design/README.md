# VEGAM — design handoff

**Every Second Matters** · P0 demonstration · v0.1 (Dec 2026). Every screen says **“Demo · No help will be sent”**. All people and places are fictional.

## Live design (open in Claude)

- **Design canvas + clickable prototype:** https://claude.ai/artifact/425dyMh4EyntHmjg6GVvnG — press Play on “Clickable prototype” (top row).
- **Design system:** https://claude.ai/artifact/3aMEJnBK5PpdiEEQX5ZFcC

## What is in this folder

| Path | Use it for |
|---|---|
| `BRAND.md` | Voice, colour meaning, type, sizes, maps rules, accessibility rules |
| `screens/png/` | 2× screenshots of all 31 screens (reference while building) |
| `screens/html/` | Each screen as a standalone HTML page (open in a browser; exact spacing and colours) |
| `screens/index.json` | Screen list with sizes |
| `tokens/tokens.json` | Source of truth for colours (light + dark), type, spacing, radius |
| `tokens/tokens.css`, `tokens/components.css` | CSS variables + `vg-` component classes (web dashboard, contact web view) |
| `handoff/compose/VegamTheme.kt` | Jetpack Compose theme: `VegamColors` (light/dark), typography, shapes, dimens. Copy into the app when you start |
| `assets/` | Logo (mark + lockup SVG), illustrations, road-hazard icons, demo avatars |
| `fixtures/demo_corridor.geojson` | The PRD §5 synthetic corridor (highway, service road, barrier, 2 schools, market, junction) for MapLibre and the Prevent engine |
| `fixtures/demo_incident.json` | The shared demo incident, recipients and state names |
| `source/` | Generators that produced the canvas (Python) + the prototype source |

The Android project (`app/`) was not changed.

## Screen index

| Screen | Artboards | What it does |
|---|---|---|
| Welcome | Welcome.dc.html | Promise, set up, or explore the demo with no permissions |
| What VEGAM uses | Permissions.dc.html | Motion, location, notifications, sharing — each explained alone; simulate one missing |
| Who gets alerts | Recipients.dc.html | Fictional contacts, invite states, message preview |
| Home — ready / reduced | Main · HomeReduced | Readiness, recipients, Start trip, separate manual SOS, simulated call |
| Active trip | Trip · TripReduced | Monitoring status, speed or Unknown, fix age, road-ahead map, End trip, SOS |
| Prevent | PreventCue · PreventQuiet | One spoken cue per approach; silent for the school behind the barrier |
| Check-in | CheckIn · CheckInInterrupted | 20 s countdown, I'm safe / I need help; restored after restart |
| Manual SOS | SosHold · SosConfirm | Hold 2 s with progress ring; accessible tap-and-confirm |
| Incident | Incident · IncidentStale · IncidentFailure | Who knows, per-recipient rows, live / stale / no location, retry, correction |
| Recovery | Offline · Expired · Correction | Waiting for network, cancel before send, 10-min expiry, correction history |
| Contact view | ContactInbox · ContactAcked | Recipient-scoped alert, map, Acknowledge |
| System | Notifications · Settings | Lock-screen notifications without coordinates; consent, language, deletion, demo controls |
| Trip ended | TripEnded.dc.html | Route summary; collection stopped |
| Stress tests | Stress360 · Stress360Trip · Stress200 · StressDark · StressTamil | 360 dp, 200% text, dark mode, Tamil |
| Prototype | Prototype.dc.html | One shared incident, live clock, scenario controls, event log |

## Compose handoff — screen → state → actions → transitions

| Composable | State | Actions | Transitions |
|---|---|---|---|
| HomeScreen | HomeUiState(readiness, recipients, openIncident?) | startTrip, openSos, openIncident, callSimulated | Idle → TripActive; any → SosHold; banner → Incident |
| TripScreen | TripUiState(monitoring: Full\|Reduced, speed: Known\|Unknown, fixAgeS, road: RoadAhead, cue: Cue?) | endTrip, openSos | Evidence → CheckIn (cue cleared); End → TripEnded, sensors released |
| PreventCueStrip | Cue(hazardId, approachId, spokenAt) | — | Shown once per approach; Rescue clears it immediately |
| CheckInScreen | CheckIn(incidentId, generation, deadlineElapsed, interrupted: Boolean) | markSafe, needHelp | Safe → Cancelled; Help or timeout (same generation) → Queued; process loss → Interrupted |
| SosHoldScreen | SosHold(progress 0..1) | holdStart, holdRelease, openConfirm | Held 2 s → Queued(MANUAL); release → back |
| SosConfirmSheet | — | confirmSos, dismiss | Confirm → Queued(MANUAL) |
| IncidentScreen | IncidentUiState(phase, trigger, eventTimeIst, location: Live\|Stale\|Unavailable, recipients: List<RecipientRow>, expiresAt) | cancelBeforeSend, sendCorrection, retry(recipient), callSimulated, startNewSos, close | Queued → Submitted \| Cancelled \| Expired; Submitted → Corrected \| Closed |
| RecipientRow | RecipientState: QueuedOffline\|Accepted\|Delivered\|Acknowledged\|Failed\|Expired\|Cancelled\|Corrected | — | Per recipient, independent of incident phase; no regressions |
| MapCard | MapState: RoadAhead(headingDeg, pos, nextHazard) \| LastFix(pos, accuracyM, fixAt, stale) \| Unavailable | — | MapLibre + offline corridor bundle; on failure render coordinates text |
| ContactAlertScreen | ContactView(incidentSummary, location, ackedAt?) | acknowledge, callSimulated | Delivered → Acknowledged (idempotent) |
| TripEndedScreen | TripSummary(duration, cues, alertsSent) | goHome | Open incident stays visible on Home |
| SettingsScreen | Settings(contacts, language, spokenPrompts, countdownS, cues, demo) | edit, deleteData, openDemoControls | — |

Rescue state machine (TECH.md §4): `Monitoring → Checking → (Cancelled | Queued | Interrupted)`, `Queued → (Cancelled | Expired | Submitted)`, `Submitted → (Corrected | Closed)`. Incident phase and per-recipient delivery are independent; acknowledgement never closes an incident.

## Backend notes (P0 → P1)

- P0 has **no network**: the “service” is a local fake inbox with a deterministic clock. Prototype timings: check-in **20 s**, queued alert expiry **10 min**, accepted → delivered **2 s**.
- Recipient states to model: `QUEUED_OFFLINE, ACCEPTED, DELIVERED, ACKNOWLEDGED, FAILED, EXPIRED, CANCELLED, CORRECTED` — one logical alert per incident × recipient × event version; acknowledgements idempotent.
- P1 API contract: TECH.md §6 (`POST /v1/incidents`, `/events`, `/acknowledgements`, receipts). Use `fixtures/demo_incident.json` as seed data.
- Maps: MapLibre with an offline bundle built from `fixtures/demo_corridor.geojson`; if the map fails, show coordinates as text. Never draw a pin when location is unavailable.

## P0 acceptance scenarios — where to see them

| ID | Scenario | What the design shows | Where |
|---|---|---|---|
| A01 | Hard braking without impact | Replay “Hard braking, no impact” logs evidence reviewed, no alert | Prototype |
| A02 | GPS disappears in a tunnel | Speed shows Unknown, fix age grows, amber reduced pill, no alert | Prototype, TripReduced |
| A03 | Positive replay, then I\'m safe | Countdown closes, 0 messages queued, trip resumes | Prototype |
| A04 | Positive replay, no response | Timeout → one logical alert per recipient (Meena, Arun) | Prototype |
| A05 | Manual SOS with no fix | Incident says Location unavailable, no map | Prototype, IncidentFailure |
| A06 | Offline incident cancelled before reconnect | Rows become Cancelled — never sent; no later send | Prototype |
| A07 | Duplicate acknowledgement | Second tap impossible after the first; timeline keeps one | Prototype |
| A08 | App restarts during check-in | Same incident restored as Interrupted; fresh choice asked | Prototype, CheckInInterrupted |
| A09 | Direct school gate vs separated service road | Cue for the direct gate only; barrier school logged silent | Prototype, PreventQuiet |
| A10 | Rescue starts during an advisory | Cue strip and audio cleared the moment check-in opens | Prototype |
| A11 | Marked safe after delivery | Correction to the same people; history keeps the original | Prototype, Correction |
| A12 | Expired queued alert reconnects | Expired after 10 min; reconnect sends nothing | Prototype, Expired |
| A13 | Trip ends normally | Trip ended: location and motion collection stopped | Prototype, TripEnded |
| A14 | Unauthorised user opens incident | No screen designed for the refusal state | Not shown |

## TalkBack order and announcements

| Screen | Reading order | Announcements and rules |
|---|---|---|
| Every screen | 1 Demo banner (read once) → 2 screen heading → 3 status pill → 4 content → 5 primary action → 6 secondary actions | Status is icon + words + colour, never colour alone |
| Check-in | Heading “Possible crash. Are you safe?” → timer → I'm safe → I need help | Announce at 20, 10 and 5 s only (polite live region); never over an action label |
| Manual SOS | Heading → hold button (“Hold for 2 seconds to send SOS”) → tap-and-confirm | Announce “SOS sent” once; hold progress is not announced every step |
| Incident | Headline (“1 of 2 contacts acknowledged”) → trigger and time → map summary → each recipient row → actions | Row label: name, state, time. Announce state changes per recipient once |
| Maps | One summary label per map, e.g. “Map: last location at 14:31, accurate to about 35 metres” | Every map fact also appears as text in a chip |
| Stress | 360 dp, 200% text, dark, Tamil boards | Text wraps; buttons grow taller; nothing truncates |

## Not implemented in the design

| Interaction | Status |
|---|---|
| Real permissions and system dialogs | Simulated only, by design (CLAUDE_DESIGN.md) |
| Live speech and vibration | Annotated on screens; the prototype does not play audio or vibrate |
| Unauthorised access refusal (A14) | No designed screen yet — needs a recipient-scoped “You don’t have access” state |
| Settings sub-screens | Contact management, language picker, data deletion confirm and demo-controls screen are rows only |
| Lock-screen actions | Notification buttons are drawn but not wired |
| Heading-up map | Rotates with the route in the prototype; no pinch, pan or recentre (intentional while riding) |
| Dark mode and Tamil | Shown on stress boards only; the prototype runs in light mode, English |
| Battery saver, permission revoked mid-trip, low memory kill | Not simulated in the prototype |

## Pilot-only work (P1)

| Area | Work |
|---|---|
| Consent | Opt-in invitation flow for contacts (single-use link, accept, revoke); show recipients before automatic sharing |
| Delivery | Real provider with delivery receipts; SMS draft fallback (opening the messaging app is not delivery evidence) |
| Maps | Signed, versioned corridor bundle with reviewed school hours and limits; numeric advisories only with valid source |
| Languages | Reviewed English and Tamil prompts; spoken check-in in both |
| Operator dashboard | Authorised incident queue, delivery failures, evidence review, audit history (web) |
| Safety and privacy | Device, privacy and safety reviews before enrolment; retention and deletion jobs configured |

## Prototype demo paths (from Reset)

1. **Safe:** Start trip → wait for the crossing cue → Moving impact → I'm safe. No alert.
2. **Offline:** Start trip → Go offline → Stationary impact → +10 s ×2 → Go online → View as Meena → Acknowledge.
3. **Manual:** Arun delivery fails → SOS → Can't hold → Yes, send → +10 s → I'm safe — send a correction.
4. **Degraded:** Start trip → GPS lost (no alert) → Go offline → SOS → +10 min (expires) → Go online. Nothing sent.
