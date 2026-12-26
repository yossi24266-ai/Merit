"""Generates Merit's extra launcher icons as Android vector drawables plus SVG previews."""
import math, random, os, sys
GLYPH = "M36.53,65.17 L36.78,65.36 L43.05,63.00 L43.17,52.57 L53.04,59.83 L53.53,59.83 L59.12,56.54 L59.18,51.70 L59.74,50.90 L60.11,50.71 L60.86,50.71 L64.70,52.95 L71.34,48.35 L71.47,48.17 L71.41,41.96 L71.22,41.90 L53.66,52.57 L53.29,52.95 L52.79,52.45 L41.00,44.51 L37.09,41.96 L36.59,41.90ZM61.23,53.01 L60.98,53.19 L60.98,58.72 L61.23,58.90 L65.70,56.05 L65.51,55.68ZM71.10,54.93 L70.60,54.99 L63.22,59.90 L63.09,66.04 L71.16,66.10Z"

def circle(cx, cy, r):
    return f"M{cx-r:.2f},{cy:.2f}a{r:.2f},{r:.2f} 0 1,0 {2*r:.2f},0a{r:.2f},{r:.2f} 0 1,0 {-2*r:.2f},0Z"
def rect(x, y, w, h):
    return f"M{x:.2f},{y:.2f}h{w:.2f}v{h:.2f}h{-w:.2f}Z"
FULL = rect(0, 0, 108, 108)

def lin(x1, y1, x2, y2, *stops): return ("linear", (x1, y1, x2, y2), stops)
def rad(cx, cy, r, *stops): return ("radial", (cx, cy, r), stops)
def st(stops):
    n = len(stops)
    return [(i / (n - 1), c) for i, c in enumerate(stops)] if not isinstance(stops[0], tuple) else list(stops)

# Each layer: dict(d=path, fill=color|gradient, alpha, stroke, sw, salpha, glyph=scale)
def L(d=None, fill=None, alpha=1.0, stroke=None, sw=0, salpha=1.0, glyph=None):
    return dict(d=d, fill=fill, alpha=alpha, stroke=stroke, sw=sw, salpha=salpha, glyph=glyph)

def stars(seed, n, color="#FFFFFF"):
    rnd = random.Random(seed)
    return [L(circle(rnd.uniform(6, 102), rnd.uniform(6, 102), rnd.uniform(0.35, 0.9)), color, rnd.uniform(0.35, 0.9)) for _ in range(n)]

G = 1.3  # glyph scale
ICONS = {
    "neon": ("Neon", [L(FULL, "#07060F"),
              L(circle(54, 54, 29), None, stroke=lin(25, 25, 83, 83, "#22D3EE", "#A855F7"), sw=1.6, salpha=0.9),
              L(glyph=G, fill=lin(36, 42, 72, 66, "#22D3EE", "#A855F7"), stroke=lin(36, 42, 72, 66, "#22D3EE", "#A855F7"), sw=3.2, salpha=0.35)],
             ),
    "sunset": ("Sunset", [L(FULL, lin(54, 0, 54, 108, "#FF7A18", "#FF2E88")),
               L(circle(54, 80, 34), "#FFFFFF", 0.12), L(circle(54, 86, 22), "#FFFFFF", 0.12),
               L(glyph=G, fill="#FFFFFF")]),
    "ocean": ("Ocean", [L(FULL, lin(0, 0, 108, 108, "#22D3EE", "#1E3A8A")),
              L("M0,74 C18,66 36,82 54,74 S90,66 108,74 V108 H0Z", "#FFFFFF", 0.12),
              L("M0,84 C18,76 36,92 54,84 S90,76 108,84 V108 H0Z", "#FFFFFF", 0.12),
              L(glyph=G, fill="#FFFFFF")]),
    "aurora": ("Aurora", [L(FULL, "#050816"), *stars(4, 22),
               L("M-10,46 C20,20 50,58 80,28 S118,30 118,30 L118,52 C90,62 60,36 30,66 S-10,64 -10,64Z", lin(0, 30, 108, 60, "#34D399", "#22D3EE", "#A855F7"), 0.55),
               L(glyph=G, fill="#FFFFFF")]),
    "vinyl": ("Vinyl", [L(FULL, "#0D0D0F"),
              *[L(circle(54, 54, r), None, stroke="#2A2A30", sw=0.5) for r in range(22, 50, 3)],
              L(circle(54, 54, 18), lin(36, 36, 72, 72, "#8B5CF6", "#22D3EE")),
              L(circle(54, 54, 1.6), "#0D0D0F"),
              L(glyph=0.78, fill="#FFFFFF")]),
    "gold": ("Gold", [L(FULL, rad(54, 54, 76, "#292524", "#000000")),
             L(glyph=G, fill=lin(36, 42, 72, 66, "#FEF3C7", "#F59E0B", "#B45309", "#FCD34D"))]),
    "sakura": ("Sakura", [L(FULL, lin(0, 0, 108, 108, "#FFF1F5", "#FBCFE8")),
               *[L(circle(x, y, r), "#F472B6", 0.25) for x, y, r in [(20, 22, 6), (88, 30, 4.5), (84, 86, 7), (24, 84, 4)]],
               L(glyph=G, fill="#DB2777")]),
    "mint": ("Mint", [L(FULL, lin(54, 0, 54, 108, "#D1FAE5", "#6EE7B7")), L(glyph=G, fill="#065F46")]),
    "lava": ("Lava", [L(FULL, rad(54, 54, 70, "#FDBA74", "#DC2626", "#450A0A")), L(glyph=G, fill="#0A0A0A")]),
    "galaxy": ("Galaxy", [L(FULL, rad(54, 54, 72, "#6D28D9", "#2E1065", "#05010F")), *stars(9, 34),
               L(glyph=G, fill="#FFFFFF", stroke="#C4B5FD", sw=3, salpha=0.35)]),
    "chrome": ("Chrome", [L(FULL, lin(0, 0, 108, 108, "#F9A8D4", "#C084FC")),
               L(glyph=G, fill=lin(36, 42, 72, 66, "#FFFFFF", "#9CA3AF", "#F9FAFB", "#6B7280"), stroke="#4B5563", sw=0.6)]),
    "synthwave": ("Synthwave", [L(FULL, lin(54, 0, 54, 108, "#1E0B3B", "#7C1D6F", "#FF2E88")),
                  L(circle(54, 58, 23), lin(54, 35, 54, 81, "#FDE047", "#FB7185")),
                  *[L(rect(28, y, 52, h), "#7C1D6F") for y, h in [(62, 1.6), (67, 2.2), (72, 2.8), (77, 3.4)]],
                  *[L(rect(0, y, 108, 0.6), "#F0ABFC", 0.6) for y in (84, 90, 98)],
                  L(glyph=1.1, fill="#FFFFFF", stroke="#1E0B3B", sw=1.2)]),
    "midnight": ("Midnight", [L(FULL, lin(54, 0, 54, 108, "#1E293B", "#020617")), L(glyph=G, fill="#E2E8F0")]),
    "terminal": ("Terminal", [L(FULL, "#020403"),
                 *[L(rect(0, y, 108, 0.5), "#22C55E", 0.10) for y in range(4, 108, 4)],
                 L(glyph=G, fill="#22C55E", stroke="#22C55E", sw=2.6, salpha=0.3)]),
    "ice": ("Ice", [L(FULL, lin(0, 0, 108, 108, "#F0F9FF", "#BAE6FD")),
            L("M0,0 L60,0 L0,60Z", "#FFFFFF", 0.35), L(glyph=G, fill="#0369A1")]),
    "glass": ("Glass", [L(FULL, lin(0, 0, 108, 108, "#8B5CF6", "#22D3EE")),
              L(circle(54, 54, 27), "#FFFFFF", 0.16, stroke="#FFFFFF", sw=0.8, salpha=0.5),
              L(glyph=G, fill="#FFFFFF")]),
}

def hexa(c, a=1.0):
    c = c.lstrip("#")
    if len(c) == 6: c = "FF" + c
    av = int(int(c[:2], 16) * a)
    return f"#{av:02X}{c[2:]}"

def glyph_group(scale, inner, android):
    tx = 54 - 54 * scale
    if android:
        return (f'    <group android:scaleX="{scale}" android:scaleY="{scale}" android:translateX="{tx:.3f}" android:translateY="{tx:.3f}">\n' + inner + "    </group>\n")
    return f'<g transform="translate({tx:.3f} {tx:.3f}) scale({scale})">{inner}</g>'

def android_grad(g, indent):
    kind, p, stops = g
    s = st(stops)
    pad = " " * indent
    if kind == "linear":
        head = f'{pad}<gradient android:type="linear" android:startX="{p[0]}" android:startY="{p[1]}" android:endX="{p[2]}" android:endY="{p[3]}">'
    else:
        head = f'{pad}<gradient android:type="radial" android:centerX="{p[0]}" android:centerY="{p[1]}" android:gradientRadius="{p[2]}">'
    items = "".join(f'\n{pad}    <item android:offset="{o:.3f}" android:color="{hexa(c)}" />' for o, c in s)
    return head + items + f"\n{pad}</gradient>"

def android_path(layer, d):
    attrs = [f'android:pathData="{d}"']
    body = ""
    f = layer["fill"]
    if isinstance(f, str):
        attrs.append(f'android:fillColor="{hexa(f)}"')
        if layer["alpha"] < 1: attrs.append(f'android:fillAlpha="{layer["alpha"]:.2f}"')
    elif f is not None:
        body += f'        <aapt:attr name="android:fillColor">\n{android_grad(f, 12)}\n        </aapt:attr>\n'
        if layer["alpha"] < 1: attrs.append(f'android:fillAlpha="{layer["alpha"]:.2f}"')
    s = layer["stroke"]
    if s is not None:
        attrs.append(f'android:strokeWidth="{layer["sw"]}"')
        attrs.append('android:strokeLineJoin="round"')
        if layer["salpha"] < 1: attrs.append(f'android:strokeAlpha="{layer["salpha"]:.2f}"')
        if isinstance(s, str): attrs.append(f'android:strokeColor="{hexa(s)}"')
        else: body += f'        <aapt:attr name="android:strokeColor">\n{android_grad(s, 12)}\n        </aapt:attr>\n'
    a = "\n        ".join(attrs)
    if body: return f"    <path\n        {a}>\n{body}    </path>\n"
    return f"    <path\n        {a} />\n"

def vector(layers):
    out = ""
    for layer in layers:
        if layer["glyph"]:
            out += glyph_group(layer["glyph"], android_path(layer, GLYPH), True)
        else:
            out += android_path(layer, layer["d"])
    return ('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by scripts/merit_icons.py. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    xmlns:aapt="http://schemas.android.com/aapt"\n'
            '    android:width="108dp"\n    android:height="108dp"\n    android:viewportWidth="108"\n    android:viewportHeight="108">\n' + out + "</vector>\n")

def svg(layers, ident):
    defs, body, n = "", "", [0]
    def paint(p):
        if isinstance(p, str): return f'"{p if len(p)==7 else "#"+p[-6:]}"'
        n[0] += 1; gid = f"{ident}g{n[0]}"; kind, q, stops = p
        stops_x = "".join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in st(stops))
        nonlocal_defs.append(f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" x1="{q[0]}" y1="{q[1]}" x2="{q[2]}" y2="{q[3]}">{stops_x}</linearGradient>' if kind == "linear"
                             else f'<radialGradient id="{gid}" gradientUnits="userSpaceOnUse" cx="{q[0]}" cy="{q[1]}" r="{q[2]}">{stops_x}</radialGradient>')
        return f'"url(#{gid})"'
    nonlocal_defs = []
    for layer in layers:
        d = GLYPH if layer["glyph"] else layer["d"]
        a = f'd="{d}" fill={paint(layer["fill"]) if layer["fill"] else chr(34)+"none"+chr(34)} fill-opacity="{layer["alpha"]}"'
        if layer["stroke"] is not None:
            a += f' stroke={paint(layer["stroke"])} stroke-width="{layer["sw"]}" stroke-opacity="{layer["salpha"]}" stroke-linejoin="round"'
        p = f"<path {a}/>"
        body += glyph_group(layer["glyph"], p, False) if layer["glyph"] else p
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108">{"<defs>"+"".join(nonlocal_defs)+"</defs>"}{body}</svg>'

if __name__ == "__main__":
    res, previews = sys.argv[1], sys.argv[2]
    os.makedirs(previews, exist_ok=True)
    for ident, (label, layers) in ICONS.items():
        bg = [l for l in layers if not l["glyph"]]
        fg = [l for l in layers if l["glyph"]]
        open(f"{res}/drawable/app_icon_merit_{ident}_background.xml", "w").write(vector(bg))
        open(f"{res}/drawable/app_icon_merit_{ident}_foreground.xml", "w").write(vector(fg))
        open(f"{res}/mipmap-anydpi-v26/ic_launcher_merit_{ident}.xml", "w").write(
            '<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            f'    <background android:drawable="@drawable/app_icon_merit_{ident}_background" />\n'
            f'    <foreground android:drawable="@drawable/app_icon_merit_{ident}_foreground" />\n'
            '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n</adaptive-icon>\n')
        open(f"{res}/mipmap-anydpi/ic_launcher_merit_{ident}.xml", "w").write(
            '<?xml version="1.0" encoding="utf-8"?>\n<!-- Launchers before API 26 cannot mask adaptive icons, so stack the same layers. -->\n'
            '<layer-list xmlns:android="http://schemas.android.com/apk/res/android">\n'
            f'    <item android:drawable="@drawable/app_icon_merit_{ident}_background" />\n'
            f'    <item android:drawable="@drawable/app_icon_merit_{ident}_foreground" />\n</layer-list>\n')
        open(f"{previews}/{ident}.svg", "w").write(svg(layers, ident))
    print(" ".join(ICONS))
