# VEGAM

**Every Second Matters.** VEGAM is an Android journey companion for Indian two-wheeler riders and car occupants. Rescue (70% of the product) checks on a person after an unusual event and tells their trusted contacts exactly what is known. Prevent (30%) gives one short warning before a real roadside conflict point. This system styles the P0 demonstration, where nothing is ever sent to anyone.

## Who we design for

- **A rider glancing at a mounted phone in daylight.** One glance must answer “am I being watched over right now?”. High contrast, big type, one status per screen.
- **A passenger using one hand under stress.** Targets are large, critical actions are far apart, and nothing requires typing or a map.
- **A trusted contact reading an alert.** They need when, where, how fresh, and a way to say “I saw this”.

## Voice and content

- **Say exactly what is known.** Queued, accepted by service, delivered, acknowledged and dispatched are different facts. Never imply a later one from an earlier one. “1 of 2 contacts acknowledged”, never “Help is on the way”.
- **Plain, calm, short.** Sentences under 12 words on urgent screens. No exclamation marks, no blame, no medical words.
- **Name missing data.** “Location unavailable”, “Speed unknown”, “Fix 3 min old”. Never show 0 for unknown, never call stale data live.
- **Every screen carries the demo label:** `Demo · No help will be sent`.
- **Time is IST, 24-hour:** `14:31 IST`. Accuracy is approximate: `about 35 m`.
- **Tamil runs about 30–40% longer.** Copy wraps; nothing truncates; buttons grow in height, not shrink in type.

| Do | Don't |
| --- | --- |
| Waiting for network. No contact notified. | Sending alert… |
| Meena saw your alert. | Meena is coming to help. |
| Location unavailable | 0.0000, 0.0000 |
| School crossing ahead. Slow down. | Reduce speed to 30 km/h |

## Visual foundations

**Colour is meaning, never decoration.** Each colour pairs with an icon and a word so nothing relies on hue alone.

| Role | Token | Means |
| --- | --- | --- |
| Ground | `canvas`, `surface`, `surface-sunk` | Warm white by day, deep night in dark mode |
| Text | `ink`, `ink-muted` | Midnight navy; muted only for meta |
| Primary | `teal` + `on-teal`, `teal-tint` + `teal-ink` | Start trip, I'm safe, Acknowledge, “ready” |
| Reduced | `amber` + `on-amber`, `amber-tint` + `amber-ink` | GPS lost, low battery, offline, stale location, the demo banner |
| Urgent | `red` + `on-red`, `red-tint` + `red-ink` | SOS, I need help, failed delivery. Nothing else is red |

- **Type:** Roboto. `heading-xl` 32 for the one question per screen, `body` 18 for everything people read, `meta` 15 is the floor. The countdown uses `timer` 56 with tabular numerals so digits never jump. Tamil falls back to Noto Sans Tamil.
- **Size:** every control is at least `target-min` (48 dp). Main actions are `target-main` (64 dp) high and full-width. Two critical actions are separated by `space-8`, sit above the system navigation bar, and never share a row with a destructive action.
- **Shape:** `radius-md` buttons and rows, `radius-lg` cards, `radius-pill` status pills and the SOS ring. Flat surfaces with a hairline `line` border; `elev-1` only for the one floating card.
- **Trip visual:** a single route line with one marked hazard. No decorative maps, glass, gradients or tiny metrics.
- **Motion:** only to show progress (SOS hold ring, countdown). Under Reduce Motion the ring is replaced by a stepped bar and the countdown by spoken milestones.

## Maps

Maps appear only where they answer a question: what is ahead (Trip, Prevent), why a cue stayed silent, where and how fresh the last location is (Incident, contact view) and the trip summary. Check-in, SOS, Settings and the lock screen never show a map.

- **Plain and flat:** `map-land`, `map-block`, `map-road`, `map-road-edge`. No satellite, no terrain, no decorative POIs.
- **While moving: heading-up**, rider dot in the lower fifth, no pan or zoom gestures. **After an incident: north-up**, centred on the pin.
- **Live location** = solid `map-accuracy` pin with its accuracy circle. **Stale** = hollow dashed `map-stale` pin. **Unavailable** = no map at all, said in words. Never a fake pin.
- **Every map fact is also text** in a chip over the map (time, accuracy, distance, coordinates). TalkBack reads one summary label.
- **Scale bar** bottom-left, **credit** bottom-right. The demo uses one fictional corridor (PRD §5); the build uses MapLibre with an offline corridor bundle and falls back to text if the map fails.

## Iconography and illustration

- System icons are Material Symbols Rounded, 24 dp, always paired with a text label.
- Road hazards use the VEGAM hazard set (Assets → Hazards), shown at 48–72 dp inside a `teal-tint` tile.
- Calm spot illustrations (Assets → Illustrations) appear only on setup and resolved states — never on an urgent screen.
- Contact avatars are illustrated and fictional (Assets → Avatars). Every name in the demo is made up.

## Accessibility rules

- Text contrast 4.5:1 in both themes; controls and focus rings 3:1. Checked for every pairing above.
- Works at 360 dp width and 200% font scale: rows wrap, buttons grow taller, nothing is clipped.
- TalkBack reads the demo banner once per screen, then the heading, then the primary action. The countdown announces at 20, 10 and 5 seconds only, never over an action label.
- Status is always icon + word + colour, never colour alone.

## Components

DemoBanner, ActionButton, StatusPill, ReadinessCard, RecipientRow, Countdown, SosHold, HazardCue, FreshnessChip, MapCard. Styles live in `components/bundle.css` (classes prefixed `vg-`); each component's page shows its states.
