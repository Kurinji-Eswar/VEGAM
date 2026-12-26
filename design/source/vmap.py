# VEGAM demo corridor (fictional, from PRD §5): one world, many views. 1 world unit = 2 m.
import math
import gen

def bez(p0, p1, p2, p3, n=60):
    out = []
    for i in range(n + 1):
        t = i / n; a = (1 - t) ** 3; b = 3 * (1 - t) ** 2 * t; c = 3 * (1 - t) * t * t; d = t ** 3
        out.append((a * p0[0] + b * p1[0] + c * p2[0] + d * p3[0], a * p0[1] + b * p1[1] + c * p2[1] + d * p3[1]))
    return out
HW = bez((20, 560), (180, 500), (210, 360), (300, 300))[:-1] + bez((300, 300), (390, 240), (420, 120), (580, 60))
CUM = [0.0]
for (x0, y0), (x1, y1) in zip(HW, HW[1:]): CUM.append(CUM[-1] + math.hypot(x1 - x0, y1 - y0))
L = CUM[-1]

def at(s):
    """point and heading (deg, 0 = up/north, clockwise) at arc length s."""
    s = max(0, min(L - 0.01, s))
    i = next(k for k in range(len(CUM) - 1) if CUM[k + 1] >= s)
    f = (s - CUM[i]) / (CUM[i + 1] - CUM[i]); (x0, y0), (x1, y1) = HW[i], HW[i + 1]
    x, y = x0 + (x1 - x0) * f, y0 + (y1 - y0) * f
    return (x, y), math.degrees(math.atan2(x1 - x0, -(y1 - y0)))
def normal(s, d):
    (x, y), h = at(s); r = math.radians(h)
    return (x + math.cos(r) * d, y + math.sin(r) * d)   # +d = right of travel
def seg(s0, s1, off=0, step=4):
    pts = [normal(s, off) for s in frange(s0, s1, step)]
    return 'M' + ' L'.join(f'{x:.1f} {y:.1f}' for x, y in pts)
def frange(a, b, st):
    v = a
    while v < b: yield v; v += st
    yield b

# key places (arc length along highway)
S_SCHOOL = 260     # school A, gate opens onto the highway (left side)
S_MARKET = 300     # market entrance (right side)
S_INCIDENT = 330   # 14:31 incident
S_STALE = 306      # last fix 14:27
S_SVC0, S_SVC1 = 420, 560   # service road + barrier (right side)
S_SCHOOLB = 490    # school B, behind the barrier
S_JUNCTION = 600   # side road joins after the bend

def P():
    T = gen.T
    m = dict(land=T['sunk'] if T is gen.DARK else '#ece6d8', block=T['surface'] if T is gen.DARK else '#e2d9c6',
             road='#3a4a6b' if T is gen.DARK else '#ffffff', edge='#56678c' if T is gen.DARK else '#bcb09a',
             label=T['muted'], ink=T['ink'])
    return m

def world_layers(focus=None, travelled=None, dim_b=False, gate=False):
    m = P(); T = gen.T; o = []
    o.append(f'<rect x="-400" y="-400" width="1400" height="1400" fill="{m["land"]}"></rect>')
    for x, y, w, h in [(40, 380, 90, 60), (150, 430, 70, 50), (330, 360, 80, 70), (430, 330, 70, 40), (230, 180, 70, 60), (470, 140, 60, 50), (60, 250, 80, 70)]:
        o.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="{m["block"]}"></rect>')
    # side road after the bend
    jx, jy = normal(S_JUNCTION, -6)
    o.append(f'<path d="M{jx:.0f} {jy:.0f} L {jx-120:.0f} {jy-150:.0f}" stroke="{m["edge"]}" stroke-width="14" stroke-linecap="round" fill="none"></path><path d="M{jx:.0f} {jy:.0f} L {jx-120:.0f} {jy-150:.0f}" stroke="{m["road"]}" stroke-width="10" stroke-linecap="round" fill="none"></path>')
    # service road + barrier
    o.append(f'<path d="{seg(S_SVC0, S_SVC1, 42)}" stroke="{m["edge"]}" stroke-width="13" fill="none" stroke-linecap="round"></path><path d="{seg(S_SVC0, S_SVC1, 42)}" stroke="{m["road"]}" stroke-width="9" fill="none" stroke-linecap="round"></path>')
    o.append(f'<path d="{seg(S_SVC0 + 6, S_SVC1 - 6, 24)}" stroke="{T["ink"]}" stroke-width="3.5" stroke-dasharray="2 5" fill="none" stroke-linecap="round"></path>')
    # highway
    o.append(f'<path d="{seg(0, L)}" stroke="{m["edge"]}" stroke-width="26" fill="none" stroke-linecap="round" stroke-linejoin="round"></path><path d="{seg(0, L)}" stroke="{m["road"]}" stroke-width="21" fill="none" stroke-linecap="round" stroke-linejoin="round"></path>')
    if travelled:
        o.append(f'<path d="{seg(*travelled)}" stroke="{T["teal"]}" stroke-width="8" fill="none" stroke-linecap="round" stroke-linejoin="round"></path>')
    o.append(f'<path d="{seg(0, L)}" stroke="{m["edge"]}" stroke-width="1.5" stroke-dasharray="8 8" fill="none"></path>')
    # school A + its gate onto the highway
    gx, gy = normal(S_SCHOOL, -14); sx, sy = normal(S_SCHOOL, -62)
    zone = T['ambert']
    o.append(f'<circle cx="{gx:.0f}" cy="{gy:.0f}" r="{46 if focus=="school" else 0}" fill="{zone}" opacity=".9"></circle>')
    o.append(f'<path d="M{gx:.0f} {gy:.0f} L{sx:.0f} {sy:.0f}" stroke="{T["amber"] if gate else m["edge"]}" stroke-width="{6 if gate else 4}" stroke-linecap="round"></path>')
    o.append(f'<rect x="{sx-20:.0f}" y="{sy-16:.0f}" width="40" height="30" rx="5" fill="{T["amber"] if focus=="school" else m["edge"]}"></rect><path d="M{sx-22:.0f} {sy-15:.0f} L{sx:.0f} {sy-30:.0f} L{sx+22:.0f} {sy-15:.0f} Z" fill="{T["amber"] if focus=="school" else m["edge"]}"></path>')
    # market
    mx, my = normal(S_MARKET, 40)
    o.append(f'<rect x="{mx-18:.0f}" y="{my-12:.0f}" width="36" height="24" rx="4" fill="{m["edge"]}"></rect>')
    # school B behind the barrier
    bx, by = normal(S_SCHOOLB, 82)
    col = m['edge'] if dim_b else T['amber']
    o.append(f'<g opacity="{0.55 if dim_b else 1}"><rect x="{bx-20:.0f}" y="{by-14:.0f}" width="40" height="30" rx="5" fill="{col}"></rect><path d="M{bx-22:.0f} {by-13:.0f} L{bx:.0f} {by-28:.0f} L{bx+22:.0f} {by-13:.0f} Z" fill="{col}"></path></g>')
    return o

def label(x, y, t, rot=0, size=13, weight=500, color=None, anchor='middle'):
    c = color or P()['label']
    return f'<text x="{x:.0f}" y="{y:.0f}" transform="rotate({rot:.1f} {x:.0f} {y:.0f})" font-family="Roboto,sans-serif" font-size="{size}" font-weight="{weight}" fill="{c}" text-anchor="{anchor}">{t}</text>'

def rider(s, rot=0):
    (x, y), h = at(s); T = gen.T
    return (f'<g transform="translate({x:.1f} {y:.1f}) rotate({h:.1f})"><circle r="15" fill="{T["teal"]}" opacity=".22"></circle><circle r="10" fill="{T["teal"]}" stroke="#ffffff" stroke-width="3"></circle><path d="M0 -21 L7 -12 L-7 -12 Z" fill="{T["teal"]}"></path></g>')

def pin(x, y, kind='live', r_acc=17.5):
    T = gen.T
    if kind == 'live':
        return (f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r_acc}" fill="{T["red"]}" opacity=".16"></circle><circle cx="{x:.1f}" cy="{y:.1f}" r="{r_acc}" fill="none" stroke="{T["red"]}" stroke-width="1.5"></circle>'
                f'<path d="M{x:.1f} {y:.1f} c -9 -11 -13 -16 -13 -23 a 13 13 0 1 1 26 0 c 0 7 -4 12 -13 23 z" fill="{T["red"]}" stroke="#ffffff" stroke-width="2"></path><circle cx="{x:.1f}" cy="{y-24:.1f}" r="4.5" fill="#ffffff"></circle>')
    return (f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r_acc}" fill="{T["amber"]}" opacity=".14"></circle><circle cx="{x:.1f}" cy="{y:.1f}" r="{r_acc}" fill="none" stroke="{T["amber"]}" stroke-width="2" stroke-dasharray="4 4"></circle>'
            f'<path d="M{x:.1f} {y:.1f} c -9 -11 -13 -16 -13 -23 a 13 13 0 1 1 26 0 c 0 7 -4 12 -13 23 z" fill="{gen.T["surface"]}" stroke="{T["amber"]}" stroke-width="3" stroke-dasharray="5 3"></path>')

def chip(text, kind='live', pos='left:8px;top:8px'):
    T = gen.T
    bg, fg, ic = {'live': (T['tealt'], T['teali'], 'my_location'), 'stale': (T['ambert'], T['amberi'], 'history'), 'plain': (T['surface'], T['ink'], 'pin_drop')}[kind]
    return f'<span style="position:absolute;{pos};display:inline-flex;align-items:center;gap:4px;min-height:28px;padding:2px 8px;border-radius:8px;background:{bg};color:{fg};font-size:14px;font-weight:600;font-variant-numeric:tabular-nums;box-shadow:0 1px 3px rgba(0,0,0,.15)"><span class="i" aria-hidden="true" style="font-size:18px">{ic}</span>{text}</span>'
def sbar(px, pos='left:10px;bottom:8px'):
    T = gen.T
    return f'<span aria-hidden="true" style="position:absolute;{pos};display:flex;flex-direction:column;align-items:center;font-size:11px;font-weight:600;color:{T["ink"]};background:{T["surface"]};opacity:.92;padding:2px 6px;border-radius:6px">100 m<span style="display:block;width:{px:.0f}px;height:5px;border:2px solid {T["ink"]};border-top:0;box-sizing:border-box"></span></span>'
def frame(inner, vb, w, h, aria, extra_bottom=''):
    m = P()
    return (f'<div style="position:relative;width:100%;height:{h}px;border-radius:18px;overflow:hidden;border:1px solid {gen.T["line"]}">'
            f'<svg viewBox="{vb}" width="100%" height="{h}" preserveAspectRatio="xMidYMid slice" role="img" aria-label="{aria}" style="display:block">{inner}</svg>'
            f'<span style="position:absolute;right:8px;bottom:6px;font-size:11px;color:{m["label"]};background:{gen.T["surface"]};opacity:.92;padding:1px 6px;border-radius:6px">Demo corridor · fictional</span>{extra_bottom}</div>')

def scalebar(x, y, rot=0):
    m = P()
    return f'<g transform="rotate({rot:.1f} {x} {y})"><path d="M{x} {y} h50 M{x} {y-4} v8 M{x+50} {y-4} v8" stroke="{m["ink"]}" stroke-width="2"></path>{label(x+25, y-8, "100 m", 0, 11, 600, m["ink"])}</g>'

def ahead(s_rider, h=230, span=380, focus=None, gate=False, dim_b=False, next_label=None, extra='', over=''):
    """heading-up strip: rider low in frame, route ahead rotated to point up."""
    (rx, ry), hd = at(s_rider)
    W = span; Hh = h * W / 358
    vb = f'{-W/2:.0f} {-Hh*0.80:.0f} {W} {Hh:.0f}'
    lay = world_layers(focus, travelled=(max(0, s_rider - 200), s_rider), dim_b=dim_b, gate=gate)
    labels = []
    for s, d, t in [(S_SCHOOL, -62, 'School'), (S_MARKET, 40, 'Market'), (S_SCHOOLB, 82, 'School (service rd)'), (S_SVC0 + 25, 24, 'Barrier' if dim_b else '')]:
        x, y = normal(s, d)
        if t: labels.append(label(x, y + 34, t, hd, 13 * W / 358))
    inner = f'<g transform="rotate({-hd:.1f}) translate({-rx:.1f} {-ry:.1f})">' + ''.join(lay) + ''.join(labels) + extra + rider(s_rider) + '</g>'
    return frame(inner, vb, W, h, next_label or 'Road ahead', sbar(50 * 358 / W, 'left:10px;bottom:8px') + over)

def north(cx, cy, span, h, inner_extra, aria, travelled=None, dim_b=True, focus=None, over=''):
    W = span; Hh = h * span / 358
    vb = f'{cx - W/2:.0f} {cy - Hh/2:.0f} {W:.0f} {Hh:.0f}'
    lay = world_layers(focus, travelled=travelled, dim_b=dim_b)
    return frame(''.join(lay) + inner_extra, vb, W, h, aria, sbar(50 * 358 / span, 'left:10px;bottom:8px') + over)

def incident_map(kind='live', h=190, over=''):
    if kind == 'live':
        (x, y), _ = at(S_INCIDENT)
        extra = pin(x, y, 'live')
        return north(x, y - 10, 320, h, extra, 'Map: last location at 14:31, accurate to about 35 metres', travelled=(0, S_INCIDENT), over=over)
    (x, y), _ = at(S_STALE); (ix, iy), _ = at(S_INCIDENT)
    m = P()
    extra = (f'<path d="{seg(S_STALE, S_INCIDENT + 40)}" stroke="{gen.T["amber"]}" stroke-width="4" stroke-dasharray="3 7" fill="none" stroke-linecap="round"></path>'
             + pin(x, y, 'stale', 30) )
    return north(x + 10, y - 10, 320, h, extra, 'Map: last known location at 14:27, 4 minutes before the event, accurate to about 60 metres', travelled=(0, S_STALE), over=over)

def trip_map(h=210):
    (x, y), _ = at(S_SCHOOL)
    sx, sy = normal(S_SCHOOL, 0)
    (ex, ey), _ = at(L - 2)
    extra = (f'<circle cx="{sx:.0f}" cy="{sy:.0f}" r="11" fill="{gen.T["amber"]}" stroke="#fff" stroke-width="3"></circle>'
             + label(sx - 110, sy + 8, 'Cue played', 0, 24, 700, gen.T['amberi'])
             + f'<circle cx="{HW[0][0]:.0f}" cy="{HW[0][1]:.0f}" r="9" fill="{gen.T["ink"]}"></circle><circle cx="{ex:.0f}" cy="{ey:.0f}" r="9" fill="{gen.T["teal"]}" stroke="#fff" stroke-width="3"></circle>')
    return north(300, 310, 640, h, extra, 'Map of the trip: start, one school-crossing cue, end', travelled=(0, L))
