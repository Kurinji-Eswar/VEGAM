import sys; sys.path.insert(0, '/home/claude/vegam/canvas')
import gen
from gen import LIGHT as T, B
INK, MUT, LINE = T['ink'], T['muted'], T['line']

def table(cls, cols, rows):
    head = ''.join(f'<th scope="col" style="width:{w}%;text-align:left;padding:10px 12px;font-size:14px;font-weight:700;color:{MUT};background:{T["sunk"]};border-bottom:1px solid {LINE}">{h}</th>' for h, w in cols)
    body = ''
    for r in rows:
        cells = ''
        for j, c in enumerate(r):
            tag = 'th scope="row"' if j == 0 else 'td'
            close = 'th' if j == 0 else 'td'
            cells += f'<{tag} style="text-align:left;vertical-align:top;padding:10px 12px;font-size:15px;line-height:1.4;font-weight:{600 if j == 0 else 400};border-bottom:1px solid {LINE}">{c}</{close}>'
        body += f'<tr>{cells}</tr>'
    return f'<table class="{cls}" style="width:100%;border:1px solid {LINE};border-radius:16px;background:#fff"><thead><tr>{head}</tr></thead><tbody>{body}</tbody></table>'

def chip(kind, text):
    bg, fg = {'ok': (T['tealt'], T['teali']), 'static': (T['ambert'], T['amberi']), 'no': (T['redt'], T['redi'])}[kind]
    return f'<span style="display:inline-flex;align-items:center;min-height:26px;padding:2px 10px;border-radius:999px;background:{bg};color:{fg};font-size:14px;font-weight:600">{text}</span>'
def code(t): return f'<code style="font-family:ui-monospace,Menlo,monospace;font-size:13.5px;background:{T["sunk"]};padding:1px 5px;border-radius:5px">{t}</code>'

def page(name, title, sections, h):
    css = '.t{border-collapse:separate;border-spacing:0;overflow:clip}.t tbody tr:last-child th,.t tbody tr:last-child td{border-bottom:0}'
    secs = ''.join(f'<section style="display:flex;flex-direction:column;gap:12px"><h2 style="margin:0;font-size:24px;line-height:1.25;font-weight:700">{t}</h2>{("<p style=\"margin:0;font-size:16px;line-height:1.45;color:" + MUT + "\">" + sub + "</p>") if sub else ""}{inner}</section>' for t, sub, inner in sections)
    html = f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;600;700&amp;display=swap">
<style>
body{{margin:0}}
{css}
</style>
</helmet>
<div style="width:1440px;min-height:{h}px;box-sizing:border-box;padding:64px 72px;background:{T['canvas']};color:{INK};font-family:Roboto,system-ui,sans-serif;display:flex;flex-direction:column;gap:40px">
<header style="display:flex;align-items:center;gap:18px"><img src="{B('lockup')}" alt="VEGAM" style="height:48px"><div><h1 style="margin:0;font-size:40px;line-height:1.1;font-weight:700">{title}</h1><p style="margin:6px 0 0;font-size:17px;color:{MUT}">P0 demonstration · v0.1 · Demo — no help is ever sent</p></div></header>
{secs}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":1440,"height":{h}}}}}'>
class Component extends DCLogic {{
renderVals() {{ return {{}}; }}
}}
</script>
</body>
</html>
'''
    open(f'/home/claude/vegam/canvas/project/{name}', 'w').write(html)

# ---------- Board 1: screen index + Compose handoff ----------
idx = [
 ('Welcome', 'Welcome.dc.html', 'Promise, set up, or explore the demo with no permissions'),
 ('What VEGAM uses', 'Permissions.dc.html', 'Motion, location, notifications, sharing — each explained alone; simulate one missing'),
 ('Who gets alerts', 'Recipients.dc.html', 'Fictional contacts, invite states, message preview'),
 ('Home — ready / reduced', 'Main · HomeReduced', 'Readiness, recipients, Start trip, separate manual SOS, simulated call'),
 ('Active trip', 'Trip · TripReduced', 'Monitoring status, speed or Unknown, fix age, road-ahead map, End trip, SOS'),
 ('Prevent', 'PreventCue · PreventQuiet', 'One spoken cue per approach; silent for the school behind the barrier'),
 ('Check-in', 'CheckIn · CheckInInterrupted', '20 s countdown, I\'m safe / I need help; restored after restart'),
 ('Manual SOS', 'SosHold · SosConfirm', 'Hold 2 s with progress ring; accessible tap-and-confirm'),
 ('Incident', 'Incident · IncidentStale · IncidentFailure', 'Who knows, per-recipient rows, live / stale / no location, retry, correction'),
 ('Recovery', 'Offline · Expired · Correction', 'Waiting for network, cancel before send, 10-min expiry, correction history'),
 ('Contact view', 'ContactInbox · ContactAcked', 'Recipient-scoped alert, map, Acknowledge'),
 ('System', 'Notifications · Settings', 'Lock-screen notifications without coordinates; consent, language, deletion, demo controls'),
 ('Trip ended', 'TripEnded.dc.html', 'Route summary; collection stopped'),
 ('Stress tests', 'Stress360 · Stress360Trip · Stress200 · StressDark · StressTamil', '360 dp, 200% text, dark mode, Tamil'),
 ('Prototype', 'Prototype.dc.html', 'One shared incident, live clock, scenario controls, event log'),
]
compose = [
 ('HomeScreen', code('HomeUiState(readiness, recipients, openIncident?)'), 'startTrip, openSos, openIncident, callSimulated', 'Idle → TripActive; any → SosHold; banner → Incident'),
 ('TripScreen', code('TripUiState(monitoring: Full|Reduced, speed: Known|Unknown, fixAgeS, road: RoadAhead, cue: Cue?)'), 'endTrip, openSos', 'Evidence → CheckIn (cue cleared); End → TripEnded, sensors released'),
 ('PreventCueStrip', code('Cue(hazardId, approachId, spokenAt)'), '—', 'Shown once per approach; Rescue clears it immediately'),
 ('CheckInScreen', code('CheckIn(incidentId, generation, deadlineElapsed, interrupted: Boolean)'), 'markSafe, needHelp', 'Safe → Cancelled; Help or timeout (same generation) → Queued; process loss → Interrupted'),
 ('SosHoldScreen', code('SosHold(progress 0..1)'), 'holdStart, holdRelease, openConfirm', 'Held 2 s → Queued(MANUAL); release → back'),
 ('SosConfirmSheet', code('—'), 'confirmSos, dismiss', 'Confirm → Queued(MANUAL)'),
 ('IncidentScreen', code('IncidentUiState(phase, trigger, eventTimeIst, location: Live|Stale|Unavailable, recipients: List&lt;RecipientRow&gt;, expiresAt)'), 'cancelBeforeSend, sendCorrection, retry(recipient), callSimulated, startNewSos, close', 'Queued → Submitted | Cancelled | Expired; Submitted → Corrected | Closed'),
 ('RecipientRow', code('RecipientState: QueuedOffline|Accepted|Delivered|Acknowledged|Failed|Expired|Cancelled|Corrected'), '—', 'Per recipient, independent of incident phase; no regressions'),
 ('MapCard', code('MapState: RoadAhead(headingDeg, pos, nextHazard) | LastFix(pos, accuracyM, fixAt, stale) | Unavailable'), '—', 'MapLibre + offline corridor bundle; on failure render coordinates text'),
 ('ContactAlertScreen', code('ContactView(incidentSummary, location, ackedAt?)'), 'acknowledge, callSimulated', 'Delivered → Acknowledged (idempotent)'),
 ('TripEndedScreen', code('TripSummary(duration, cues, alertsSent)'), 'goHome', 'Open incident stays visible on Home'),
 ('SettingsScreen', code('Settings(contacts, language, spokenPrompts, countdownS, cues, demo)'), 'edit, deleteData, openDemoControls', '—'),
]
page('Handoff.dc.html', 'Screen index and Compose handoff', [
 ('Screen index', 'Every artboard on this canvas, grouped by flow. All screens share one fictional incident: rider Ravi, possible crash at 14:31 IST.',
  table('t', [('Screen', 22), ('Artboards', 33), ('What it does', 45)], [(a, code(b), c) for a, b, c in idx])),
 ('Kotlin Jetpack Compose handoff', 'One ViewModel per screen reading a single serial Rescue reducer (TECH.md §3–4). Persist each transition before emitting UI effects.',
  table('t', [('Composable', 16), ('State', 38), ('Actions', 22), ('Transitions', 24)], compose)),
], 2150)

# ---------- Board 2: acceptance + a11y + gaps + pilot ----------
OK, ST, NO = (lambda t='Prototype': chip('ok', t)), (lambda t='Static board': chip('static', t)), (lambda t='Not shown': chip('no', t))
acc = [
 ('A01', 'Hard braking without impact', 'Replay “Hard braking, no impact” logs evidence reviewed, no alert', OK()),
 ('A02', 'GPS disappears in a tunnel', 'Speed shows Unknown, fix age grows, amber reduced pill, no alert', OK() + ' ' + ST('TripReduced')),
 ('A03', 'Positive replay, then I\'m safe', 'Countdown closes, 0 messages queued, trip resumes', OK()),
 ('A04', 'Positive replay, no response', 'Timeout → one logical alert per recipient (Meena, Arun)', OK()),
 ('A05', 'Manual SOS with no fix', 'Incident says Location unavailable, no map', OK() + ' ' + ST('IncidentFailure')),
 ('A06', 'Offline incident cancelled before reconnect', 'Rows become Cancelled — never sent; no later send', OK()),
 ('A07', 'Duplicate acknowledgement', 'Second tap impossible after the first; timeline keeps one', OK()),
 ('A08', 'App restarts during check-in', 'Same incident restored as Interrupted; fresh choice asked', OK() + ' ' + ST('CheckInInterrupted')),
 ('A09', 'Direct school gate vs separated service road', 'Cue for the direct gate only; barrier school logged silent', OK() + ' ' + ST('PreventQuiet')),
 ('A10', 'Rescue starts during an advisory', 'Cue strip and audio cleared the moment check-in opens', OK()),
 ('A11', 'Marked safe after delivery', 'Correction to the same people; history keeps the original', OK() + ' ' + ST('Correction')),
 ('A12', 'Expired queued alert reconnects', 'Expired after 10 min; reconnect sends nothing', OK() + ' ' + ST('Expired')),
 ('A13', 'Trip ends normally', 'Trip ended: location and motion collection stopped', OK() + ' ' + ST('TripEnded')),
 ('A14', 'Unauthorised user opens incident', 'No screen designed for the refusal state', NO()),
]
a11y = [
 ('Every screen', '1 Demo banner (read once) → 2 screen heading → 3 status pill → 4 content → 5 primary action → 6 secondary actions', 'Status is icon + words + colour, never colour alone'),
 ('Check-in', 'Heading “Possible crash. Are you safe?” → timer → I\'m safe → I need help', 'Announce at 20, 10 and 5 s only (polite live region); never over an action label'),
 ('Manual SOS', 'Heading → hold button (“Hold for 2 seconds to send SOS”) → tap-and-confirm', 'Announce “SOS sent” once; hold progress is not announced every step'),
 ('Incident', 'Headline (“1 of 2 contacts acknowledged”) → trigger and time → map summary → each recipient row → actions', 'Row label: name, state, time. Announce state changes per recipient once'),
 ('Maps', 'One summary label per map, e.g. “Map: last location at 14:31, accurate to about 35 metres”', 'Every map fact also appears as text in a chip'),
 ('Stress', '360 dp, 200% text, dark, Tamil boards', 'Text wraps; buttons grow taller; nothing truncates'),
]
gaps = [
 ('Real permissions and system dialogs', 'Simulated only, by design (CLAUDE_DESIGN.md)'),
 ('Live speech and vibration', 'Annotated on screens; the prototype does not play audio or vibrate'),
 ('Unauthorised access refusal (A14)', 'No designed screen yet — needs a recipient-scoped “You don’t have access” state'),
 ('Settings sub-screens', 'Contact management, language picker, data deletion confirm and demo-controls screen are rows only'),
 ('Lock-screen actions', 'Notification buttons are drawn but not wired'),
 ('Heading-up map', 'Rotates with the route in the prototype; no pinch, pan or recentre (intentional while riding)'),
 ('Dark mode and Tamil', 'Shown on stress boards only; the prototype runs in light mode, English'),
 ('Battery saver, permission revoked mid-trip, low memory kill', 'Not simulated in the prototype'),
]
pilot = [
 ('Consent', 'Opt-in invitation flow for contacts (single-use link, accept, revoke); show recipients before automatic sharing'),
 ('Delivery', 'Real provider with delivery receipts; SMS draft fallback (opening the messaging app is not delivery evidence)'),
 ('Maps', 'Signed, versioned corridor bundle with reviewed school hours and limits; numeric advisories only with valid source'),
 ('Languages', 'Reviewed English and Tamil prompts; spoken check-in in both'),
 ('Operator dashboard', 'Authorised incident queue, delivery failures, evidence review, audit history (web)'),
 ('Safety and privacy', 'Device, privacy and safety reviews before enrolment; retention and deletion jobs configured'),
]
page('Acceptance.dc.html', 'Acceptance, accessibility and gaps', [
 ('P0 acceptance scenarios (PRD §7)', 'Where each one can be seen on this canvas. Prototype = run it in the clickable prototype; Static board = a dedicated artboard.',
  table('t', [('ID', 7), ('Scenario', 27), ('What the design shows', 44), ('Where', 22)], acc)),
 ('TalkBack order and announcements', '', table('t', [('Screen', 16), ('Reading order', 52), ('Announcements and rules', 32)], a11y)),
 ('Not implemented — honestly', '', table('t', [('Interaction', 34), ('Status', 66)], gaps)),
 ('Pilot-only work (P1 handoff note)', 'Kept out of the P0 demo on purpose.', table('t', [('Area', 18), ('Work', 82)], pilot)),
], 2500)
print('ok')
