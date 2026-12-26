# VEGAM | Claude Design instructions

Read PRD.md and TECH.md first. Build a clickable, high-fidelity Android P0 prototype for VEGAM, “Every Second Matters”. Use the PRD for behaviour and TECH for state transitions. Start with the journey map and component inventory, then build the prototype in the same session. Keep pilot-only work in a separate handoff note. Do not change the Android project.

## Design direction

Design for a rider glancing at a mounted phone in daylight and a passenger using one hand under stress. Spend 70% of design effort on Rescue and 30% on Prevent. The main question after an incident is “Who knows I might need help?”

Use a warm white canvas, midnight navy text, deep teal primary controls, amber for reduced capability and red for urgent actions. Use Roboto with tabular timer digits. Try 32 sp headings, 18 sp body, 56 sp timer. Use text and icons together. Avoid decorative maps, glass effects, tiny metrics and colour-only feedback. Use a simple route line with a single marked hazard as the trip visual.

Start at 390 × 844 dp. Check 360 dp width, 200% text, dark mode and Tamil text expansion. Allow wrapping. Use at least 48 dp targets and 64 dp main actions. Keep critical actions separated and above system navigation. Specify TalkBack order, labels and announcements. Announce meaningful timer milestones without interrupting action labels.

## Build these linked screens

Every screen, dialog, notification and recipient view must visibly say “Demo — No help will be sent”. Use fictional data and local simulation only. Never request real permissions, contact providers, open a live dialler or send messages.

1. Welcome and setup. Explain motion, location, notifications and sharing individually. Offer “Explore demo”. Preview fictional recipients and let the user simulate missing permissions.
2. Home. Lead with readiness, who receives alerts, Start trip and a distinct manual SOS. In reduced mode explain what is missing and offer a simulated manual call.
3. Active trip. Show monitoring status, fix age, low battery variant, End trip and SOS. Start only on explicit action. End ordinary tracking while retaining any open incident.
4. Prevent. Show a brief “School crossing ahead. Slow down.” cue once per approach. Suppress it on ambiguous roads. Avoid speed numbers. Rescue immediately replaces this cue.
5. Check-in. Full screen “Possible crash. Are you safe?” with a configurable 20-second demo timer. Show “I'm safe” and “I need help” simultaneously. The first cancels pending escalation. The second opens incident status immediately. Timeout records no response, never a confirmed injury. Annotate voice and vibration cues.
6. Manual SOS. Show hold progress, release to cancel and a separate accessible tap-and-confirm path. Both confirmed paths bypass the crash timer.
7. Incident status. Lead with an accurate summary such as “1 of 2 contacts acknowledged”. Show trigger, event time in IST, last fix time, accuracy and coordinates when available. Include stale and unavailable location variants. Give each person a separate row for queued offline, accepted by service, delivery confirmed, acknowledged, failed or expired. Keep simulated call options available. Never imply dispatch.
8. Contact inbox. From a separate preview control switch to the recipient, inspect the same incident and tap “Acknowledge”. Return to the rider and update only that recipient. Explain that acknowledgement means they saw the alert.
9. Recovery. Offline copy reads “Waiting for network. No contact notified.” Allow cancellation before transmission and simulate expiry at 10 minutes. After transmission offer a correction to the same recipients. Restore interrupted incidents without duplicating alerts or sending on reopen.

## Prototype review

Keep scenario controls outside the app frame. Include reset, network toggle, time advance, recipient switch and synthetic event replay. Wire every primary action. Use the same incident across views.

Demonstrate these paths from a clean reset.

- Start trip → crossing cue → possible crash → I'm safe → trip resumes with no alert.
- Stationary impact replay → timeout → offline queue → reconnect → delivery → one acknowledgement.
- Manual SOS → accessible confirmation → partial failure → correction.
- GPS loss alone → reduced monitoring, no alert. Offline expiry → reconnect → no stale send.

Deliver the interactive prototype, a screen index, reusable components with variants, colour and type tokens, and a Kotlin Jetpack Compose handoff table mapping each screen to state, actions and transitions. Check every P0 acceptance scenario in PRD.md. List any unimplemented interactions honestly.
