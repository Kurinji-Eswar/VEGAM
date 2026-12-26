# VEGAM clickable prototype: one artboard, one shared incident, scenario controls outside the phone.
import sys, json, math
sys.path.insert(0, '/home/claude/vegam/canvas')
import gen, vmap
from gen import LIGHT as T, B
gen.T = T

HW = [[round(x, 1), round(y, 1)] for x, y in vmap.HW]
WORLD = ''.join(vmap.world_layers(None, travelled=None, dim_b=True))
WORLD_CUE = ''.join(vmap.world_layers('school', travelled=None, dim_b=True, gate=True))
K = dict(S_SCHOOL=vmap.S_SCHOOL, S_SCHOOLB=vmap.S_SCHOOLB, L=round(vmap.L, 1))
labels = []
for s, d, t in [(vmap.S_SCHOOL, -62, 'School'), (vmap.S_MARKET, 40, 'Market'), (vmap.S_SCHOOLB, 82, 'School (service rd)'), (vmap.S_SVC0 + 25, 24, 'Barrier')]:
    x, y = vmap.normal(s, d); labels.append({'x': round(x, 1), 'y': round(y + 34, 1), 't': t})

I = gen.I
def ico(n, size=24, extra=''):
    return f'<span class="i" aria-hidden="true" style="font-size:{size}px{extra}">{n}</span>'
DEMO = gen.demo()
def btn(kind, label, icon, handler, h=64, size=19, extra_style=''):
    st = {'primary': f'background:{T["teal"]};color:#fff', 'urgent': f'background:{T["red"]};color:#fff',
          'secondary': f'background:#fff;color:{T["ink"]};box-shadow:inset 0 0 0 2px {T["strong"]}', 'quiet': f'background:transparent;color:{T["teal"]}'}[kind]
    return f'<button onClick="{{{{{handler}}}}}" style="display:flex;align-items:center;justify-content:center;gap:8px;width:100%;min-height:{h}px;padding:8px 16px;border:0;border-radius:14px;{st};font-family:inherit;font-size:{size}px;font-weight:600;cursor:pointer;{extra_style}">{ico(icon) if icon else ""}{label}</button>'
def cbtn(label, handler, icon='', active=None):
    bg = f'{{{{{active}}}}}' if active else '#ffffff'
    return f'<button onClick="{{{{{handler}}}}}" style="display:inline-flex;align-items:center;gap:6px;min-height:44px;padding:6px 12px;border-radius:12px;border:1px solid {T["strong"]};background:{bg};color:{T["ink"]};font-family:inherit;font-size:15px;font-weight:600;cursor:pointer">{ico(icon,20) if icon else ""}{label}</button>'
pill = lambda bg, fg, icon, text: f'<span style="align-self:flex-start;display:inline-flex;align-items:center;gap:6px;min-height:32px;padding:4px 12px 4px 8px;border-radius:999px;background:{bg};color:{fg};font-size:15px;font-weight:600">{ico(icon,20)}{text}</span>'

def rec_rows():
    return ('<sc-for list="{{recs}}" as="r" hint-placeholder-count="2">'
            f'<div style="{{{{r.box}}}}"><img src="{{{{r.av}}}}" alt="" style="width:48px;height:48px;border-radius:50%;object-fit:cover"><div><div style="font-size:18px;line-height:1.3;font-weight:600">{{{{r.name}}}}</div>'
            f'<div style="{{{{r.lineStyle}}}}">{ico("{{r.icon}}",20)}<span>{{{{r.text}}}}<span style="color:{T["muted"]};font-weight:400">{{{{r.time}}}}</span></span></div></div></div></sc-for>')

# ---------------- maps (holes drive position) ----------------
TRIP_MAP = (f'<div style="position:relative;height:210px;border-radius:18px;overflow:hidden;border:1px solid {T["line"]}">'
  f'<svg viewBox="-190 -168 380 210" width="100%" height="210" preserveAspectRatio="xMidYMid slice" role="img" aria-label="{{{{mapAria}}}}" style="display:block">'
  f'<g transform="{{{{worldTf}}}}">'
  f'<sc-if value="{{{{cueOn}}}}" hint-placeholder-val="{{{{false}}}}">{WORLD_CUE}</sc-if><sc-if value="{{{{cueOff}}}}" hint-placeholder-val="{{{{true}}}}">{WORLD}</sc-if>'
  f'<path d="{{{{travelD}}}}" stroke="{T["teal"]}" stroke-width="8" fill="none" stroke-linecap="round" stroke-linejoin="round"></path>'
  f'<sc-for list="{{{{labels}}}}" as="l" hint-placeholder-count="4"><text x="{{{{l.x}}}}" y="{{{{l.y}}}}" transform="{{{{l.tf}}}}" font-family="Roboto,sans-serif" font-size="13" font-weight="500" fill="{T["muted"]}" text-anchor="middle">{{{{l.t}}}}</text></sc-for>'
  f'</g>'
  f'<circle r="15" fill="{T["teal"]}" opacity=".22"></circle><circle r="10" fill="{{{{dotFill}}}}" stroke="#ffffff" stroke-width="3"></circle><path d="M0 -21 L7 -12 L-7 -12 Z" fill="{{{{dotFill}}}}"></path>'
  f'</svg>{vmap.chip("{{nextChip}}", "plain")}{vmap.sbar(47)}'
  f'<span style="position:absolute;right:8px;bottom:6px;font-size:11px;color:{T["muted"]};background:#fff;opacity:.92;padding:1px 6px;border-radius:6px">Demo corridor · fictional</span></div>')

def inc_map(kind):
    pinsvg = vmap.pin(0, 0, kind, 17.5 if kind == 'live' else 30)
    ch = vmap.chip('{{fixChip}}', kind) + vmap.chip('{{coordChip}}', 'plain', 'right:8px;top:8px')
    return (f'<div style="position:relative;height:160px;border-radius:18px;overflow:hidden;border:1px solid {T["line"]}">'
      f'<svg viewBox="{{{{incVB}}}}" width="100%" height="160" preserveAspectRatio="xMidYMid slice" role="img" aria-label="{{{{incAria}}}}" style="display:block">{WORLD}'
      f'<path d="{{{{incTravelD}}}}" stroke="{T["teal"]}" stroke-width="8" fill="none" stroke-linecap="round"></path><g transform="{{{{pinTf}}}}">{pinsvg}</g></svg>'
      f'{ch}{vmap.sbar(56)}<span style="position:absolute;right:8px;bottom:6px;font-size:11px;color:{T["muted"]};background:#fff;opacity:.92;padding:1px 6px;border-radius:6px">Demo corridor · fictional</span></div>')

def screen(flag, inner):
    return f'<sc-if value="{{{{{flag}}}}}" hint-placeholder-val="{{{{false}}}}">{inner}</sc-if>'
COL = 'display:flex;flex-direction:column'
body = lambda inner, gap=12, pad='16px 16px 0': f'<div style="{COL};gap:{gap}px;padding:{pad}">{inner}</div>'
foot = lambda inner, gap=12: f'<div style="flex:1"></div><div style="{COL};gap:{gap}px;padding:0 16px 24px">{inner}</div>'
para = lambda t, size=16, c=None, extra='': f'<p style="margin:0;font-size:{size}px;line-height:1.4;color:{c or T["muted"]};{extra}">{t}</p>'
h1 = lambda t, size=28, extra='': f'<h1 style="margin:0;font-size:{size}px;line-height:1.2;font-weight:700;{extra}">{t}</h1>'

# HOME
HOME = screen('isHome', f'''<div style="{COL};flex:1">
<div style="display:flex;align-items:center;gap:12px;padding:16px 16px 8px"><img src="{B("mark")}" alt="" style="width:40px;height:40px;border-radius:10px"><div style="flex:1;font-size:22px;font-weight:700;letter-spacing:.5px">VEGAM</div></div>
{body(f"""
<sc-if value="{{{{incOpen}}}}" hint-placeholder-val="{{{{false}}}}"><button onClick="{{{{goIncident}}}}" style="display:flex;align-items:center;gap:10px;width:100%;min-height:56px;padding:10px 14px;border:0;border-radius:14px;background:{T['redt']};color:{T['redi']};font-family:inherit;font-size:17px;font-weight:700;text-align:left;cursor:pointer">{ico('emergency')}<span style="flex:1">Incident open · {{{{incHeadline}}}}</span>{ico('chevron_right')}</button></sc-if>
<section style="background:#fff;border:1px solid {T['line']};border-radius:22px;padding:16px;{COL};gap:10px">
<div style="display:flex;gap:12px;align-items:center"><div style="width:48px;height:48px;border-radius:14px;background:{T['tealt']};color:{T['teali']};display:grid;place-items:center">{ico('verified_user')}</div><div>{h1('Ready to watch over you',24)}<p style="margin:2px 0 0;font-size:16px;color:{T['muted']}">2 contacts will be told if you need help.</p></div></div></section>
<div style="{COL};gap:8px"><div style="font-size:20px;font-weight:600">Who gets alerts</div>
<div style="display:flex;gap:12px;align-items:center;padding:10px 12px;border-radius:14px;background:#fff;border:1px solid {T['line']}"><img src="{B('meena')}" alt="" style="width:44px;height:44px;border-radius:50%"><div><div style="font-size:17px;font-weight:600">Meena Raghavan</div><div style="font-size:15px;color:{T['teali']}">Mother · opted in</div></div></div>
<div style="display:flex;gap:12px;align-items:center;padding:10px 12px;border-radius:14px;background:#fff;border:1px solid {T['line']}"><img src="{B('arun')}" alt="" style="width:44px;height:44px;border-radius:50%"><div><div style="font-size:17px;font-weight:600">Arun Kumar</div><div style="font-size:15px;color:{T['teali']}">Friend · opted in</div></div></div></div>
{btn('primary','Start trip','play_arrow','startTrip')}""")}
{foot(btn('urgent','SOS — hold or tap','sos','goSos'))}</div>''')

# TRIP
TRIP = screen('isTrip', f'''<div style="{COL};flex:1">
<div style="display:flex;align-items:center;padding:12px 16px 0"><div style="flex:1;font-size:20px;font-weight:600">Trip in progress</div><span style="font-size:16px;color:{T['muted']};font-variant-numeric:tabular-nums">{{{{tripMins}}}}</span></div>
{body(f"""
<sc-if value="{{{{gpsOk}}}}" hint-placeholder-val="{{{{true}}}}">{pill(T['tealt'],T['teali'],'radar','Monitoring this trip')}</sc-if>
<sc-if value="{{{{gpsLost}}}}" hint-placeholder-val="{{{{false}}}}">{pill(T['ambert'],T['amberi'],'gps_off','Reduced monitoring · no GPS')}</sc-if>
<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
<div style="padding:10px 12px;border-radius:14px;background:#fff;border:1px solid {T['line']}"><div style="font-size:14px;color:{T['muted']}">Speed</div><div style="font-size:24px;font-weight:600;font-variant-numeric:tabular-nums">{{{{speedText}}}}</div></div>
<div style="padding:10px 12px;border-radius:14px;background:#fff;border:1px solid {T['line']}"><div style="font-size:14px;color:{T['muted']}">Location fix</div><div style="font-size:24px;font-weight:600;font-variant-numeric:tabular-nums">{{{{fixText}}}}</div></div></div>
<sc-if value="{{{{cueOn}}}}" hint-placeholder-val="{{{{false}}}}"><div role="alert" style="display:grid;grid-template-columns:64px 1fr;gap:12px;align-items:center;padding:12px;border-radius:22px;background:#fff;border:3px solid {T['amber']}"><img src="{B('school')}" alt="" style="width:64px;height:64px;border-radius:12px;background:{T['canvas']};object-fit:contain"><div><div style="font-size:21px;line-height:1.2;font-weight:700">School crossing ahead. Slow down.</div><div style="display:flex;align-items:center;gap:4px;margin-top:4px;font-size:15px;color:{T['muted']}">{ico('volume_up',20)}Spoken once</div></div></div></sc-if>
<sc-if value="{{{{gpsLost}}}}" hint-placeholder-val="{{{{false}}}}"><div style="display:flex;gap:10px;padding:12px 14px;border-radius:18px;background:{T['ambert']};color:{T['amberi']};font-size:15px;line-height:1.35">{ico('gps_off')}<span><b>No GPS signal.</b> Speed unknown. Losing GPS alone never sends an alert.</span></div></sc-if>
{TRIP_MAP}""", gap=10, pad='8px 16px 0')}
{foot(btn('secondary','End trip','stop_circle','endTrip') + '<div style="height:20px"></div>' + btn('urgent','SOS — hold or tap','sos','goSos'), gap=0)}</div>''')

# CHECK-IN (normal + interrupted)
CHECK = screen('isCheck', f'''<div style="{COL};flex:1">
{body(f"""
<sc-if value="{{{{checkNormal}}}}" hint-placeholder-val="{{{{true}}}}"><div style="{COL};align-items:center;gap:14px;text-align:center">
{pill(T['redt'],T['redi'],'car_crash','{{triggerText}}')}
{h1('Possible crash.<br>Are you safe?',32,'text-align:center')}
<div role="timer" aria-label="{{{{secsLeft}}}} seconds before your contacts are alerted" style="position:relative;width:190px;height:190px;display:grid;place-items:center">
<svg viewBox="0 0 200 200" width="190" height="190" aria-hidden="true" style="position:absolute;inset:0;transform:rotate(-90deg)"><circle cx="100" cy="100" r="88" fill="none" stroke="{T['sunk']}" stroke-width="14"></circle><circle cx="100" cy="100" r="88" fill="none" stroke="{T['red']}" stroke-width="14" stroke-linecap="round" stroke-dasharray="552.9" stroke-dashoffset="{{{{dashOff}}}}"></circle></svg>
<div><div style="font-size:56px;line-height:60px;font-weight:500;font-variant-numeric:tabular-nums">0:{{{{secsPad}}}}</div><div style="font-size:15px;color:{T['muted']}">until Meena and Arun<br>are alerted</div></div></div>
<div style="display:flex;align-items:center;gap:6px;font-size:15px;color:{T['muted']}">{ico('volume_up',20)}Spoken aloud · phone vibrating</div></div></sc-if>
<sc-if value="{{{{checkInterrupted}}}}" hint-placeholder-val="{{{{false}}}}"><div style="{COL};gap:14px;padding-top:12px">
{pill(T['ambert'],T['amberi'],'restart_alt','VEGAM restarted during a check-in')}
{h1('We lost track for a moment. Are you safe?',28)}
{para('The earlier countdown stopped with the restart. Nothing was sent. Same incident — no new alert was created.',17)}</div></sc-if>""", pad='20px 16px 0')}
{foot(btn('primary',"I'm safe",'check_circle','imSafe',72,22) + para('Cancels the alert. Nothing is sent.',15,extra='text-align:center') + '<div style="height:24px"></div>' + btn('urgent','I need help','sos','needHelp',72,22) + para('Alerts your contacts now, without waiting.',15,extra='text-align:center'), gap=6)}</div>''')

# SOS hold + confirm
SOS = screen('isSos', f'''<div style="{COL};flex:1">
<div style="display:flex;align-items:center;padding:8px 8px 0"><button onClick="{{{{goBack}}}}" aria-label="Back" style="width:48px;height:48px;border:0;background:transparent;color:{T['ink']};cursor:pointer">{ico('arrow_back')}</button><div style="font-size:20px;font-weight:600">Manual SOS</div></div>
{body(f"""{h1('Hold for 2 seconds to alert Meena and Arun',25,'text-align:center')}{para('Release early to cancel. Skips the crash check.',16,extra='text-align:center')}
<div style="position:relative;width:220px;height:220px;display:grid;place-items:center;align-self:center;margin-top:8px"><svg viewBox="0 0 220 220" width="220" height="220" aria-hidden="true" style="position:absolute;inset:0;transform:rotate(-90deg)"><circle cx="110" cy="110" r="100" fill="none" stroke="{T['redt']}" stroke-width="12"></circle><circle cx="110" cy="110" r="100" fill="none" stroke="{T['red']}" stroke-width="12" stroke-linecap="round" stroke-dasharray="628.3" stroke-dashoffset="{{{{holdOff}}}}"></circle></svg>
<button onPointerDown="{{{{holdStart}}}}" onPointerUp="{{{{holdEnd}}}}" onPointerLeave="{{{{holdEnd}}}}" aria-label="Hold for 2 seconds to send SOS" style="width:176px;height:176px;border-radius:999px;border:0;background:{T['red']};color:#fff;font-family:inherit;font-size:40px;font-weight:700;line-height:1;cursor:pointer;touch-action:none">SOS<span style="display:block;font-size:16px;font-weight:600;margin-top:6px">{{{{holdLabel}}}}</span></button></div>""", gap=10)}
{foot(btn('secondary',"Can't hold? Tap to send with a confirm step",'touch_app','goConfirm',64,17), gap=8)}</div>''')
CONFIRM = screen('isConfirm', f'''<div style="position:absolute;inset:36px 0 0;background:{T['scrim']};display:flex;align-items:flex-end;z-index:3"><div role="dialog" aria-modal="true" aria-label="Send an SOS now?" style="width:100%;background:#fff;border-radius:22px 22px 0 0;padding:20px 16px 28px;{COL};gap:12px;box-sizing:border-box">{DEMO}{h1('Send an SOS now?',26,'margin-top:6px')}{para('Meena and Arun get your last location and a way to acknowledge.',17)}<div style="height:8px"></div>{btn('urgent','Yes, send SOS','sos','confirmSos',72,21)}<div style="height:16px"></div>{btn('secondary','No, go back','close','goBack',56,17)}</div></div>''')

# INCIDENT (rider)
INC = screen('isIncident', f'''<div style="{COL};flex:1">
{body(f"""<div style="display:flex;justify-content:space-between;align-items:center">{pill('{{phaseBg}}','{{phaseFg}}','{{phaseIcon}}','{{phaseText}}')}<button onClick="{{{{goHome}}}}" aria-label="Home" style="width:48px;height:48px;border:0;background:transparent;color:{T['ink']};cursor:pointer">{ico('home')}</button></div>
{h1('{{incHeadline}}',26)}{para('{{incSub}}',16)}
<sc-if value="{{{{locLive}}}}" hint-placeholder-val="{{{{true}}}}">{inc_map('live')}</sc-if>
<sc-if value="{{{{locStale}}}}" hint-placeholder-val="{{{{false}}}}">{inc_map('stale')}</sc-if>
<sc-if value="{{{{locNone}}}}" hint-placeholder-val="{{{{false}}}}"><div style="display:flex;gap:12px;align-items:center;padding:14px;border-radius:18px;background:{T['sunk']};font-size:17px;font-weight:600">{ico('location_off')}Location unavailable — sent without one</div></sc-if>
{rec_rows()}
<p style="margin:0;display:flex;gap:8px;font-size:15px;line-height:1.35;color:{T['muted']}">{ico('info',20)}<span>Acknowledged means they saw it. VEGAM does not send an ambulance.</span></p>""", gap=10, pad='12px 16px 0')}
{foot(f"""<sc-if value="{{{{canRetry}}}}" hint-placeholder-val="{{{{false}}}}">{btn('secondary','Retry Arun','refresh','retryArun',52,17)}</sc-if>
<sc-if value="{{{{canCall}}}}" hint-placeholder-val="{{{{true}}}}">{btn('secondary','Call Meena (simulated)','call','simCall',52,17)}</sc-if>
<sc-if value="{{{{canCancel}}}}" hint-placeholder-val="{{{{false}}}}">{btn('primary',"I'm safe — cancel before sending",'block','imSafe',60,18)}</sc-if>
<sc-if value="{{{{canCorrect}}}}" hint-placeholder-val="{{{{true}}}}">{btn('primary',"I'm safe — send a correction",'health_and_safety','imSafe',60,18)}</sc-if>
<sc-if value="{{{{canNewSos}}}}" hint-placeholder-val="{{{{false}}}}">{btn('urgent','Start a new SOS','sos','goSos',60,18)}</sc-if>
<sc-if value="{{{{canClose}}}}" hint-placeholder-val="{{{{false}}}}">{btn('primary','Close incident','check','closeInc',60,18)}</sc-if>""", gap=10)}</div>''')

ENDED = screen('isEnded', f'''<div style="{COL};flex:1">{body(f"""<div style="{COL};gap:14px;padding-top:12px">{vmap.trip_map(240)}{pill(T['sunk'],T['ink'],'stop_circle','Trip ended at {{clockText}} IST')}{h1('Trip ended.',28)}{para('Location and motion collection have stopped. {{endedNote}}',17)}</div>""")}{foot(btn('primary','Back to home','home','goHome'))}</div>''')

# CONTACT view (Meena)
CONTACT = screen('isContact', f'''<div style="{COL};flex:1">
<div style="display:flex;align-items:center;gap:10px;padding:12px 16px 0"><img src="{B('meena')}" alt="" style="width:36px;height:36px;border-radius:50%"><div style="flex:1;font-size:18px;font-weight:600">Meena’s phone · alerts from Ravi</div></div>
<sc-if value="{{{{meenaHas}}}}" hint-placeholder-val="{{{{true}}}}">{body(f"""{pill(T['redt'],T['redi'],'emergency','{{contactPill}}')}{h1('{{contactHeadline}}',25)}{para('{{contactSub}}',16)}
<sc-if value="{{{{locLive}}}}" hint-placeholder-val="{{{{true}}}}">{inc_map('live')}</sc-if><sc-if value="{{{{locStale}}}}" hint-placeholder-val="{{{{false}}}}">{inc_map('stale')}</sc-if>
<sc-if value="{{{{locNone}}}}" hint-placeholder-val="{{{{false}}}}"><div style="display:flex;gap:12px;align-items:center;padding:14px;border-radius:18px;background:{T['sunk']};font-size:17px;font-weight:600">{ico('location_off')}Ravi's location is unavailable</div></sc-if>
<sc-if value="{{{{meenaAcked}}}}" hint-placeholder-val="{{{{false}}}}">{pill(T['tealt'],T['teali'],'visibility','You acknowledged at {{meenaAckTime}}')}</sc-if>
<p style="margin:0;display:flex;gap:8px;font-size:15px;line-height:1.35;color:{T['muted']}">{ico('info',20)}<span>VEGAM has not called an ambulance. Try calling Ravi first.</span></p>""", gap=10, pad='12px 16px 0')}
{foot(f"""{btn('secondary','Call Ravi (simulated)','call','simCall',52,17)}<sc-if value="{{{{meenaCanAck}}}}" hint-placeholder-val="{{{{true}}}}">{btn('primary','Acknowledge — I saw this','visibility','ack',64,19)}{para('Ravi will see that you saw it. It does not promise help.',14,extra='text-align:center')}</sc-if>""", gap=8)}</sc-if>
<sc-if value="{{{{meenaNone}}}}" hint-placeholder-val="{{{{false}}}}">{body(f"""<img src="{B('st_none')}" alt="" style="width:100%;height:200px;object-fit:cover;border-radius:22px">{h1('No alerts from Ravi',26)}{para('{{meenaNoneNote}}',17)}""", pad='16px 16px 0')}</sc-if></div>''')

PHONE = (f'<div style="width:390px;height:844px;flex:none;box-sizing:border-box;background:{T["canvas"]};color:{T["ink"]};font-family:Roboto,&#39;Noto Sans Tamil&#39;,system-ui,sans-serif;display:flex;flex-direction:column;overflow:hidden;position:relative;border-radius:28px;box-shadow:0 0 0 10px #14213d, 0 20px 40px rgba(20,33,61,.25)">'
         + DEMO + HOME + TRIP + CHECK + SOS + INC + ENDED + CONTACT + CONFIRM + '</div>')

# CONTROLS panel
def section(title, inner):
    return f'<section style="{COL};gap:10px"><h2 style="margin:0;font-size:14px;letter-spacing:.08em;text-transform:uppercase;color:{T["muted"]};font-weight:700">{title}</h2>{inner}</section>'
row = lambda *b: '<div style="display:flex;flex-wrap:wrap;gap:8px">' + ''.join(b) + '</div>'
PANEL = f'''<div style="flex:1;min-width:0;{COL};gap:22px;padding:8px 0 0">
<div style="display:flex;align-items:center;gap:14px"><img src="{B('lockup')}" alt="VEGAM" style="height:40px"><div style="{COL}"><div style="font-size:22px;font-weight:700">Prototype · scenario controls</div><div style="font-size:15px;color:{T['muted']}">Outside the app. Local simulation only — nothing is ever sent.</div></div></div>
<div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:10px">
<div style="padding:12px 14px;border-radius:16px;background:#fff;border:1px solid {T['line']}"><div style="font-size:13px;color:{T['muted']}">Clock (IST)</div><div style="font-size:26px;font-weight:600;font-variant-numeric:tabular-nums">{{{{clockFull}}}}</div></div>
<div style="padding:12px 14px;border-radius:16px;background:#fff;border:1px solid {T['line']}"><div style="font-size:13px;color:{T['muted']}">Network</div><div style="font-size:22px;font-weight:600;color:{{{{netColor}}}}">{{{{netText}}}}</div></div>
<div style="padding:12px 14px;border-radius:16px;background:#fff;border:1px solid {T['line']}"><div style="font-size:13px;color:{T['muted']}">Incident</div><div style="font-size:18px;font-weight:600">{{{{phaseShort}}}}</div></div></div>
{section('Run', row(cbtn('Reset','reset','restart_alt'), cbtn('{{netBtn}}','toggleNet','wifi'), cbtn('+10 s','adv10','fast_forward'), cbtn('+1 min','adv60','fast_forward'), cbtn('+10 min','adv600','fast_forward')))}
{section('View as', row(cbtn('Rider (Ravi)','viewRider','directions_bike','riderBg'), cbtn('Contact (Meena)','viewMeena','person','meenaBg')))}
{section('Replay synthetic events', row(cbtn('Moving impact','evCrash','car_crash'), cbtn('Stationary impact','evStationary','minor_crash'), cbtn('Hard braking, no impact','evBrake','speed'), cbtn('{{gpsBtn}}','evGps','gps_off'), cbtn('{{failBtn}}','evFail','error'), cbtn('App restart','evRestart','restart_alt')))}
<div style="display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1fr);gap:18px">
{section('Demo paths (from a clean reset)', f"""<ol style="margin:0;padding-left:20px;{COL};gap:8px;font-size:15px;line-height:1.4">
<li><b>Safe:</b> Start trip → wait for the crossing cue → Moving impact → I'm safe. No alert.</li>
<li><b>Offline:</b> Start trip → Go offline → Stationary impact → +10 s ×2 → Go online → View as Meena → Acknowledge.</li>
<li><b>Manual:</b> Arun delivery fails → SOS → Can't hold → Yes, send → +10 s → I'm safe — send a correction.</li>
<li><b>Degraded:</b> Start trip → GPS lost (no alert) → Go offline → SOS → +10 min (expires) → Go online. Nothing sent.</li></ol>""")}
{section('Event log', f"""<div style="{COL};gap:6px;max-height:320px;overflow:auto"><sc-for list="{{{{log}}}}" as="e" hint-placeholder-count="4"><div style="display:grid;grid-template-columns:64px 1fr;gap:8px;font-size:14px;line-height:1.35;padding:6px 8px;border-radius:10px;background:#fff;border:1px solid {T['line']}"><span style="color:{T['muted']};font-variant-numeric:tabular-nums">{{{{e.t}}}}</span><span>{{{{e.text}}}}</span></div></sc-for></div>""")}
</div></div>'''

JS = r'''
const HW = __HW__; const K = __K__; const LABELS = __LABELS__;
const CUM = [0]; for (let i = 1; i < HW.length; i++) CUM.push(CUM[i-1] + Math.hypot(HW[i][0]-HW[i-1][0], HW[i][1]-HW[i-1][1]));
const LJ = CUM[CUM.length - 1];
function at(s) { s = Math.max(0, Math.min(LJ - 0.01, s)); let i = 0; while (i < CUM.length - 2 && CUM[i+1] < s) i++;
  const f = (s - CUM[i]) / (CUM[i+1] - CUM[i]); const a = HW[i], b = HW[i+1];
  return { x: a[0] + (b[0]-a[0])*f, y: a[1] + (b[1]-a[1])*f, h: Math.atan2(b[0]-a[0], -(b[1]-a[1])) * 180 / Math.PI }; }
function pathTo(s0, s1) { const pts = []; for (let s = s0; s < s1; s += 6) { const p = at(s); pts.push(p.x.toFixed(1) + ' ' + p.y.toFixed(1)); } const e = at(s1); pts.push(e.x.toFixed(1) + ' ' + e.y.toFixed(1)); return 'M' + pts.join(' L'); }
const BASE = 14 * 3600 + 29 * 60 + 30;
const hm = (c) => { const t = BASE + c; return String(Math.floor(t/3600)%24).padStart(2,'0') + ':' + String(Math.floor(t/60)%60).padStart(2,'0'); };
const hms = (c) => hm(c) + ':' + String((BASE + c) % 60).padStart(2,'0');
const OPEN = ['checking','interrupted','queued','submitted'];
function init() { return { clock: 0, screen: 'home', view: 'rider', online: true, failArun: false, trip: null, inc: null, cue: null, cueDone: false, bDone: false, log: [{ t: hm(0), text: 'Reset. Demo · no help will be sent.' }], hold: 0, lastScreen: 'home', ended: null }; }
function log(s, text) { s.log = [{ t: hm(s.clock), text }].concat(s.log).slice(0, 40); }
function escalate(s, why) { const i = s.inc; i.phase = 'queued'; i.escAt = s.clock; i.expiresAt = s.clock + 600; i.rec = { meena: 'queued', arun: 'queued' };
  log(s, why); log(s, s.online ? 'Escalated: one alert per contact queued.' : 'Waiting for network. No contact notified.'); s.screen = 'incident'; }
function step(s) {
  s.clock += 1; const i = s.inc;
  const rescue = i && (i.phase === 'checking' || i.phase === 'interrupted');
  if (s.trip && !rescue && !s.trip.stopped) { s.trip.s = Math.min(LJ, s.trip.s + 5.8); if (s.trip.gps) s.trip.fixAt = s.clock; }
  if (s.trip && !s.cueDone && !rescue && s.trip.s >= K.S_SCHOOL - 150 && s.trip.s < K.S_SCHOOL - 30) { s.cue = { until: s.clock + 7 }; s.cueDone = true; log(s, 'Cue spoken once: “School crossing ahead. Slow down.”'); }
  if (s.trip && !s.bDone && s.trip.s >= K.S_SCHOOLB - 120) { s.bDone = true; log(s, 'School behind the barrier on the service road: not your road, no cue (A09).'); }
  if (s.cue && s.clock >= s.cue.until) s.cue = null;
  if (i && i.phase === 'checking' && s.clock >= i.deadline) escalate(s, 'No response after 20 s: unconfirmed incident, not a confirmed injury (A04).');
  if (i && i.phase === 'queued') {
    if (s.clock >= i.expiresAt) { i.phase = 'expired'; i.rec = { meena: 'expired', arun: 'expired' }; log(s, 'Expired after 10 min: will never send (A12).'); }
    else if (s.online) { i.phase = 'submitted'; i.subAt = s.clock; i.rec = { meena: 'accepted', arun: 'accepted' }; log(s, 'Accepted by service for Meena and Arun.'); }
  }
  if (i && i.phase === 'submitted' && i.subAt != null && s.clock >= i.subAt + 2) {
    if (i.rec.meena === 'accepted') { i.rec.meena = 'delivered'; log(s, 'Delivery confirmed: Meena.'); }
    if (i.rec.arun === 'accepted') { i.rec.arun = s.failArun ? 'failed' : 'delivered'; log(s, s.failArun ? 'Delivery failed: Arun (number unreachable).' : 'Delivery confirmed: Arun.'); }
  }
}
const RS = { none: ['', '', 'ink'], queued: ['cloud_off', 'Waiting for network', 'amberi'], accepted: ['cloud_done', 'Accepted by service', 'ink'], delivered: ['mark_email_read', 'Delivery confirmed · not yet seen', 'ink'],
  ack: ['visibility', 'Acknowledged — saw your alert', 'teali'], failed: ['error', 'Delivery failed — number unreachable', 'redi'], expired: ['timer_off', 'Expired — never sent', 'amberi'],
  cancelled: ['block', 'Cancelled — never sent', 'muted'], corr: ['restart_alt', 'Correction delivered: you are safe', 'teali'] };
const C = __C__;
class Component extends DCLogic {
  constructor(props) { super(props); this.state = init(); }
  componentDidMount() { this.timer = setInterval(() => this.mut(s => step(s)), 1000); }
  componentWillUnmount() { clearInterval(this.timer); clearInterval(this.holdTimer); }
  mut(fn) { this.setState(prev => { const s = JSON.parse(JSON.stringify(prev)); fn(s); return s; }); }
  newInc(s, trigger) {
    const live = s.trip && s.trip.gps; const loc = live ? 'live' : (s.trip ? 'stale' : 'none');
    const p = s.trip ? at(s.trip.s) : null; const fp = s.trip ? at(Math.max(0, s.trip.s - (s.clock - s.trip.fixAt) * 5.8)) : null;
    s.inc = { trigger, t0: s.clock, phase: 'checking', deadline: s.clock + 20, loc, fixAt: s.trip ? s.trip.fixAt : null, pos: live ? p : fp, travelS: s.trip ? s.trip.s : 0, rec: { meena: 'none', arun: 'none' }, ackAt: null };
    if (s.cue) { s.cue = null; log(s, 'Rescue started: Prevent audio stopped immediately (A10).'); }
  }
  renderVals() {
    const s = this.state, i = s.inc, t = s.trip, on = (x) => s.view === 'rider' && s.screen === x;
    const open = i && OPEN.indexOf(i.phase) >= 0;
    const pos = t ? at(t.s) : at(40);
    const secs = i && i.phase === 'checking' ? Math.max(0, i.deadline - s.clock) : 20;
    const acks = i ? ['meena','arun'].filter(k => i.rec[k] === 'ack').length : 0;
    const failed = i && i.rec.arun === 'failed';
    let head = '', sub = '', ph = ['', '', 'emergency', ''];
    if (i) {
      const trig = i.trigger === 'manual' ? 'Manual SOS' : (i.trigger === 'stationary' ? 'Impact while stopped' : 'Possible crash');
      sub = trig + ' · event at ' + hm(i.t0) + ' IST.';
      if (i.phase === 'checking' || i.phase === 'interrupted') { head = 'Checking on you'; ph = [C.redt, C.redi, 'car_crash', 'Check-in open']; }
      if (i.phase === 'queued') { head = s.online ? 'Sending to 2 contacts' : 'Waiting for network. No contact notified.'; ph = [C.ambert, C.amberi, 'cloud_off', 'Saved on this phone']; sub += ' Expires at ' + hm(i.expiresAt) + ' IST if it cannot send.'; }
      if (i.phase === 'submitted') { head = failed ? (2 - 1) + ' of 2 contacts reached' : acks + ' of 2 contacts acknowledged'; ph = [C.redt, C.redi, 'emergency', 'Incident open · alert sent']; }
      if (i.phase === 'expired') { head = 'This alert was never sent'; ph = [C.sunk, C.ink, 'timer_off', 'Expired at ' + hm(i.expiresAt)]; sub = 'It could not send within 10 minutes, so VEGAM will not send an old emergency message.'; }
      if (i.phase === 'cancelled') { head = 'Cancelled — nothing was sent'; ph = [C.tealt, C.teali, 'check_circle', 'You are safe']; }
      if (i.phase === 'corrected') { head = 'Correction sent to the same people'; ph = [C.tealt, C.teali, 'health_and_safety', 'You marked yourself safe']; sub = 'The original alert stays in the history.'; }
    }
    const recs = i ? [['meena', 'Meena Raghavan', '__AVM__'], ['arun', 'Arun Kumar', '__AVA__']].map(([k, n, av]) => {
      const st = i.rec[k]; const r = RS[st]; const bd = st === 'ack' ? '2px solid ' + C.teal : (st === 'failed' ? '2px solid ' + C.red : '1px solid ' + C.line);
      return { name: n, av, icon: r[0] || 'schedule', text: st === 'none' ? 'Not alerted — check-in still open' : r[1], time: '', box: 'display:grid;grid-template-columns:48px 1fr;gap:12px;align-items:center;padding:10px 12px;border-radius:14px;background:#fff;border:' + bd, lineStyle: 'display:inline-flex;align-items:flex-start;gap:4px;font-size:15px;line-height:1.35;font-weight:500;color:' + C[r[2]] }; }) : [];
    const ip = i && i.pos ? i.pos : pos;
    const fixAge = i && i.fixAt != null ? i.t0 - i.fixAt : 0;
    const meenaHas = !!(i && ['delivered','ack','corr'].indexOf(i.rec.meena) >= 0);
    const hdg = pos.h;
    return {
      isHome: on('home'), isTrip: on('trip'), isCheck: on('check'), isSos: on('sos') || on('confirm'), isConfirm: on('confirm'), isIncident: on('incident'), isEnded: on('ended'), isContact: s.view === 'meena',
      incOpen: !!open, incHeadline: head, incSub: sub, phaseBg: ph[0], phaseFg: ph[1], phaseIcon: ph[2], phaseText: ph[3],
      tripMins: t ? Math.floor((s.clock - t.start) / 60) + ' min' : '', gpsOk: !!(t && t.gps), gpsLost: !!(t && !t.gps),
      speedText: t ? (t.gps ? (t.stopped ? '0 km/h' : '42 km/h') : 'Unknown') : '', fixText: t ? (t.gps ? 'Now' : (s.clock - t.fixAt) + ' s old') : '',
      cueOn: !!s.cue, cueOff: !s.cue, worldTf: 'rotate(' + (-hdg).toFixed(1) + ') translate(' + (-pos.x).toFixed(1) + ' ' + (-pos.y).toFixed(1) + ')',
      travelD: t ? pathTo(Math.max(0, t.s - 220), t.s) : 'M0 0', dotFill: t && !t.gps ? C.amber : C.teal,
      labels: LABELS.map(l => ({ x: l.x, y: l.y, t: l.t, tf: 'rotate(' + hdg.toFixed(1) + ' ' + l.x + ' ' + l.y + ')' })),
      nextChip: t ? (t.s < K.S_SCHOOL ? 'Next: school crossing · ' + Math.round((K.S_SCHOOL - t.s) * 2) + ' m' : 'No hazards ahead') : '', mapAria: 'Map: road ahead, your position, next hazard',
      checkNormal: !!(i && i.phase === 'checking'), checkInterrupted: !!(i && i.phase === 'interrupted'), secsLeft: secs, secsPad: String(secs).padStart(2, '0'), dashOff: (552.9 * (1 - secs / 20)).toFixed(1),
      triggerText: i && i.trigger === 'stationary' ? 'Impact while stopped' : 'Sudden stop and impact detected',
      holdOff: (628.3 * (1 - s.hold)).toFixed(1), holdLabel: s.hold > 0 ? 'Keep holding' : 'Hold 2 s',
      locLive: !!(i && i.loc === 'live'), locStale: !!(i && i.loc === 'stale'), locNone: !!(i && i.loc === 'none'),
      incVB: (ip.x - 160).toFixed(0) + ' ' + (ip.y - 82).toFixed(0) + ' 320 143', pinTf: 'translate(' + ip.x.toFixed(1) + ' ' + ip.y.toFixed(1) + ')',
      incTravelD: i && i.travelS ? pathTo(0, i.travelS) : 'M0 0', incAria: i && i.loc === 'stale' ? 'Map: last known location, ' + fixAge + ' seconds before the event' : 'Map: last location at the event',
      fixChip: i ? (i.loc === 'stale' ? hm(i.fixAt) + ' · ' + Math.max(1, Math.round(fixAge / 60)) + ' min old' : hm(i.t0) + ' · about 35 m') : '', coordChip: (10.7905 + (ip.y - 300) * -0.00002).toFixed(4) + ', ' + (78.7047 + (ip.x - 300) * 0.00002).toFixed(4),
      recs, canRetry: !!failed && i.phase === 'submitted', canCall: !!(i && OPEN.indexOf(i.phase) >= 0),
      canCancel: !!(i && i.phase === 'queued'), canCorrect: !!(i && i.phase === 'submitted'), canNewSos: !!(i && i.phase === 'expired'), canClose: !!(i && (i.phase === 'cancelled' || i.phase === 'corrected')),
      clockText: hm(s.clock), endedNote: s.ended || 'Nothing was sent to anyone.',
      meenaHas, meenaNone: !meenaHas, meenaCanAck: !!(i && i.rec.meena === 'delivered'), meenaAcked: !!(i && i.rec.meena === 'ack'), meenaAckTime: i && i.ackAt != null ? hm(i.ackAt) : '',
      contactPill: i ? (i.trigger === 'manual' ? 'SOS from Ravi · ' : 'Possible crash · ') + hm(i.t0) + ' IST' : '', contactHeadline: i && i.trigger === 'manual' ? 'Ravi sent an SOS' : 'Ravi did not answer a safety check',
      contactSub: i && i.rec.meena === 'corr' ? 'Update: Ravi marked themselves safe.' : (i && i.trigger === 'manual' ? 'Ravi asked for help from the app.' : 'Their phone sensed a sudden stop and impact. No response within 20 seconds.'),
      meenaNoneNote: i && (i.phase === 'queued' || i.phase === 'checking') ? 'Nothing has reached Meena yet. Ravi’s phone has not sent anything.' : (i && (i.phase === 'expired' || i.phase === 'cancelled') ? 'Nothing was ever sent to Meena.' : 'You will see an alert here only if Ravi needs help.'),
      clockFull: hms(s.clock), netText: s.online ? 'Online' : 'Offline', netColor: s.online ? C.teali : C.amberi, netBtn: s.online ? 'Go offline' : 'Go online',
      phaseShort: i ? i.phase : 'None', gpsBtn: t && !t.gps ? 'GPS back' : 'GPS lost', failBtn: s.failArun ? 'Arun delivery: fails' : 'Arun delivery: OK',
      riderBg: s.view === 'rider' ? C.tealt : '#ffffff', meenaBg: s.view === 'meena' ? C.tealt : '#ffffff', log: s.log,
      reset: () => this.setState(init()),
      toggleNet: () => this.mut(s => { s.online = !s.online; log(s, s.online ? 'Network back.' : 'Network lost.'); }),
      adv10: () => this.mut(s => { for (let k = 0; k < 10; k++) step(s); }), adv60: () => this.mut(s => { for (let k = 0; k < 60; k++) step(s); }), adv600: () => this.mut(s => { for (let k = 0; k < 600; k++) step(s); }),
      viewRider: () => this.mut(s => { s.view = 'rider'; }), viewMeena: () => this.mut(s => { s.view = 'meena'; }),
      startTrip: () => this.mut(s => { s.trip = { s: 40, gps: true, start: s.clock, fixAt: s.clock, stopped: false }; s.cueDone = false; s.bDone = false; s.screen = 'trip'; log(s, 'Trip started by you: sensors on.'); }),
      endTrip: () => this.mut(s => { s.trip = null; s.cue = null; const open = s.inc && OPEN.indexOf(s.inc.phase) >= 0; s.ended = open ? 'The open incident stays visible until you handle it.' : 'Nothing was sent to anyone.'; s.screen = 'ended'; log(s, 'Trip ended: location and motion collection stopped (A13).'); }),
      goHome: () => this.mut(s => { s.screen = 'home'; }), goIncident: () => this.mut(s => { s.screen = 'incident'; }),
      goSos: () => this.mut(s => { s.lastScreen = s.screen; s.screen = 'sos'; s.hold = 0; }),
      goConfirm: () => this.mut(s => { s.screen = 'confirm'; }), goBack: () => this.mut(s => { s.screen = s.lastScreen || 'home'; s.hold = 0; }),
      confirmSos: () => this.mut(s => this.manual(s, 'Tap-and-confirm')),
      holdStart: () => { clearInterval(this.holdTimer); const t0 = Date.now(); this.holdTimer = setInterval(() => { const p = Math.min(1, (Date.now() - t0) / 2000); if (p >= 1) { clearInterval(this.holdTimer); this.holdTimer = null; this.mut(s => { s.hold = 0; this.manual(s, 'Held 2 s'); }); } else this.mut(s => { s.hold = p; }); }, 100); },
      holdEnd: () => { if (this.holdTimer) { clearInterval(this.holdTimer); this.holdTimer = null; this.mut(s => { if (s.hold > 0) log(s, 'Released early: SOS cancelled.'); s.hold = 0; }); } },
      imSafe: () => this.mut(s => { const i = s.inc; if (!i) return;
        if (i.phase === 'checking' || i.phase === 'interrupted') { i.phase = 'cancelled'; log(s, 'I\'m safe: countdown closed, 0 messages queued (A03).'); s.screen = s.trip ? 'trip' : 'home'; }
        else if (i.phase === 'queued') { i.phase = 'cancelled'; i.rec = { meena: 'cancelled', arun: 'cancelled' }; log(s, 'Cancelled before sending: no later send (A06).'); }
        else if (i.phase === 'submitted') { i.phase = 'corrected'; ['meena','arun'].forEach(k => { if (i.rec[k] !== 'failed') i.rec[k] = 'corr'; }); log(s, 'Correction sent to the same people; original stays auditable (A11).'); } }),
      needHelp: () => this.mut(s => { if (s.inc) escalate(s, 'I need help: sent without waiting.'); }),
      ack: () => this.mut(s => { const i = s.inc; if (!i) return; if (i.rec.meena === 'delivered') { i.rec.meena = 'ack'; i.ackAt = s.clock; log(s, 'Meena acknowledged: only her row changes.'); } }),
      retryArun: () => this.mut(s => { const i = s.inc; if (i && i.rec.arun === 'failed') { s.failArun = false; i.rec.arun = 'accepted'; i.subAt = s.clock; log(s, 'Retrying Arun with the same alert (no duplicate).'); } }),
      simCall: () => this.mut(s => log(s, 'Simulated call — no dialler opened.')),
      closeInc: () => this.mut(s => { log(s, 'Incident closed.'); s.inc = null; s.screen = s.trip ? 'trip' : 'home'; }),
      evCrash: () => this.mut(s => this.impact(s, 'moving')), evStationary: () => this.mut(s => this.impact(s, 'stationary')),
      evBrake: () => this.mut(s => log(s, s.trip ? 'Hard braking, no impact: evidence reviewed, no alert (A01).' : 'Monitoring is off: start a trip first.')),
      evGps: () => this.mut(s => { if (!s.trip) { log(s, 'Start a trip first.'); return; } s.trip.gps = !s.trip.gps; log(s, s.trip.gps ? 'GPS back.' : 'GPS lost: speed unknown, reduced monitoring, no alert (A02).'); }),
      evFail: () => this.mut(s => { s.failArun = !s.failArun; log(s, s.failArun ? 'Next delivery to Arun will fail.' : 'Deliveries to Arun will succeed.'); }),
      evRestart: () => this.mut(s => { const i = s.inc; if (i && i.phase === 'checking') { i.phase = 'interrupted'; s.screen = 'check'; log(s, 'App restarted mid check-in: same incident restored, interrupted (A08).'); } else log(s, 'App restarted: state restored, nothing re-sent.'); }),
    };
  }
  impact(s, kind) {
    if (!s.trip) { log(s, 'Monitoring is off: start a trip first.'); return; }
    if (s.inc && OPEN.indexOf(s.inc.phase) >= 0) { log(s, 'Second impact grouped into the open incident; countdown not restarted.'); return; }
    if (kind === 'stationary') s.trip.stopped = true;
    this.newInc(s, kind === 'stationary' ? 'stationary' : 'crash'); s.screen = 'check'; s.view = 'rider';
    log(s, kind === 'stationary' ? 'Replay: struck while stopped. Check-in shown.' : 'Replay: impact + speed loss + changed motion. Check-in shown.');
  }
  manual(s, how) {
    if (s.inc && OPEN.indexOf(s.inc.phase) >= 0) { log(s, 'SOS grouped into the open incident.'); s.screen = 'incident'; return; }
    this.newInc(s, 'manual'); log(s, how + ': manual SOS bypasses the crash timer.' + (s.inc.loc === 'none' ? ' Location unavailable (A05).' : ''));
    escalate(s, 'Manual SOS escalated.');
  }
}
'''
JS = JS.replace('__HW__', json.dumps(HW)).replace('__K__', json.dumps(K)).replace('__LABELS__', json.dumps(labels)).replace('__C__', json.dumps(T)).replace('__AVM__', B('meena')).replace('__AVA__', B('arun'))

W, H = 1320, 920
html = f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>VEGAM clickable prototype</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;600;700&amp;family=Material+Symbols+Rounded:opsz,wght,FILL@24,500,1&amp;display=block">
<style>
body{{margin:0}}
.i{{font-family:"Material Symbols Rounded";line-height:1;font-weight:500;font-variation-settings:"FILL" 1;flex:none}}
button:focus-visible{{outline:3px solid #14213d;outline-offset:3px}}
</style>
</helmet>
<div style="width:{W}px;height:{H}px;box-sizing:border-box;padding:38px 40px;background:#efe9de;color:{T['ink']};font-family:Roboto,system-ui,sans-serif;display:flex;gap:48px;align-items:flex-start">
{PHONE}
{PANEL}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":{W},"height":{H}}}}}'>
{JS}
</script>
</body>
</html>
'''
open('/home/claude/vegam/canvas/project/Prototype.dc.html', 'w').write(html)
print(len(html))
