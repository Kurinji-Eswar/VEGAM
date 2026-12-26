# VEGAM | Product requirements

**Every Second Matters** · v0.2 · 17 December 2026 · Proposed Android pilot

**Primary theme** — Emergency Care that Saves Crash Victims  
**Supporting theme** — Safer Speeds on Rural Roads and Highways

## Offline release contract | P0

This section governs P0 wherever later pilot requirements differ. See [audit](AUDIT.md), [delivery plan](OFFLINE_PLAN.md) and [design handoff](design/README.md). These are proposed requirements. No Android acceptance tests have passed yet.

**From first launch in airplane mode**, complete setup, start a fictional trip, replay movement, receive a cue, answer a check-in, inspect an incident as rider or authorised contact, acknowledge it and restart without a login, download, SIM, server or prior cache. Both roles run on one handset. “Reconnect” advances a simulator only. Never forward demo records to a pilot. Without a communication path nobody outside the device receives an alert. Keep “Demo · No help will be sent” visible throughout, including notifications and model explanations.

Use the 31 paired exports as visual references including stress and handoff boards. Follow BRAND.md and tokens. Keep main actions at least 64 dp tall with 32 dp separation between critical choices. Support English and Tamil with reviewed local strings and recorded cues, visual equivalents and optional haptics. Provide a two-second SOS hold and an equally discoverable tap-and-confirm route. Add an access-denied screen with no names, map or incident details. Complete missing settings, consent simulation and deletion confirmation. Separate scenario controls from the rider UI.

### Optional local language assistant

Offer “Explain this status” on a settled Rescue timeline and “Why did I get this warning?” in the parked Prevent recap. Example Rescue answer for a delivered but unacknowledged simulation is “The demo shows delivery. Nobody has acknowledged it yet.” Example Prevent answer is “The school gate opened onto your route. The other school was behind a barrier.” Only show facts recorded for this event. Preserve unknowns. Always provide instant reviewed text without a model.

No chat while moving, medical advice, emergency decisions, generated directions, speed recommendations or autonomous actions. The model may select a relevant explanation from approved wording. It cannot change an alert, contact, warning, timer or spoken cue. The user can disable it and clear local history. Default to templates pending device and language review.

### Additional acceptance criteria

| ID | Test | Pass condition |
|---|---|---|
| A15 | Fresh install, airplane mode, empty caches | Entire scripted journey works in both roles with no outbound requests or real intents |
| A16 | Missing, corrupt, slow or killed model | Immediate template remains usable and A01–A14 outcomes match model-off runs |
| A17 | Ask about a queued alert, then change its state | No invented delivery or stale explanation appears |
| A18 | Replay both schools and an ambiguous match | Only the direct approach cues. Recap uses logged reasons and claims no opening hours |
| A19 | Start Rescue during inference or audio | Cancel both, display check-in immediately and discard late results |
| A20 | 360 dp, 200% text, dark mode, Tamil, TalkBack | All critical controls reachable, ordered and labelled without colour reliance |
| A21 | Delete completed demo history and restart | No deleted incident, inbox row, explanation or pending job returns |

## 1. Product decision

Build one journey experience for Indian car occupants and two-wheeler riders. Allocate roughly 70% of effort to Rescue and 30% to Prevent. A person starts a trip once. Rescue checks whether they might need help after an unusual event. Prevent gives brief advance warnings about relevant roadside hazards. Both use the same location stream and work without dedicated vehicle hardware.

The first question the app must answer after an incident is **who knows I might need help?** A queued message, a delivered message, a person acknowledging it and an ambulance being dispatched are different events. Never imply any of the latter from the former.

## 2. Who needs what

| User | Job | Failure to avoid |
| --- | --- | --- |
| Solo rider on a rural road | Request help even if unable to operate the phone | GPS loss interpreted as a crash |
| Driver approaching a settlement | Hear one useful warning before a conflict point | Alerts for schools on unrelated roads |
| Passenger | Trigger SOS without waiting for automatic detection | Manual help blocked by missing sensor data |
| Trusted contact | Understand when and where the incident occurred and acknowledge it | Stale location presented as live |
| Pilot operator | Review delivery failures and disputed events | Unrestricted access to journey histories |

## 3. Release boundaries

| Release | Deliverable | Exit condition |
| --- | --- | --- |
| P0 demonstration | Android journey, synthetic sensor replay, manual SOS, confirmation timer, simulated contact inbox, local advisory corridor | All acceptance scenarios below pass with external delivery disabled |
| P1 closed pilot | Explicit trip monitoring on real phones, consented contacts, pilot dashboard, English and Tamil prompts, offline queue, reviewed road data | Device, privacy and safety reviews completed before enrolment |
| P2 partner trials | Additional languages, responder integration, trauma-facility directory, iTantra relay, multi-phone evidence | Separate agreements, verified coverage, security review and field evaluation |

P0 must visibly label every screen and notification **Demo · No help will be sent**. The demo cannot reach a live provider. No automatic vehicle control, medical diagnosis, guaranteed rescue, public emergency dispatch or public release of unvalidated speed values.

## 4. Rescue requirements

### R1 — Readiness and trip control

- Explain location, motion, notifications and data sharing separately. Let users explore the demo without granting real permissions.
- In the pilot, require a verified, opted-in contact before enabling automatic sharing. Show the recipient list before starting. Provide a manual call option even when setup is incomplete.
- Home shows Start trip, manual SOS, recipient readiness and monitoring availability. During a trip show End trip, latest fix age, battery warning and monitoring status.
- Start tracking only on explicit action. End releases sensors and stops ordinary location collection. An unresolved incident stays visible until explicitly handled. Automatic trip detection is deferred.

### R2 — Identify a possible crash

- Compare recent movement with the impact window and subsequent motion. Use speed change, acceleration, rotation and location quality when available.
- Treat sudden GPS speed loss as evidence for review. It cannot trigger external notification alone. Never convert a missing speed sample to zero.
- Include a separate path for a stationary vehicle struck by another vehicle. Do not require a high starting speed in every case.
- If evidence is incomplete, show reduced monitoring capability. Never report that the rider is safe because the algorithm found no event.
- Group repeated signals during the same open incident. A second impact must not restart the countdown.

### R3 — Check on the person

Display a large prompt, vibrate and play a short spoken message where available. Suppress preventive guidance while Rescue is active.

> Possible crash. Are you safe? Choose “I’m safe” or “I need help”.

Use a configurable 20-second demonstration countdown. This is a UX assumption to evaluate. “I’m safe” cancels pending escalation. “I need help” skips the remaining delay. Timeout creates an unconfirmed incident, never a confirmed injury. Manual SOS uses a deliberate press-and-hold with an accessible confirmation alternative and bypasses detection.

### R4 — Notify and acknowledge

The alert must name the trigger, event time, last available coordinates, accuracy, fix time and a way to acknowledge. Omit missing location and say it is unavailable. Do not include medical history by default.

> VEGAM demo — Possible crash. No response to the check-in. Last location recorded at 14:31 IST, accuracy approximately 35 m. Open the incident to review.

Show each recipient separately. Supported states include queued offline, accepted by service, delivery confirmed, acknowledged, failed and expired. Acknowledgement means the person saw the alert. It does not promise assistance. If no acknowledgement arrives, keep manual contact options visible.

### R5 — Recover from failures

- Offline users see “Waiting for network. No contact notified.” Allow cancellation before transmission. Expire stale pending alerts after a configurable demo interval of 10 minutes.
- If an alert already left the phone, offer a correction to the same recipients. Never claim the original was recalled.
- After restart, restore incident state and show any interruption. Do not create a new incident for a retry. Never dispatch an old countdown solely because the app reopened.
- P1 may offer a user-confirmed SMS draft. Opening the messaging app is not evidence of delivery.

## 5. Prevent requirements

| ID | Behaviour | Acceptance |
| --- | --- | --- |
| P1 | Match the location to the road and direction of travel | Suppress specific advice on ambiguous parallel roads |
| P2 | Inspect upcoming crossings, market entrances, junctions, curves and school gates | Ignore passed hazards and inaccessible adjacent facilities |
| P3 | Use verified schedules and approach direction | Unknown hours remain unknown. Never infer an empty road |
| P4 | Explain the dominant hazard in one short audio cue | Example “School crossing ahead. Slow down.” |
| P5 | Support reviewed speed advisories | Only show a number with valid source, segment and applicable limit. Otherwise give qualitative guidance |
| P6 | Consolidate overlapping warnings | One cue per approach unless risk materially changes. Rescue always interrupts |

Use a synthetic corridor for P0. Include a school with direct access, a school behind a barrier on a service road and a junction after a bend. P1 requires local road review. No automatic changes to recommendations from a single report or unreviewed cluster.

## 6. Screen and interaction priorities

1. **Home** — monitoring readiness, trusted contacts, Start trip and persistent manual SOS.
2. **Journey** — high-contrast status, current speed if reliable, quiet advisory strip, end control.
3. **Safety check** — full-screen prompt when foregrounded, distinct labelled actions, visible countdown and no map interaction required.
4. **Incident** — event time, location freshness, delivery timeline, correction and manual contact options.
5. **Contact inbox** — recipient-scoped incident, acknowledgement and update history.
6. **Settings** — contact consent, language, sound, data deletion and demo controls.
7. **Pilot dashboard** — authorised incident queue, delivery failures, evidence review and audit history.

Support large text, screen readers, touch targets of at least 48 dp and status cues independent of colour. Never require typing while moving. Voice recognition is optional future work. Audio playback alone does not establish that a prompt was heard.

## 7. Acceptance scenarios

| ID | Given and when | Expected result |
| --- | --- | --- |
| A01 | Trip replay includes hard braking without impact | No automatic alert |
| A02 | GPS disappears in a tunnel | Speed shown as unknown, no invented stop |
| A03 | Positive replay followed by “I’m safe” | Countdown closes, zero queued messages |
| A04 | Positive replay continues without response | Exactly one logical simulated alert per recipient |
| A05 | Manual SOS with no fix | Incident includes location unavailable |
| A06 | Offline incident cancelled before reconnect | No later send |
| A07 | Delivery acknowledgement is duplicated | Timeline records one acknowledgement |
| A08 | App restarts during check-in | Same incident restored, interrupted state explained |
| A09 | Direct school gate versus separated service road | Only the connected approach triggers a cue |
| A10 | Rescue starts during an advisory | Prevent audio stops immediately |
| A11 | User marks safe after delivery | Recipients receive a correction, original remains auditable |
| A12 | Expired queued alert reconnects | No delayed emergency notification |
| A13 | Trip ends normally | Location and motion collection stop |
| A14 | Unauthorised user opens incident | Access refused without leaking details |

## 8. Measurement and release decisions

Measure false prompts and false escalations separately per 100 monitored hours. Report recall only on independently labelled collision events with sample counts and uncertainty. Measure event-to-prompt, escalation-to-service and service-to-acknowledgement separately at median and p95. Report offline cases and missing acknowledgements separately.

For Prevent, measure missed reviewed conflicts, irrelevant alerts per 100 km, warning lead time and advisories exceeding the applicable limit. Segment results by vehicle type, phone placement, device tier, location quality and road type.

Demo acceptance requires all 14 scenarios, no external messages, no duplicate logical alerts and no advisory above the fixture limit. These checks establish software behaviour only. Before field use, agree on risk thresholds with qualified reviewers, test on physical devices and document failures. Do not infer lives saved from demo performance.

## 9. Privacy and unresolved decisions

Default to local processing and no continuous route upload. Share only incident-scoped data with selected recipients. Request separate consent for research. Provide revocation, export and deletion. Exclude medical profiles and raw audio from P0.

Before P1 decide who operates the pilot, which corridor has reviewed data, what evidence supports detection thresholds, which contact provider can confirm delivery, and what retention policy applies. Keep external dispatch disabled until these decisions are signed off.

See TECH.md for interfaces, failure handling and verification.
