# VEGAM canvas generator: every remaining artboard from shared parts, so they stay consistent.
import json, os
OUT = '/home/claude/vegam/canvas/project'
A = {  # canvas uploads
 'mark': '7f2638b4b91a6f077b22509264587bbc', 'lockup': '1a5e9f87540e04cddcfaac6acf20a02a',
 'meena': 'fb27fb63d13096ac97c6cca37fa8a6f6', 'arun': 'f0e122b268b2ada13c33f7877bb8ccdf', 'kavya': '88d5271bdbac6a6bfac7610fd47f3b29',
 'school': '088f62f71eccb8de97ca5120b8747340', 'barrier': '9c3c6cc39434887cb197492873a8c946',
 'ob_welcome': 'a633f1a48281f575222c5a0f9aea7efd', 'ob_motion': 'cd7bf589d6efd38d63fc29319d95641a', 'ob_location': '79dfc327af9833d8782bda3dc70f02b9',
 'ob_notifications': 'bee33d3183fd1ac11d9f16331ea0f7bb', 'ob_sharing': '411aabe08181c5c9a98bf85b55240fea',
 'st_wait': 'db653b5025bd74a451f49d3d1db2403d', 'st_ack': '9b67b9119f1f6bcd7e3122934be7fe74', 'st_safe': 'e3330fee955d36777084c64583e29829',
 'st_none': '2f6c6fe200a91b31d8173c9cbf8460ba'}
B = lambda k: '/_blob/' + A[k]
LIGHT = dict(canvas='#faf7f2', surface='#ffffff', sunk='#f1ece3', ink='#14213d', muted='#4a5568', line='#d9d2c5', strong='#8a8170',
  teal='#0f766e', onteal='#ffffff', tealt='#d7eeea', teali='#0b4f49', amber='#b45309', onamber='#ffffff', ambert='#fcebd3', amberi='#7a3a00',
  red='#b91c1c', onred='#ffffff', redt='#fbe0de', redi='#7f1212', scrim='rgba(20,33,61,0.56)')
DARK = dict(canvas='#0e1626', surface='#16213a', sunk='#1e2b47', ink='#f3efe8', muted='#b8c0cf', line='#33415f', strong='#6b7a99',
  teal='#2bb3a3', onteal='#04211e', tealt='#123d3a', teali='#8be0d4', amber='#f59e0b', onamber='#2a1600', ambert='#3a2a0c', amberi='#fcd38a',
  red='#f87171', onred='#2b0606', redt='#3d1414', redi='#fecaca', scrim='rgba(0,0,0,0.64)')
T = LIGHT
FONT = 'Roboto,&#39;Noto Sans Tamil&#39;,system-ui,sans-serif'
S = 1.0  # text scale (200% board)

def px(n): return f'{round(n * S)}px'
def I(name, size=24, color=None):
    c = f';color:{color}' if color else ''
    return f'<span class="i" aria-hidden="true" style="font-size:{px(size)}{c}">{name}</span>'

def page(title, body, w=390, h=844, lang='en', tamil=False, props='{}'):
    fonts = 'family=Roboto:wght@400;500;600;700' + ('&amp;family=Noto+Sans+Tamil:wght@400;600;700' if tamil else '') + '&amp;family=Material+Symbols+Rounded:opsz,wght,FILL@24,500,1&amp;display=block'
    p = json.loads(props); p['$preview'] = {'width': w, 'height': h}
    return f'''<!doctype html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?{fonts}">
<style>
body{{margin:0}}
.i{{font-family:"Material Symbols Rounded";line-height:1;font-weight:500;font-variation-settings:"FILL" 1;flex:none}}
a{{color:{T['teal']}}}a:hover{{color:{T['teali']}}}
</style>
</helmet>
<div style="width:{w}px;height:{h}px;box-sizing:border-box;background:{T['canvas']};color:{T['ink']};font-family:{FONT};display:flex;flex-direction:column;overflow:hidden;position:relative">
{body}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{json.dumps(p)}'>
class Component extends DCLogic {{
renderVals() {{ return {{}}; }}
}}
</script>
</body>
</html>
'''

def demo(text='Demo · No help will be sent'):
    return f'<div role="note" style="display:flex;align-items:center;gap:8px;min-height:36px;padding:6px 16px;background:{T["ambert"]};color:{T["amberi"]};font-size:{px(15)};font-weight:600">{I("science", 20)}{text}</div>'

def top(title=None, back=None, right=''):
    if title is None:
        return f'<div style="display:flex;align-items:center;gap:12px;padding:16px 16px 8px"><img src="{B("mark")}" alt="" style="width:40px;height:40px;border-radius:10px"><div style="flex:1;font-size:{px(22)};font-weight:700;letter-spacing:.5px">VEGAM</div>{right}</div>'
    b = f'<a href="{back}" aria-label="Back" style="width:48px;height:48px;display:grid;place-items:center;color:{T["ink"]};text-decoration:none">{I("arrow_back")}</a>' if back else ''
    return f'<div style="display:flex;align-items:center;gap:4px;padding:8px 8px 0">{b}<div style="flex:1;font-size:{px(20)};font-weight:600;padding-left:{"0" if back else "8px"}">{title}</div>{right}</div>'

def h1(t, size=28, center=False):
    return f'<h1 style="margin:0;font-size:{px(size)};line-height:1.2;font-weight:700{";text-align:center" if center else ""}">{t}</h1>'
def para(t, color=None, size=17, center=False, mt=0):
    return f'<p style="margin:{mt}px 0 0;font-size:{px(size)};line-height:1.4;color:{color or T["muted"]}{";text-align:center" if center else ""}">{t}</p>'
def pill(kind, icon, text):
    bg, fg = {'ok': (T['tealt'], T['teali']), 'reduced': (T['ambert'], T['amberi']), 'urgent': (T['redt'], T['redi']), 'neutral': (T['sunk'], T['ink'])}[kind]
    return f'<span style="align-self:flex-start;display:inline-flex;align-items:center;gap:6px;min-height:32px;padding:4px 12px 4px 8px;border-radius:999px;background:{bg};color:{fg};font-size:{px(15)};font-weight:600">{I(icon, 20)}{text}</span>'
def btn(kind, label, icon=None, href='#', h=64, size=19):
    st = {'primary': f'background:{T["teal"]};color:{T["onteal"]}', 'urgent': f'background:{T["red"]};color:{T["onred"]}',
          'secondary': f'background:{T["surface"]};color:{T["ink"]};box-shadow:inset 0 0 0 2px {T["strong"]}',
          'quiet': f'background:transparent;color:{T["teal"]}'}[kind]
    ic = I(icon) if icon else ''
    return f'<a href="{href}" style="display:flex;align-items:center;justify-content:center;gap:8px;min-height:{h}px;padding:8px 16px;box-sizing:border-box;border-radius:14px;{st};font-size:{px(size)};font-weight:600;text-decoration:none;text-align:center">{ic}{label}</a>'
def card(inner, border=None, pad=16, bg=None, gap=12):
    return f'<section style="background:{bg or T["surface"]};border:{border or "1px solid " + T["line"]};border-radius:22px;padding:{pad}px;display:flex;flex-direction:column;gap:{gap}px">{inner}</section>'
REC = {'queued': ('cloud_off', 'Waiting for network', 'amberi', None), 'accepted': ('cloud_done', 'Accepted by service', 'ink', None),
       'delivered': ('mark_email_read', 'Delivery confirmed · not yet seen', 'ink', None), 'ack': ('visibility', 'Acknowledged — saw your alert', 'teali', 'teal'),
       'failed': ('error', 'Delivery failed — number unreachable', 'redi', 'red'), 'expired': ('timer_off', 'Expired — never sent', 'amberi', None),
       'cancelled': ('block', 'Cancelled — never sent', 'muted', None), 'corr': ('restart_alt', 'Correction delivered: you are safe', 'teali', None)}
def rec(name, av, state, time='', relation=None):
    ic, txt, col, bd = REC.get(state, ('', '', 'teali', None))
    border = f'2px solid {T[bd]}' if bd else f'1px solid {T["line"]}'
    sub = relation or (f'<span style="display:inline-flex;align-items:flex-start;gap:4px">{I(ic, 20)}<span>{txt}' + (f'<span style="color:{T["muted"]};font-weight:400"> · {time}</span>' if time else '') + '</span></span>')
    return f'<div style="display:grid;grid-template-columns:48px 1fr;gap:12px;align-items:center;padding:12px;border-radius:14px;background:{T["surface"]};border:{border}"><img src="{B(av)}" alt="" style="width:48px;height:48px;border-radius:50%;object-fit:cover"><div><div style="font-size:{px(18)};line-height:1.3;font-weight:600">{name}</div><div style="display:flex;flex-wrap:wrap;align-items:center;gap:4px 6px;font-size:{px(15)};line-height:1.35;color:{T[col]};font-weight:500">{sub}</div></div></div>'
def fresh(kind, text):
    bg, fg, ic = {'live': (T['tealt'], T['teali'], 'my_location'), 'stale': (T['ambert'], T['amberi'], 'history'), 'none': (T['sunk'], T['ink'], 'location_off')}[kind]
    return f'<span style="align-self:flex-start;display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:2px 8px;border-radius:8px;background:{bg};color:{fg};font-size:{px(14)};font-weight:500">{I(ic, 18)}{text}</span>'
def route(w=88, h=72, mark='red', hazard=False):
    m = f'<circle cx="50" cy="28" r="9" fill="{T[mark]}"></circle><circle cx="50" cy="28" r="3.5" fill="#ffffff"></circle>'
    if hazard:
        m = f'<circle cx="28" cy="50" r="7" fill="{T["teal"]}"></circle><path d="M58 14 l9 15 h-18 z" fill="{T["amber"]}"></path>'
    return f'<svg viewBox="0 0 88 72" width="{w}" height="{h}" role="img" aria-label="Route line" style="background:{T["sunk"]};border-radius:14px;flex:none"><path d="M6 62 C 26 56, 30 30, 50 28 S 76 14, 84 8" fill="none" stroke="{T["ink"]}" stroke-width="4" stroke-linecap="round"></path>{m}</svg>'
def loc(coords, chip):
    return card(f'<div style="display:grid;grid-template-columns:88px 1fr;gap:12px;align-items:center">{route()}<div style="display:flex;flex-direction:column;gap:6px"><div style="font-size:{px(16)};font-weight:600;font-variant-numeric:tabular-nums">{coords}</div>{chip}</div></div>', pad=12)
def info(t, icon='info'):
    return f'<p style="margin:0;display:flex;gap:8px;font-size:{px(15)};line-height:1.35;color:{T["muted"]}">{I(icon, 20)}<span>{t}</span></p>'
def body(*parts, gap=12, pad='16px 16px 0'):
    return f'<div style="display:flex;flex-direction:column;gap:{gap}px;padding:{pad}">' + ''.join(parts) + '</div>'
def foot(*parts, gap=12):
    return '<div style="flex:1"></div>' + f'<div style="display:flex;flex-direction:column;gap:{gap}px;padding:0 16px 24px">' + ''.join(parts) + '</div>'
def illo(k, h=220):
    return f'<img src="{B(k)}" alt="" style="width:100%;height:{h}px;object-fit:cover;border-radius:22px">'
def trip_head(kind='ok'):
    p = pill('ok', 'radar', 'Monitoring this trip') if kind == 'ok' else pill('reduced', 'gps_off', 'Reduced monitoring')
    return p

FILES = {}
def add(name, title, html): FILES[name] = (title, html)
