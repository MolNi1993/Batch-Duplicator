#!/usr/bin/env python3
"""
Erzeugt das App-Symbol von MultiCopy aus einer einzigen Geometriequelle:
  - app/src/main/res/drawable/ic_launcher_foreground.xml   (adaptives Icon)
  - app/src/main/res/drawable/ic_launcher_monochrome.xml   (Themed Icons, Android 13+)
  - app/src/main/res/mipmap-*/ic_launcher(_round).png      (Fallback für API 24/25)

Aufruf aus dem Projektstammverzeichnis:   python3 tools/make_icons.py
Benötigt Pillow:                          pip install pillow
"""
from PIL import Image, ImageDraw
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(os.path.dirname(HERE), "app", "src", "main", "res")
SS = 4            # Supersampling für die PNGs
K = 0.82          # Skalierung um (54,54), damit alles in der Safe-Zone bleibt
CX = CY = 54.0

def tx(x): return CX + (x - CX) * K
def ty(y): return CY + (y - CY) * K
def tl(v): return v * K
def f(v): return ("%.2f" % v).rstrip("0").rstrip(".")

# --- Geometrie in Design-Koordinaten (Viewport 108) -----------------------
TAB   = (21.8, 40.0, 17.0, 14.0, 3.2)      # x, y, w, h, r
BODY  = (21.8, 45.0, 31.4, 23.0, 3.6)
CARDS = [(66.0, 30.0, 20.0, 12.0, 3.0),
         (66.0, 48.0, 20.0, 12.0, 3.0),
         (66.0, 66.0, 20.0, 12.0, 3.0)]
TRUNK = (59.5, 36.0, 59.5, 72.0)
CONN  = (52.0, 54.0, 59.5, 54.0)
STUBS = [(59.5, y, 61.8, y) for y in (36.0, 54.0, 72.0)]
HEADS = [[(66.0, y), (61.4, y - 3.4), (61.4, y + 3.4)] for y in (36.0, 54.0, 72.0)]
STROKE = 3.3

def rr_path(x, y, w, h, r):
    X, Y, W, H, R = tx(x), ty(y), tl(w), tl(h), tl(r)
    return ("M%s,%s h%s a%s,%s 0 0 1 %s,%s v%s a%s,%s 0 0 1 %s,%s "
            "h%s a%s,%s 0 0 1 %s,%s v%s a%s,%s 0 0 1 %s,%s z") % (
        f(X + R), f(Y), f(W - 2 * R), f(R), f(R), f(R), f(R), f(H - 2 * R),
        f(R), f(R), f(-R), f(R), f(-(W - 2 * R)), f(R), f(R), f(-R), f(-R),
        f(-(H - 2 * R)), f(R), f(R), f(R), f(-R))

def line_path(x1, y1, x2, y2):
    return "M%s,%s L%s,%s" % (f(tx(x1)), f(ty(y1)), f(tx(x2)), f(ty(y2)))

def tri_path(pts):
    return "M%s,%s L%s,%s L%s,%s z" % (
        f(tx(pts[0][0])), f(ty(pts[0][1])), f(tx(pts[1][0])), f(ty(pts[1][1])),
        f(tx(pts[2][0])), f(ty(pts[2][1])))

# --- Vector Drawable ------------------------------------------------------
def vector_xml(color="#FFFFFFFF", card_alpha="0.92"):
    p = []
    p.append('    <!-- Quellordner -->')
    p.append('    <path android:fillColor="%s" android:pathData="%s" />' % (color, rr_path(*TAB)))
    p.append('    <path android:fillColor="%s" android:pathData="%s" />' % (color, rr_path(*BODY)))
    p.append('    <!-- Zielordner -->')
    for c in CARDS:
        p.append('    <path android:fillColor="%s" android:fillAlpha="%s" android:pathData="%s" />'
                 % (color, card_alpha, rr_path(*c)))
    p.append('    <!-- Verteilung -->')
    for ln, cap in [(CONN, "round"), (TRUNK, "butt")] + [(s_, "butt") for s_ in STUBS]:
        p.append('    <path android:strokeColor="%s" android:strokeWidth="%s" '
                 'android:strokeLineCap="%s" android:fillColor="#00000000" android:pathData="%s" />'
                 % (color, f(tl(STROKE)), cap, line_path(*ln)))
    for h in HEADS:
        p.append('    <path android:fillColor="%s" android:pathData="%s" />' % (color, tri_path(h)))
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp" android:height="108dp"\n'
            '    android:viewportWidth="108" android:viewportHeight="108">\n\n'
            + "\n".join(p) + "\n</vector>\n")

open(os.path.join(RES, "drawable", "ic_launcher_foreground.xml"), "w").write(vector_xml())
open(os.path.join(RES, "drawable", "ic_launcher_monochrome.xml"), "w").write(
    vector_xml("#FF000000", "0.85"))

# --- PNG ------------------------------------------------------------------
def lerp(a, b, t): return a + (b - a) * t

def gradient_bg(n):
    c0, c1, c2 = (0x2F, 0x6F, 0xF0), (0x1E, 0x6F, 0xEB), (0x06, 0xB6, 0xD4)
    img = Image.new("RGB", (n, n)); px = img.load()
    for y in range(n):
        for x in range(n):
            t = (x + y) / (2.0 * (n - 1))
            if t < 0.55:
                u = t / 0.55; a, b = c0, c1
            else:
                u = (t - 0.55) / 0.45; a, b = c1, c2
            px[x, y] = (int(lerp(a[0], b[0], u)), int(lerp(a[1], b[1], u)), int(lerp(a[2], b[2], u)))
    return img

BBOX_W = 86.0 - 21.8   # Design-Breite des Motivs

def render(size, round_icon=False):
    n = size * SS
    bg = gradient_bg(n).convert("RGBA")
    mask = Image.new("L", (n, n), 0); md = ImageDraw.Draw(mask)
    if round_icon:
        md.ellipse([0, 0, n - 1, n - 1], fill=255)
    else:
        md.rounded_rectangle([0, 0, n - 1, n - 1], radius=int(n * 0.225), fill=255)
    icon = Image.new("RGBA", (n, n), (0, 0, 0, 0)); icon.paste(bg, (0, 0), mask)

    layer = Image.new("RGBA", (n, n), (0, 0, 0, 0)); d = ImageDraw.Draw(layer)
    frac = 0.70 if round_icon else 0.76
    s = frac * n / BBOX_W
    def T(x, y): return ((x - 53.9) * s + n / 2.0, (y - 54.0) * s + n / 2.0)
    W = (255, 255, 255, 255); Wa = (255, 255, 255, 235)

    for (x, y, w, h, r) in (TAB, BODY):
        d.rounded_rectangle([T(x, y), T(x + w, y + h)], radius=r * s, fill=W)
    for (x, y, w, h, r) in CARDS:
        d.rounded_rectangle([T(x, y), T(x + w, y + h)], radius=r * s, fill=Wa)
    lw = max(1, int(round(STROKE * s)))
    for (x1, y1, x2, y2) in [CONN, TRUNK] + STUBS:
        d.line([T(x1, y1), T(x2, y2)], fill=W, width=lw)
    for h in HEADS:
        d.polygon([T(*h[0]), T(*h[1]), T(*h[2])], fill=W)

    return Image.alpha_composite(icon, layer).resize((size, size), Image.LANCZOS)

for dpi, sz in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
    out = os.path.join(RES, "mipmap-" + dpi); os.makedirs(out, exist_ok=True)
    render(sz).save(os.path.join(out, "ic_launcher.png"))
    render(sz, True).save(os.path.join(out, "ic_launcher_round.png"))

print("Icons geschrieben nach", RES)
