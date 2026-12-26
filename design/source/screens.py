import sys; sys.path.insert(0, '/home/claude/vegam/canvas')
import gen
from gen import *
import vmap
def mapcard(kind, coords, chiptext, h=150):
    return vmap.incident_map(kind, h, over=vmap.chip(chiptext, kind) + vmap.chip(coords, 'plain', 'right:8px;top:8px'))

# ================= SETUP =================
add('Welcome.dc.html', 'Welcome', page('VEGAM Welcome', demo() + body(
  f'<img src="{B("lockup")}" alt="VEGAM" style="height:44px;align-self:flex-start;margin-top:8px">',
  illo('ob_welcome', 300),
  h1('Every second matters.', 30),
  para('VEGAM checks on you after a hard stop and tells the people you choose exactly what it knows.', size=18),
  gap=16) + foot(btn('primary', 'Set up VEGAM', 'arrow_forward', 'Permissions.dc.html'),
  btn('secondary', 'Explore demo without permissions', 'play_circle', 'Main.dc.html', h=56, size=17),
  para('No real permissions are requested in the demo.', size=14, center=True))))

def perm(icon, img, title, why, state):
    s = pill('ok', 'check_circle', 'Allowed (simulated)') if state == 'ok' else pill('reduced', 'block', 'Missing (simulated)')
    return f'<div style="display:grid;grid-template-columns:64px 1fr;gap:12px;align-items:start;padding:12px;border-radius:14px;background:{T["surface"]};border:1px solid {T["line"]}"><img src="{B(img)}" alt="" style="width:64px;height:64px;border-radius:12px;object-fit:cover"><div style="display:flex;flex-direction:column;gap:6px"><div style="font-size:{px(18)};font-weight:600">{title}</div><div style="font-size:{px(15)};line-height:1.35;color:{T["muted"]}">{why}</div>{s}</div></div>'
add('Permissions.dc.html', 'Setup — what VEGAM uses', page('VEGAM Permissions', demo() + top('What VEGAM uses', 'Welcome.dc.html') + body(
  para('Each is explained on its own. Tap one to simulate it missing.', size=16),
  perm('vibration', 'ob_motion', 'Motion', 'Spots a sudden stop or impact. Only during a trip you start.', 'ok'),
  perm('my_location', 'ob_location', 'Location', 'Tells your contacts where. Never uploaded while you ride.', 'miss'),
  perm('notifications', 'ob_notifications', 'Notifications', 'Shows the safety check even when the screen is off.', 'ok'),
  perm('share', 'ob_sharing', 'Sharing', 'Sends an alert only to people you choose, only after a check.', 'ok'),
  gap=10, pad='8px 16px 0') + foot(btn('primary', 'Continue', 'arrow_forward', 'Recipients.dc.html'))))

add('Recipients.dc.html', 'Setup — who gets alerts', page('VEGAM Recipients', demo() + top('Who gets alerts', 'Permissions.dc.html') + body(
  para('These fictional contacts show how alerts work. In the pilot each person must accept an invite first.', size=16),
  rec('Meena Raghavan', 'meena', None, relation=f'{I("check_circle",18)}Mother · accepted invite'),
  rec('Arun Kumar', 'arun', None, relation=f'{I("check_circle",18)}Friend · accepted invite'),
  rec('Kavya S', 'kavya', None, relation=f'<span style="color:{T["amberi"]};display:inline-flex;gap:4px;align-items:center">{I("schedule",18)}Invite pending · will not be alerted</span>'),
  card(f'<div style="font-size:{px(16)};font-weight:600">What they would receive</div><div style="font-size:{px(15)};line-height:1.45;color:{T["muted"]}">“VEGAM demo — Possible crash. No response to the check-in. Last location recorded at 14:31 IST, accuracy about 35 m. Open the incident to review.”</div>', bg=T['sunk'], border='0', pad=14, gap=6),
  gap=10, pad='8px 16px 0') + foot(btn('primary', 'Finish setup', 'check', 'Main.dc.html'), btn('quiet', 'Add a contact', 'person_add', '#', h=48, size=17), gap=4)))

add('HomeReduced.dc.html', 'Home — reduced monitoring', page('VEGAM Home reduced', demo() + top() + body(
  card(f'<div style="display:flex;gap:12px;align-items:center"><div style="width:48px;height:48px;border-radius:14px;background:{T["ambert"]};color:{T["amberi"]};display:grid;place-items:center">{I("warning")}</div><div>{h1("Reduced monitoring", 24)}<p style="margin:2px 0 0;font-size:{px(16)};line-height:1.35;color:{T["muted"]}">The crash check may not open.</p></div></div>'
   + f'<ul style="margin:0;padding:0;list-style:none;display:flex;flex-direction:column;gap:8px;font-size:{px(17)}"><li style="display:flex;gap:8px">{I("check",22,T["teal"])}Motion sensors</li><li style="display:flex;gap:8px">{I("close",22,T["amber"])}<span>Location not allowed — contacts get no position</span></li><li style="display:flex;gap:8px">{I("check",22,T["teal"])}Notifications</li></ul>', border=f'2px solid {T["amber"]}'),
  btn('secondary', 'Fix location access', 'settings', '#', h=56, size=17),
  btn('primary', 'Start trip anyway', 'play_arrow', 'Trip.dc.html'),
  info('Manual SOS still works. A simulated call is always available below.'),
  gap=12, pad='8px 16px 0') + foot(btn('secondary', 'Call Meena (simulated)', 'call', '#', h=56, size=17), btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'))))

# ================= TRIP & PREVENT =================
def trip(kind, extra='', cue=''):
    head = trip_head(kind)
    stats = f'<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">' + \
      f'<div style="padding:12px;border-radius:14px;background:{T["surface"]};border:1px solid {T["line"]}"><div style="font-size:{px(14)};color:{T["muted"]}">Speed</div><div style="font-size:{px(26)};font-weight:600;font-variant-numeric:tabular-nums">{"42 km/h" if kind=="ok" else "Unknown"}</div></div>' + \
      f'<div style="padding:12px;border-radius:14px;background:{T["surface"]};border:1px solid {T["line"]}"><div style="font-size:{px(14)};color:{T["muted"]}">Location fix</div><div style="font-size:{px(26)};font-weight:600;font-variant-numeric:tabular-nums">{"4 s ago" if kind=="ok" else "3 min old"}</div></div></div>'
    return head, stats
h, s = trip('ok')
add('Trip.dc.html', 'Active trip', page('VEGAM Active trip', demo() + top('Trip in progress', None, f'<span style="font-size:{px(16)};color:{T["muted"]};padding-right:12px;font-variant-numeric:tabular-nums">18 min</span>') + body(
  h, s,
  vmap.ahead(120, 250, over=vmap.chip('Next: school crossing · 280 m', 'plain')),
  rec('Meena & Arun', 'meena', None, relation=f'{I("verified_user",18)}Will be told if you need help'),
  gap=12, pad='8px 16px 0') + foot(btn('secondary', 'End trip', 'stop_circle', 'TripEnded.dc.html', h=64), f'<div style="height:20px"></div>', btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'), gap=0)))

h, s = trip('reduced')
add('TripReduced.dc.html', 'Active trip — GPS lost, low battery', page('VEGAM Trip reduced', demo() + top('Trip in progress', None, f'<span style="font-size:{px(16)};color:{T["muted"]};padding-right:12px">31 min</span>') + body(
  h, s,
  card(f'<div style="display:flex;gap:10px;align-items:flex-start">{I("gps_off",24,T["amberi"])}<div><div style="font-size:{px(17)};font-weight:600;color:{T["amberi"]}">No GPS signal (tunnel?)</div><div style="font-size:{px(15)};line-height:1.35;color:{T["amberi"]}">Speed shown as unknown. Losing GPS alone never sends an alert.</div></div></div>', bg=T['ambert'], border='0', pad=14),
  card(f'<div style="display:flex;gap:10px;align-items:flex-start">{I("battery_2_bar",24,T["amberi"])}<div><div style="font-size:{px(17)};font-weight:600;color:{T["amberi"]}">Battery 14%</div><div style="font-size:{px(15)};line-height:1.35;color:{T["amberi"]}">Monitoring continues. Plug in if you can.</div></div></div>', bg=T['ambert'], border='0', pad=14),
  gap=12, pad='8px 16px 0') + foot(btn('secondary', 'End trip', 'stop_circle', 'TripEnded.dc.html'), f'<div style="height:20px"></div>', btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'), gap=0)))

h, s = trip('ok')
add('PreventCue.dc.html', 'Prevent — school crossing cue', page('VEGAM Prevent cue', demo() + top('Trip in progress', None) + body(
  h,
  f'<div role="alert" style="display:grid;grid-template-columns:88px 1fr;gap:12px;align-items:center;padding:14px;border-radius:22px;background:{T["surface"]};border:3px solid {T["amber"]}"><img src="{B("school")}" alt="" style="width:88px;height:88px;border-radius:14px;background:{T["canvas"]};object-fit:contain"><div><div style="font-size:{px(23)};line-height:1.2;font-weight:700">School crossing ahead. Slow down.</div><div style="display:flex;align-items:center;gap:4px;margin-top:6px;font-size:{px(15)};color:{T["muted"]}">{I("volume_up",20)}Spoken once · 300 m</div></div></div>',
  vmap.ahead(110, 210, span=470, focus='school', gate=True, next_label='Map: school gate opens onto your road, 300 metres ahead', over=vmap.chip('School gate on your road · 300 m', 'stale')),
  info('One cue per approach. No speed number unless a reviewed limit exists. A crash check replaces this instantly.'),
  gap=12, pad='8px 16px 0') + foot(btn('secondary', 'End trip', 'stop_circle', 'TripEnded.dc.html'), f'<div style="height:20px"></div>', btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'), gap=0)))

add('PreventQuiet.dc.html', 'Prevent — ambiguous road, cue suppressed', page('VEGAM Prevent suppressed', demo() + top('Trip in progress', None) + body(
  h,
  vmap.ahead(440, 230, dim_b=True, next_label='Map: a school on the service road behind a barrier, not connected to your road', over=vmap.chip('Behind a barrier · not your road', 'plain')),
  f'<div style="display:grid;grid-template-columns:88px 1fr;gap:12px;align-items:center;padding:14px;border-radius:22px;background:{T["sunk"]}"><img src="{B("barrier")}" alt="" style="width:88px;height:88px;border-radius:14px;background:{T["canvas"]};object-fit:contain;opacity:.55"><div><div style="font-size:{px(18)};line-height:1.3;font-weight:600">No cue played</div><div style="font-size:{px(15)};line-height:1.35;color:{T["muted"]};margin-top:4px">This school is behind a barrier on the service road. You are on the highway, so it is not your hazard.</div></div></div>',
  info('Designer note: shown here for review only. Riders see nothing in this case.', 'visibility_off'),
  gap=12, pad='8px 16px 0') + foot(btn('secondary', 'End trip', 'stop_circle', 'TripEnded.dc.html'), f'<div style="height:20px"></div>', btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'), gap=0)))

add('TripEnded.dc.html', 'Trip ended', page('VEGAM Trip ended', demo() + body(
  vmap.trip_map(260), pill('neutral', 'stop_circle', 'Trip ended at 15:02 IST'), h1('You made it. Trip ended.', 28),
  para('Location and motion collection have stopped. Nothing was sent to anyone.', size=17),
  card(f'<div style="display:flex;justify-content:space-between;font-size:{px(16)}"><span style="color:{T["muted"]}">Duration</span><b style="font-variant-numeric:tabular-nums">31 min</b></div><div style="display:flex;justify-content:space-between;font-size:{px(16)}"><span style="color:{T["muted"]}">Cues played</span><b>1 · school crossing</b></div><div style="display:flex;justify-content:space-between;font-size:{px(16)}"><span style="color:{T["muted"]}">Alerts sent</span><b>None</b></div>', gap=10),
  gap=14) + foot(btn('primary', 'Back to home', 'home', 'Main.dc.html'))))

# ================= RESCUE =================
add('CheckInInterrupted.dc.html', 'Check-in — restored after restart', page('VEGAM Check-in interrupted', demo() + body(
  pill('reduced', 'restart_alt', 'VEGAM restarted during a check-in'),
  h1('We lost track for a moment. Are you safe?', 28),
  para('The earlier countdown was stopped by the restart. Nothing was sent. Please choose again.', size=17),
  card(f'<div style="font-size:{px(15)};line-height:1.5;color:{T["muted"]}">Same incident · possible crash at 14:31 IST<br>No new alert was created.</div>', bg=T['sunk'], border='0', pad=14),
  gap=14, pad='24px 16px 0') + foot(btn('primary', "I'm safe", 'check_circle', 'Main.dc.html', h=72, size=22),
  para('Closes the incident. Nothing is sent.', size=15, center=True), '<div style="height:24px"></div>',
  btn('urgent', 'I need help', 'sos', 'Incident.dc.html', h=72, size=22), para('Alerts your contacts now.', size=15, center=True), gap=6)))

def sos_ring(off):
    return f'<div style="position:relative;width:220px;height:220px;display:grid;place-items:center;align-self:center"><svg viewBox="0 0 220 220" width="220" height="220" aria-hidden="true" style="position:absolute;inset:0;transform:rotate(-90deg)"><circle cx="110" cy="110" r="100" fill="none" stroke="{T["redt"]}" stroke-width="12"></circle><circle cx="110" cy="110" r="100" fill="none" stroke="{T["red"]}" stroke-width="12" stroke-linecap="round" stroke-dasharray="628.3" stroke-dashoffset="{off}"></circle></svg><button aria-label="SOS, 60 percent held. Release to cancel" style="width:176px;height:176px;border-radius:999px;border:0;background:{T["red"]};color:{T["onred"]};font-family:inherit;font-size:{px(40)};font-weight:700;line-height:1">SOS<span style="display:block;font-size:{px(16)};font-weight:600;margin-top:6px">Keep holding</span></button></div>'
add('SosHold.dc.html', 'Manual SOS — hold', page('VEGAM SOS hold', demo() + top('Manual SOS', 'Main.dc.html') + body(
  h1('Hold for 2 seconds to alert Meena and Arun', 26, True),
  para('Release early to cancel. Skips the crash check.', center=True),
  '<div style="height:12px"></div>', sos_ring(251),
  para('1.2 s of 2 s', center=True, size=16),
  gap=10, pad='16px 16px 0') + foot(btn('secondary', "Can't hold? Tap to send with a confirm step", 'touch_app', 'SosConfirm.dc.html', h=64, size=17), btn('quiet', 'Cancel', 'close', 'Main.dc.html', h=48, size=17), gap=8)))

add('SosConfirm.dc.html', 'Manual SOS — tap and confirm', page('VEGAM SOS confirm', demo() + top('Manual SOS', 'SosHold.dc.html') + body(gap=0)
  + f'<div style="position:absolute;inset:36px 0 0;background:{T["scrim"]};display:flex;align-items:flex-end"><div role="dialog" aria-modal="true" aria-labelledby="dlg" style="width:100%;background:{T["surface"]};border-radius:22px 22px 0 0;padding:24px 16px 28px;display:flex;flex-direction:column;gap:12px;box-sizing:border-box">{demo()}<h1 id="dlg" style="margin:8px 0 0;font-size:{px(26)};line-height:1.2;font-weight:700">Send an SOS now?</h1>{para("Meena and Arun will get your last location (14:31 IST, about 35 m) and a way to acknowledge.", size=17)}<div style="height:8px"></div>{btn("urgent", "Yes, send SOS", "sos", "IncidentFailure.dc.html", h=72, size=21)}<div style="height:16px"></div>{btn("secondary", "No, go back", "close", "SosHold.dc.html", h=56, size=17)}</div></div>'))

add('IncidentStale.dc.html', 'Incident — location stale', page('VEGAM Incident stale', demo() + body(
  pill('urgent', 'emergency', 'Incident open · alert sent'), h1('Both contacts have the alert', 28),
  para('Possible crash · no response to the check-in. Event at 14:31 IST.', size=16),
  mapcard('stale', '10.8012, 78.6911', '14:27 · 4 min old', 170),
  info('No newer location. Your contacts are told it is 4 minutes old — never shown as live.', 'history'),
  rec('Meena Raghavan', 'meena', 'delivered', '14:32'), rec('Arun Kumar', 'arun', 'delivered', '14:32'),
  gap=12) + foot(btn('secondary', 'Call Meena (simulated)', 'call', '#', h=56, size=17), btn('primary', "I'm safe — send a correction", 'health_and_safety', 'Correction.dc.html'))))

add('IncidentFailure.dc.html', 'Incident — no location, partial failure', page('VEGAM Incident failure', demo() + body(
  pill('urgent', 'sos', 'Manual SOS · sent 14:40 IST'), h1('1 of 2 contacts reached', 28),
  card(f'<div style="display:flex;gap:12px;align-items:center"><div style="width:48px;height:48px;border-radius:14px;background:{T["sunk"]};display:grid;place-items:center">{I("location_off")}</div><div><div style="font-size:{px(17)};font-weight:600">Location unavailable</div><div style="font-size:{px(15)};color:{T["muted"]}">No fix since the trip began. Sent without one.</div></div></div>', pad=12),
  rec('Meena Raghavan', 'meena', 'accepted', '14:40'), rec('Arun Kumar', 'arun', 'failed', '14:41'),
  info('Arun did not get the alert. Try calling him directly.', 'error'),
  gap=12) + foot(btn('secondary', 'Call Arun (simulated)', 'call', '#', h=56, size=17), btn('secondary', 'Retry Arun', 'refresh', '#', h=56, size=17), btn('primary', "I'm safe — send a correction", 'health_and_safety', 'Correction.dc.html'))))

add('Incident.dc.html', 'Incident status', page('VEGAM Incident status', demo() + body(
  pill('urgent', 'emergency', 'Incident open · alert sent'), h1('1 of 2 contacts acknowledged', 28),
  para('Possible crash · no response to the check-in. Event at 14:31 IST.', size=16),
  mapcard('live', '10.7905, 78.7047', '14:31 · about 35 m'),
  rec('Meena Raghavan', 'meena', 'ack', '14:34'), rec('Arun Kumar', 'arun', 'delivered', '14:32'),
  info('Acknowledged means they saw the alert. VEGAM does not send an ambulance.'),
  gap=12) + foot(btn('secondary', 'Call Arun (simulated)', 'call', '#', h=56, size=17), btn('primary', "I'm safe — send a correction", 'health_and_safety', 'Correction.dc.html'))))

# ================= RECOVERY & CONTACT =================
add('Offline.dc.html', 'Recovery — offline, waiting', page('VEGAM Offline queued', demo() + body(
  illo('st_wait', 190), pill('reduced', 'cloud_off', 'No network'),
  h1('Waiting for network. No contact notified.', 26),
  para('Your alert is saved on this phone and will send when a signal returns. It expires at 14:41 IST if it cannot.', size=16),
  rec('Meena Raghavan', 'meena', 'queued', 'not sent'), rec('Arun Kumar', 'arun', 'queued', 'not sent'),
  gap=12) + foot(btn('secondary', 'Call Meena (simulated)', 'call', '#', h=56, size=17), btn('primary', "I'm safe — cancel before sending", 'block', 'Main.dc.html'))))

add('Expired.dc.html', 'Recovery — expired, never sent', page('VEGAM Expired', demo() + body(
  pill('neutral', 'timer_off', 'Expired at 14:41 IST'),
  h1('This alert was never sent', 28),
  para('The network came back after 10 minutes, so VEGAM did not send an old emergency message.', size=17),
  rec('Meena Raghavan', 'meena', 'expired', '14:41'), rec('Arun Kumar', 'arun', 'expired', '14:41'),
  info('If you still need help, start a new SOS — it will carry your current location.'),
  gap=14, pad='24px 16px 0') + foot(btn('urgent', 'Start a new SOS', 'sos', 'SosHold.dc.html'), btn('primary', "I'm fine — close", 'check', 'Main.dc.html'))))

add('Correction.dc.html', 'Recovery — correction sent', page('VEGAM Correction', demo() + body(
  pill('ok', 'health_and_safety', 'You marked yourself safe · 14:45'),
  h1('Correction sent to the same people', 28),
  para('“VEGAM demo — Update: Ravi marked themselves safe at 14:45 IST.” The original alert stays in the history.', size=16),
  rec('Meena Raghavan', 'meena', 'corr', '14:45'), rec('Arun Kumar', 'arun', 'corr', '14:46'),
  card(f'<div style="font-size:{px(16)};font-weight:600">History</div>' + ''.join(f'<div style="display:grid;grid-template-columns:56px 1fr;font-size:{px(15)};line-height:1.35"><span style="color:{T["muted"]};font-variant-numeric:tabular-nums">{t}</span><span>{e}</span></div>' for t, e in [('14:31', 'Possible crash · check-in shown'), ('14:31', 'No response after 20 s'), ('14:32', 'Alert delivered to 2'), ('14:34', 'Meena acknowledged'), ('14:45', 'Correction sent')]), gap=6, pad=14),
  gap=12) + foot(btn('primary', 'Close incident', 'check', 'Main.dc.html'))))

C = dict(T)
add('ContactInbox.dc.html', 'Contact view — Meena receives the alert', page('VEGAM Contact inbox', demo() + top('Alert from Ravi', None, f'<img src="{B("meena")}" alt="Viewing as Meena" style="width:36px;height:36px;border-radius:50%;margin-right:12px">') + body(
  pill('urgent', 'emergency', 'Possible crash · 14:31 IST'),
  h1('Ravi did not answer a safety check', 26),
  para('Their phone sensed a sudden stop and impact. They did not respond within 20 seconds.', size=16),
  mapcard('live', '10.7905, 78.7047', '14:31 · about 35 m', 190),
  btn('quiet', 'Open in maps (simulated)', 'map', '#', h=48, size=16),
  info('VEGAM has not called an ambulance. Try calling Ravi first.'),
  gap=12) + foot(btn('secondary', 'Call Ravi (simulated)', 'call', '#', h=56, size=17), btn('primary', 'Acknowledge — I saw this', 'visibility', 'ContactAcked.dc.html'), para('Ravi will see that you saw it. It does not promise help.', size=14, center=True), gap=10)))

add('ContactAcked.dc.html', 'Contact view — acknowledged', page('VEGAM Contact acknowledged', demo() + top('Alert from Ravi', None, f'<img src="{B("meena")}" alt="Viewing as Meena" style="width:36px;height:36px;border-radius:50%;margin-right:12px">') + body(
  illo('st_ack', 220), pill('ok', 'visibility', 'You acknowledged at 14:34'),
  h1('Ravi can now see you saw the alert', 26),
  para('Only your row changed on Ravi’s screen. Arun’s status is unchanged.', size=16),
  card(f'<div style="font-size:{px(16)};font-weight:600">Updates from Ravi</div>' + f'<div style="font-size:{px(15)};color:{T["muted"]}">None yet. You will see it here if Ravi marks themselves safe.</div>', gap=6, pad=14),
  gap=12) + foot(btn('secondary', 'Call Ravi (simulated)', 'call', '#', h=56, size=17), btn('quiet', "Back to Ravi's view", 'swap_horiz', 'Incident.dc.html', h=48, size=17), gap=6)))

# ================= SYSTEM & SETTINGS =================
def notif(icon, title, text, actions, accent):
    a = ''.join(f'<span style="font-size:{px(15)};font-weight:600;color:{T["teal"]};padding:10px 0;min-height:24px">{x}</span>' for x in actions)
    return f'<div style="background:{T["surface"]};border-radius:22px;padding:14px 16px;display:flex;flex-direction:column;gap:6px"><div style="display:flex;align-items:center;gap:8px;font-size:{px(13)};color:{T["muted"]}"><img src="{B("mark")}" alt="" style="width:18px;height:18px;border-radius:5px">VEGAM · Demo · No help will be sent</div><div style="display:flex;gap:8px;align-items:center">{I(icon,22,T[accent])}<b style="font-size:{px(17)}">{title}</b></div><div style="font-size:{px(15)};line-height:1.35">{text}</div><div style="display:flex;gap:24px">{a}</div></div>'
add('Notifications.dc.html', 'Lock screen notifications', page('VEGAM Notifications', f'<div style="flex:1;background:#14213d;display:flex;flex-direction:column;gap:12px;padding:56px 12px 24px;box-sizing:border-box"><div style="text-align:center;color:#f3efe8;font-size:64px;font-weight:300;font-variant-numeric:tabular-nums">14:31</div><div style="text-align:center;color:#b8c0cf;font-size:16px;margin-bottom:16px">Wednesday, 16 December</div>'
  + notif('car_crash', 'Possible crash. Are you safe?', 'Contacts will be alerted in 0:18.', ["I'M SAFE", 'I NEED HELP'], 'red')
  + notif('radar', 'Monitoring this trip', '18 min · location fix 4 s ago', ['END TRIP', 'SOS'], 'teal')
  + notif('cloud_off', 'Waiting for network', 'No contact notified yet.', ['CANCEL'], 'amber')
  + f'<p style="margin:8px 4px 0;color:#b8c0cf;font-size:14px;line-height:1.4">Precise coordinates are never shown on the lock screen.</p></div>'))

def setrow(icon, t, sub, right=''):
    return f'<div style="display:grid;grid-template-columns:40px 1fr auto;gap:10px;align-items:center;min-height:64px;padding:8px 4px;border-bottom:1px solid {T["line"]}">{I(icon,24,T["ink"])}<div><div style="font-size:{px(17)};font-weight:500">{t}</div><div style="font-size:{px(14)};color:{T["muted"]}">{sub}</div></div>{right}</div>'
tog = lambda on: f'<span role="switch" aria-checked="{"true" if on else "false"}" style="width:52px;height:32px;border-radius:999px;background:{T["teal"] if on else T["strong"]};position:relative;display:inline-block"><span style="position:absolute;top:4px;{"right" if on else "left"}:4px;width:24px;height:24px;border-radius:50%;background:#fff"></span></span>'
add('Settings.dc.html', 'Settings', page('VEGAM Settings', demo() + top('Settings', 'Main.dc.html') + body(
  setrow('group', 'Trusted contacts', '2 accepted · 1 pending', I('chevron_right')),
  setrow('translate', 'Language', 'English · தமிழ்', I('chevron_right')),
  setrow('volume_up', 'Spoken prompts', 'Check-in and road cues', tog(True)),
  setrow('timer', 'Check-in countdown', '20 seconds (demo)', I('chevron_right')),
  setrow('directions_car', 'Road cues (Prevent)', 'One cue per approach', tog(True)),
  setrow('delete', 'Delete my data', 'Trips, incidents and consent records', I('chevron_right')),
  setrow('science', 'Demo controls', 'Reset · replay events · network', I('chevron_right')),
  gap=0, pad='8px 16px 0')))

# ================= STRESS TESTS =================
import importlib
def home_like(w):
    return page('VEGAM Home 360', demo() + top() + body(
      card(f'<div style="display:flex;gap:12px;align-items:center"><div style="width:48px;height:48px;border-radius:14px;background:{T["tealt"]};color:{T["teali"]};display:grid;place-items:center;flex:none">{I("verified_user")}</div><div>{h1("Ready to watch over you", 22)}<p style="margin:2px 0 0;font-size:{px(15)};color:{T["muted"]}">Crash check and manual SOS are on.</p></div></div><div style="display:flex;flex-wrap:wrap;gap:8px">{pill("ok","vibration","Motion")}{pill("ok","my_location","Location")}{pill("ok","notifications_active","Alerts")}</div>'),
      rec('Meena Raghavan', 'meena', None, relation=f'{I("check_circle",18)}Mother · opted in'),
      rec('Arun Kumar', 'arun', None, relation=f'{I("check_circle",18)}Friend · opted in'),
      btn('primary', 'Start trip', 'play_arrow', 'Trip.dc.html'),
      gap=12, pad='8px 12px 0') + foot(btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html')), w=w, h=800)
add('Stress360.dc.html', 'Stress — Home at 360 dp', home_like(360))
h, s_ = trip('ok')
add('Stress360Trip.dc.html', 'Stress — Trip with map at 360 dp', page('VEGAM Trip 360', demo() + top('Trip in progress', None, f'<span style="font-size:{px(16)};color:{T["muted"]};padding-right:12px">18 min</span>') + body(
  h, s_, vmap.ahead(120, 250, over=vmap.chip('Next: school crossing · 280 m', 'plain')),
  gap=12, pad='8px 12px 0') + foot(btn('secondary', 'End trip', 'stop_circle', 'TripEnded.dc.html'), '<div style="height:20px"></div>', btn('urgent', 'SOS — hold or tap', 'sos', 'SosHold.dc.html'), gap=0), w=360, h=800))

gen.S = 2.0
add('Stress200.dc.html', 'Stress — Check-in at 200% text', page('VEGAM Check-in 200%', demo() + body(
  pill('urgent', 'car_crash', 'Impact detected'), h1('Possible crash. Are you safe?', 32),
  f'<div style="font-size:{px(56)};font-weight:500;font-variant-numeric:tabular-nums">0:18</div>', para('until Meena and Arun are alerted', size=15),
  gap=16, pad='20px 16px 0') + foot(btn('primary', "I'm safe", 'check_circle', 'Main.dc.html', h=96, size=22), '<div style="height:32px"></div>', btn('urgent', 'I need help', 'sos', 'Incident.dc.html', h=96, size=22), gap=0), h=1300))
gen.S = 1.0

gen.T = DARK; T = DARK
import gen as g2
add('StressDark.dc.html', 'Stress — Incident in dark mode', page('VEGAM Incident dark', demo() + body(
  pill('urgent', 'emergency', 'Incident open · alert sent'), h1('1 of 2 contacts acknowledged', 28),
  para('Possible crash · no response to the check-in. Event at 14:31 IST.', size=16),
  mapcard('live', '10.7905, 78.7047', '14:31 · about 35 m'),
  rec('Meena Raghavan', 'meena', 'ack', '14:34'), rec('Arun Kumar', 'arun', 'delivered', '14:32'),
  info('Acknowledged means they saw the alert. VEGAM does not send an ambulance.'),
  gap=12) + foot(btn('secondary', 'Call Arun (simulated)', 'call', '#', h=56, size=17), btn('primary', "I'm safe — send a correction", 'health_and_safety', 'Correction.dc.html'))))
gen.T = LIGHT; T = LIGHT

add('StressTamil.dc.html', 'Stress — Check-in in Tamil', page('VEGAM Check-in Tamil', demo('டெமோ · உதவி எதுவும் அனுப்பப்படாது') + body(
  pill('urgent', 'car_crash', 'திடீர் நிறுத்தமும் மோதலும் கண்டறியப்பட்டது'),
  h1('விபத்து நடந்திருக்கலாம். நீங்கள் பாதுகாப்பாக இருக்கிறீர்களா?', 28, True),
  f'<div style="font-size:56px;font-weight:500;font-variant-numeric:tabular-nums;text-align:center">0:18</div>',
  para('மீனா மற்றும் அருணுக்கு தகவல் அனுப்பப்படும் வரை', size=16, center=True),
  gap=14, pad='24px 16px 0') + foot(btn('primary', 'நான் பாதுகாப்பாக இருக்கிறேன்', 'check_circle', 'Main.dc.html', h=76, size=20),
  para('எச்சரிக்கை ரத்தாகும். எதுவும் அனுப்பப்படாது.', size=15, center=True), '<div style="height:24px"></div>',
  btn('urgent', 'எனக்கு உதவி தேவை', 'sos', 'Incident.dc.html', h=76, size=20), para('உங்கள் தொடர்புகளுக்கு இப்போதே தகவல் அனுப்பும்.', size=15, center=True), gap=6), lang='ta', tamil=True))

for n, (t, html) in FILES.items():
    open(f'{OUT}/{n}', 'w').write(html)
print(len(FILES), [n for n in FILES])
