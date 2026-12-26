# VEGAM — advertising plan, product vision and tech stack

**Working brief · 26 December 2026**  
**Tagline:** Every Second Matters  
**Campaign stage:** Demonstration and pilot-partner discovery. No public safety or emergency-response claim.

## 1. The vision

VEGAM is an Android journey companion designed for Indian two-wheeler riders and car occupants. Its central question is: **after an unusual event, what is known, and who knows it?** Rescue gets priority. It checks on the person, offers a deliberate manual SOS path and shows the status of each trusted contact separately. Prevent adds a single timely warning for a relevant road conflict, only when the route and evidence support it.

The product should feel calm under stress: one clear question per screen, large actions, plain language and explicit unknowns. It must distinguish a queued alert from delivery, acknowledgement and actual assistance. It must never present an old location as live or an unreviewed road estimate as a speed limit. The intended balance is approximately **70% Rescue and 30% Prevent**. See the [PRD](../PRD.md) and [brand system](../design/BRAND.md).

### Product promise by stage

| Stage | What people can see | What we may say |
| --- | --- | --- |
| **P0: current offline demo** | Fictional trip, synthetic impact replay, check-in, local simulated contact inbox, bundled corridor warning | “Explore how VEGAM could work.” Every screen and ad end card says **Demo · No help will be sent**. |
| **P1: proposed closed pilot** | Real phone sensing, opted-in contacts, reviewed road data and a delivery service, after validation | Describe only capabilities proven by device, provider, consent and field evidence. Enrol a limited, informed test group. |
| **P2: proposed partner trials** | Wider coverage and possible responder or facility integrations | Make partnership and outcome claims only after the integrations and measurements exist. |

The P0 build has no live emergency delivery. The pilot Mappls shell has launched on a phone, but the recorded session obtained no GPS fixes or rendered map tiles; subsequent diagnostics recorded a MapView construction error. Sixty JVM tests were reported in pass 6, while device acceptance and field effectiveness remain open. See [implementation status](IMPLEMENTATION_STATUS.md), [acceptance evidence](ACCEPTANCE_EVIDENCE.md) and [Mappls status](MAPPLS_INTEGRATION.md). These limits govern every ad and demo.

## 2. Who the campaign speaks to

| Audience | Need | Message angle | Appropriate call to action now |
| --- | --- | --- | --- |
| Riders and car occupants | Understand what a safety check would look like | “A clear check-in, with room to say ‘I’m safe’.” | Explore the fictional demo, when a controlled demo link is available. |
| Passengers | A deliberate way to ask for help | Show the accessible manual SOS confirmation in the demo. | Watch a guided demo. |
| Trusted contacts | Know what an alert status actually means | Show “queued”, “delivered” and “acknowledged” as separate states. | See the contact-side demo. |
| Road-safety, mobility and emergency-care partners | Review whether the concept is worth a controlled pilot | Explain the safety architecture, evidence gaps and review plan. | Request a pilot discussion through an approved contact channel. |

**Initial campaign objective:** recruit informed reviewers and pilot partners, and learn whether viewers understand the product. A public install campaign is premature while the app cannot provide real emergency help and device acceptance remains incomplete.

## 3. Core campaign idea

### Concept: “Know what is known”

**Hero line:** VEGAM. Every Second Matters.  
**Support line for the current demo:** A clearer look at the moments after an unusual journey event.  
**End card:** Explore the offline demonstration. **Demo · No help will be sent.**

The creative focuses on the status timeline rather than a dramatic collision. It shows a quiet road context, a readable check-in, then a simulated incident view that says exactly where an alert stands. The visual centre is the moment a person or contact can understand the next step without guessing.

### Thirty-second film outline

| Time | Visual | On-screen copy / narration | Evidence rule |
| --- | --- | --- | --- |
| 0–4 s | Daylight road, parked or passenger viewpoint; VEGAM mark | “Every second matters.” | No phone interaction shown by a moving rider. |
| 4–9 s | Clean journey status and one fictional roadside cue | “One clear warning when the route supports it.” | Label as a synthetic example; no numeric speed advice. |
| 9–16 s | Demo check-in screen with two large choices | “Possible crash. Are you safe?” | Screen carries the demo banner. Do not imply validated detection. |
| 16–23 s | Simulated incident timeline: queued, then delivered | “See what happened to each alert.” | Never collapse queued, delivered and seen into “help is coming.” |
| 23–27 s | Contact view: “1 of 2 contacts acknowledged” | “Know who has seen it.” | Acknowledgement means seen only. |
| 27–30 s | Brand lockup and clear demo label | “VEGAM. Every Second Matters. Explore the demo.” | Final frame: **Demo · No help will be sent**. |

**Production versions:** 30-second story, 15-second status-focused cut, 6-second brand cut and a static contact-timeline card. Make vertical and square layouts from the same approved copy. An English master can be produced first; Tamil copy and voice must be reviewed by qualified speakers before release. Captions should carry every spoken fact. No accident footage, sirens, fear-based countdown or implied ambulance dispatch.

### Copy bank for P0

**Usable now, with the demo label visible:**

- “A fictional journey. A clear check-in. A visible status timeline.”
- “See the difference between queued, delivered and acknowledged.”
- “Explore how a road warning stays quiet when the route is uncertain.”
- “VEGAM demo: no alert leaves this phone.”

**Hold until demonstrated and reviewed:** live crash recognition, automatic contact notification, accurate nearby hospitals, reliable Tamil speech, real-time Mappls navigation, measured warning lead time and any claim about reducing injury or saving lives.

**Never use:** “Help is on the way”, “Guaranteed rescue”, “Detects every crash”, “Works without any signal and still alerts contacts”, or a fabricated response-time statistic.

## 4. Visual and sound direction

Use the existing [VEGAM lockup](../design/assets/logo/vegam_lockup.svg), [screen exports](../design/screens/png/) and [tokens](../design/tokens/tokens.json). Warm white or deep navy is the ground; teal marks a primary action, amber marks uncertainty and red is reserved for urgent controls. Roboto is the main typeface with Noto Sans Tamil fallback. Use large captions, high contrast and an icon plus a word for every status. Preserve the actual UI hierarchy; do not make a polished film that depicts controls or maps the build does not have.

Keep sound calm and optional. The app’s six reviewed spoken recordings are currently absent, so the ad cannot imply a functioning spoken check-in. Any ad voiceover or music is a separately produced creative asset with cleared rights; a silent, fully captioned cut must also work. See [optional assets](OPTIONAL_ASSETS.md).

## 5. Tech stack behind the story

| Layer | Current implementation / evidence | Proposed next stage |
| --- | --- | --- |
| Android experience | Kotlin, Jetpack Compose, Material 3, local English and draft Tamil resources | Accessibility and translation review; physical-device layout tests. |
| Rescue decisions | Pure Kotlin reducer, explicit incident phases, injected time in tests, serialized repository commands | Validate real sensing, thresholds, permissions, background and process-loss behavior before pilot use. |
| Local data | Room database with snapshot, journal, outbox, migrations and clock-rollback quarantine | Device-executed migration, restart and deletion tests; pilot privacy design. |
| Prevent | Bundled GeoJSON corridor, heading/accuracy/continuity matcher and reason codes | Reviewed, versioned road data and real trace evaluation. |
| Maps and location | P0 bundled Canvas map; separate `:pilot` Mappls MapView/GPS shell | Resolve authentication/rendering and obtain real fixes; keep map failure independent of Rescue. |
| Audio | Cancellable local-only audio interface; recordings missing | Record and review cues in English and Tamil; test audio focus on devices. |
| Assistant | Deterministic explanation templates; optional local-inference interfaces, runtime disabled | Consider an on-device model only after verified weights, cancellation, memory and language benchmarks. |
| Pilot service | No deployed delivery service or live contacts | [TECH.md](../TECH.md) proposes FastAPI, PostgreSQL/PostGIS and a transactional worker for scoped consent, delivery, receipts, audit and retention. These are design choices, not shipped features. |
| Operator and research | No live operator dashboard or field-data pipeline | The technical design proposes a Next.js operator view and a Python/GeoPandas/scikit-learn research workflow, subject to privacy and safety review. |
| QA | Reported 60 JVM tests; Android instrumentation authored; [emulator workflow](../.github/workflows/android-emulator.yml) prepared but not run | Execute device acceptance, collect logs and run field trials with qualified reviewers. |

**Intended event flow:** an explicit trip start enables sensing; local evidence reaches the Rescue reducer first; each committed incident state and contact job is stored in Room before the UI reports it. Prevent reads route context separately and yields to Rescue. Only a future consented pilot service may submit a real alert, reconcile delivery receipts and accept a contact acknowledgement. The optional assistant may choose approved explanatory wording after the state is settled; it never decides whether to warn or notify.

### Ad-production stack (proposed)

1. **Source of truth:** this brief, [brand guide](../design/BRAND.md), source SVGs and approved screenshots. Keep a claim register mapping each line to an acceptance result.
2. **Layout and motion:** assemble reusable scenes from the design exports in a motion tool such as Remotion or After Effects; render 30/15/6-second cuts and static cards. Keep editable source files and exported masters together.
3. **Language and accessibility:** version English and reviewed Tamil scripts, captions, alt text and final audio transcripts with the creative. Review at mobile size before export.
4. **Review and delivery:** require product, safety and language sign-off on the same final render; archive the approved file, hash, script and claim register. Do not embed credentials, real contact data or incident logs.

## 6. Distribution and measurement plan

### Phase A — controlled discovery, before public launch

Use a private demo video, partner presentations, road-safety community conversations and an approved demo request page. The page should state the demo limitation above the call to action and collect only the minimum contact information with a clear purpose and retention period. Do not place third-party ad trackers in the offline demo. Measure qualified demo requests, film completion, comprehension of the “no help will be sent” label and whether contacts understand the status terms.

### Phase B — limited pilot recruitment, only after gates pass

Use narrowly described pilot materials with eligibility, supported devices, reviewed corridor, consent and contact requirements. Measure completed onboarding, opted-in contacts, app reliability, false prompts and alert-state comprehension. Safety outcomes require a separate, independently reviewed study; ad clicks or installs cannot establish them.

### Phase C — paid acquisition, only after a release decision

If a public app release and substantiated claims are approved, test app-install creative on Google App campaigns and Meta app-promotion campaigns. Google’s [App campaign guidance](https://support.google.com/google-ads/answer/6247380) covers Search, Play, YouTube, Discover and Display placements; [Meta’s app-promotion guidance](https://business-auth.facebook.com/business/ads) supports app-install objectives. Both channel choices are **future options**, not active campaigns. Use a published app destination, consent-aware measurement and event definitions that do not transmit precise journey or incident data to ad platforms. Compare qualified onboarding and retention, not install count alone.

### Measurement sheet

| Question | Measure | Avoid interpreting it as |
| --- | --- | --- |
| Did viewers understand the concept? | Demo completion and a short comprehension check | Evidence of crash-detection accuracy |
| Did partners engage? | Qualified review or pilot requests | Emergency-service endorsement |
| Can users navigate the demo? | Consentful usability sessions and task success | Real-world safety effectiveness |
| Is the pilot technically ready? | Device acceptance, GPS/map availability, delivery receipts, failures and p95 latency | A promise of rescue |

Set budget and channel allocation only after the destination, creative approvals and pilot capacity are known. Stop any creative that yields the mistaken belief that the current demo contacts emergency help.

## 7. Release gates for any external ad

1. **Truth gate:** every capability shown in the final asset has a linked test or is labelled as a simulation. The ad and destination show the same release stage.
2. **Safety gate:** product and qualified safety reviewers approve the claims, countdown depiction, manual SOS wording and contact-state distinctions. No fear-based accident imagery or guaranteed outcomes.
3. **Accessibility gate:** captions, contrast, legible mobile text and reviewed Tamil (if used) pass review.
4. **Privacy gate:** fictional people and coordinates only; no real rider/contact data in footage or analytics; destination has a documented collection purpose.
5. **Technical gate for install ads:** the release build, store listing, onboarding, privacy controls, device checks and support route are ready. The offline demo alone is a concept, not an emergency tool.

These gates also align with [Google Ads’ misrepresentation policy](https://support.google.com/adspolicy/answer/6020955), which prohibits misleading material omissions and fear-based accident messaging, and with the [ASCI Code](https://www.ascionline.in/wp-content/uploads/2025/07/ASCI-Codes-Guidelines.pdf) on truthful advertising. Policy and legal review should use the versions current at publication.

## 8. Deliverables and decisions

**First creative package:** approved 30/15/6-second scripts, storyboard, one static status card, English captions, demo disclosure, claim register, partner-demo landing-page copy and an export checklist. Use the existing design assets; do not publish or buy media from this brief alone.

**Decisions still needed:** the initial geography and language, who operates the pilot, the demo-request destination, qualified reviewers, the reviewed road corridor, a real delivery provider, privacy/retention terms, media budget and the evidence threshold for a public install campaign.

**Immediate next step:** review the claim matrix and storyboard with the VEGAM team, then produce a rough silent animatic from the existing design screens. Keep the demo label on every frame that depicts product behavior.
