"""Draws the game's cartoon icons as PNGs (supersampled for smooth edges)."""
import math, sys, os
from PIL import Image, ImageDraw, ImageFilter

OUT = sys.argv[1]
S = 4  # supersampling
INK = (28, 28, 34, 255)

def canvas(w, h):
    img = Image.new("RGBA", (w * S, h * S), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)

def save(img, name, w, h):
    path = os.path.join(OUT, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.resize((w, h), Image.LANCZOS).save(path)

def sc(pts):
    return [(x * S, y * S) for x, y in pts]

def box(x0, y0, x1, y1):
    return [x0 * S, y0 * S, x1 * S, y1 * S]

def ell(d, b, fill, outline=INK, width=3):
    d.ellipse(box(*b), fill=fill, outline=outline, width=int(width * S))

def poly(d, pts, fill, outline=INK, width=3):
    d.polygon(sc(pts), fill=fill)
    if outline:
        d.line(sc(pts + [pts[0]]), fill=outline, width=int(width * S), joint="curve")

def line(d, pts, fill=INK, width=3):
    d.line(sc(pts), fill=fill, width=int(width * S), joint="curve")
    r = width * S / 2
    for x, y in (pts[0], pts[-1]):
        d.ellipse([x * S - r, y * S - r, x * S + r, y * S + r], fill=fill)

def glow(img, color, radius):
    a = img.split()[3].filter(ImageFilter.GaussianBlur(radius * S))
    g = Image.new("RGBA", img.size, color)
    g.putalpha(a.point(lambda v: min(255, v * 2)))
    return Image.alpha_composite(g, img)

# ------------------------------------------------------------------ fish (face left, 2:1)
def fish(name, body, belly, fin, length=0.78, height=0.62, tail="fork", pattern=None,
         whiskers=False, snout=0.0, glow_color=None, eye_color=(255, 255, 255), dorsal=True, spiky=False):
    W, H = 256, 128
    img, d = canvas(W, H)
    cx, cy = 118, 64
    bw = W * length / 2
    bh = H * height / 2
    x0, x1 = cx - bw, cx + bw
    # tail
    tx = x1 - 10
    if tail == "fork":
        poly(d, [(tx, cy), (W - 8, cy - bh * 0.95), (W - 26, cy), (W - 8, cy + bh * 0.95)], fin)
    elif tail == "round":
        ell(d, (tx - 6, cy - bh * 0.8, W - 8, cy + bh * 0.8), fin)
    elif tail == "point":
        poly(d, [(tx - 10, cy - bh * 0.4), (W - 6, cy), (tx - 10, cy + bh * 0.4)], fin)
    # dorsal / belly fins
    if dorsal:
        if spiky:
            pts = [(cx - bw * 0.45, cy - bh * 0.8)]
            for i in range(5):
                xa = cx - bw * 0.45 + i * bw * 0.22
                pts += [(xa + bw * 0.08, max(4, cy - bh - 26)), (xa + bw * 0.2, cy - bh * 0.85)]
            poly(d, pts, fin)
        else:
            poly(d, [(cx - bw * 0.35, cy - bh * 0.85), (cx + bw * 0.05, max(5, cy - bh - 22)),
                     (cx + bw * 0.45, cy - bh * 0.75)], fin)
        poly(d, [(cx - bw * 0.05, cy + bh * 0.85), (cx + bw * 0.2, min(H - 5, cy + bh + 14)),
                 (cx + bw * 0.4, cy + bh * 0.75)], fin)
    # body (with optional snout)
    body_img, bd = canvas(W, H)
    bd.ellipse(box(x0, cy - bh, x1, cy + bh), fill=body)
    if snout:
        bd.polygon(sc([(x0 + 20, cy - bh * 0.55), (x0 - snout, cy + 2), (x0 + 20, cy + bh * 0.45)]), fill=body)
    # belly
    belly_mask, bm = canvas(W, H)
    bm.ellipse(box(x0 + 6, cy - bh * 0.1, x1 - 10, cy + bh * 1.6), fill=belly)
    alpha = body_img.split()[3]
    bl = Image.new("RGBA", body_img.size, (0, 0, 0, 0))
    bl.paste(belly_mask, (0, 0), belly_mask)
    from PIL import ImageChops
    bl_alpha = ImageChops.multiply(bl.split()[3], alpha)
    bl.putalpha(bl_alpha)
    body_img = Image.alpha_composite(body_img, bl)
    pd = ImageDraw.Draw(body_img)
    if pattern:
        pattern(pd, cx, cy, bw, bh)
        body_img.putalpha(ImageChops.multiply(body_img.split()[3], alpha))
    img = Image.alpha_composite(img, body_img)
    d = ImageDraw.Draw(img)
    # outline of body
    d.ellipse(box(x0, cy - bh, x1, cy + bh), outline=INK, width=3 * S)
    if snout:
        line(d, [(x0 + 12, cy - bh * 0.62), (x0 - snout, cy + 2), (x0 + 12, cy + bh * 0.52)], width=3)
        d.polygon(sc([(x0 + 14, cy - bh * 0.5), (x0 - snout + 5, cy + 2), (x0 + 14, cy + bh * 0.4)]), fill=body)
    # gill
    d.arc(box(x0 + bw * 0.35, cy - bh * 0.6, x0 + bw * 0.75, cy + bh * 0.6), 300, 60, fill=INK, width=2 * S)
    # side fin
    poly(d, [(cx - bw * 0.25, cy + 4), (cx + bw * 0.05, cy - 6), (cx + bw * 0.1, cy + 14)], fin, width=2)
    # eye
    ex, ey, er = x0 + bw * 0.28 - snout * 0.2, cy - bh * 0.25, max(7, bh * 0.22)
    ell(d, (ex - er, ey - er, ex + er, ey + er), eye_color, width=2.5)
    pr = er * 0.5
    d.ellipse(box(ex - pr - 1, ey - pr, ex + pr - 1, ey + pr), fill=INK)
    d.ellipse(box(ex - pr * 0.6, ey - pr * 0.8, ex - pr * 0.1, ey - pr * 0.3), fill=(255, 255, 255))
    # smile
    d.arc(box(x0 + 6 - snout, cy + 2, x0 + 26 - snout * 0.5, cy + 16), 20, 120, fill=INK, width=2 * S)
    # shine
    d.arc(box(cx - bw * 0.3, cy - bh * 0.8, cx + bw * 0.5, cy + bh * 0.2), 220, 290,
          fill=(255, 255, 255, 170), width=3 * S)
    if whiskers:
        for k in (-1, 1):
            line(d, [(x0 + 8, cy + 6), (x0 - 4, cy + 6 + k * 4 + 12), (x0 - 2, cy + 30 + k * 6)], width=2.5)
    if glow_color:
        img = glow(img, glow_color, 5)
    save(img, "fish/" + name, W, H)

def spots(color, n=9, r=4, seed=1):
    def f(d, cx, cy, bw, bh):
        for i in range(n):
            a = (i * 2.399 + seed)
            x = cx - bw * 0.3 + (i / n) * bw * 1.1
            y = cy + math.sin(a * 3) * bh * 0.55
            d.ellipse(box(x - r, y - r, x + r, y + r), fill=color)
    return f

def stripe(color, w=0.18):
    def f(d, cx, cy, bw, bh):
        d.rectangle(box(cx - bw, cy - bh * w, cx + bw, cy + bh * w), fill=color)
    return f

def bars(color, n=5):
    def f(d, cx, cy, bw, bh):
        for i in range(n):
            x = cx - bw * 0.35 + i * bw * 0.28
            d.rectangle(box(x, cy - bh, x + bw * 0.1, cy + bh * 0.3), fill=color)
    return f

def scales(color):
    def f(d, cx, cy, bw, bh):
        for row in range(-2, 3):
            for col in range(6):
                x = cx - bw * 0.3 + col * 18 + (row % 2) * 9
                y = cy + row * 13
                d.arc(box(x - 8, y - 8, x + 8, y + 8), 90, 270, fill=color, width=2 * S)
    return f

def koi(d, cx, cy, bw, bh):
    for x, y, r in ((cx - bw * 0.3, cy - bh * 0.4, 18), (cx + bw * 0.25, cy - bh * 0.2, 22), (cx + bw * 0.65, cy + bh * 0.2, 14)):
        d.ellipse(box(x - r, y - r * 0.8, x + r, y + r * 0.8), fill=(240, 90, 30))
    for x, y in ((cx - 10, cy + 10), (cx + 40, cy - 25), (cx - 50, cy + 15)):
        d.polygon(sc([(x, y - 7), (x + 3, y - 2), (x + 8, y), (x + 3, y + 2), (x, y + 7), (x - 3, y + 2), (x - 8, y), (x - 3, y - 2)]), fill=(255, 245, 170))

def crescent(d, cx, cy, bw, bh):
    d.ellipse(box(cx - 4, cy - 26, cx + 46, cy + 24), fill=(255, 250, 200))
    d.ellipse(box(cx + 10, cy - 30, cx + 56, cy + 16), fill=(150, 140, 210))
    for x, y in ((cx - 40, cy - 20), (cx - 20, cy + 20), (cx + 60, cy + 20)):
        d.ellipse(box(x - 3, y - 3, x + 3, y + 3), fill=(255, 255, 255))

def abyss(d, cx, cy, bw, bh):
    for i in range(6):
        x = cx - bw * 0.2 + i * 22
        d.ellipse(box(x - 4, cy + 8 - 4, x + 4, cy + 8 + 4), fill=(90, 255, 230))
    d.line(sc([(cx - bw, cy + bh * 0.1), (cx + bw, cy + bh * 0.1)]), fill=(70, 40, 110), width=4 * S)

fish("carp.png", (214, 160, 70), (250, 220, 150), (190, 110, 50), pattern=scales((160, 100, 40)), whiskers=True)
fish("bluegill.png", (70, 140, 170), (250, 170, 70), (50, 100, 140), length=0.72, height=0.74,
     pattern=bars((40, 95, 125)), tail="round")
fish("catfish.png", (120, 120, 130), (210, 205, 195), (90, 90, 100), length=0.8, height=0.55,
     whiskers=True, pattern=spots((90, 90, 100), 10, 3))
fish("trout.png", (130, 150, 80), (240, 235, 210), (110, 120, 60), pattern=lambda d, cx, cy, bw, bh: (
    stripe((240, 120, 140), 0.16)(d, cx, cy, bw, bh), spots((60, 60, 40), 12, 3, 2)(d, cx, cy - 18, bw, bh * 0.5)))
fish("eel.png", (60, 100, 70), (170, 190, 120), (45, 80, 55), length=0.86, height=0.34, tail="point",
     dorsal=False, pattern=stripe((80, 125, 85), 0.3))
fish("pike.png", (90, 140, 70), (230, 235, 190), (120, 110, 50), length=0.84, height=0.46, snout=16,
     pattern=spots((210, 230, 150), 12, 5, 4))
fish("moonfish.png", (150, 140, 210), (230, 225, 250), (110, 100, 180), length=0.62, height=0.82,
     tail="round", pattern=crescent, glow_color=(200, 200, 255, 200))
fish("golden_koi.png", (255, 225, 110), (255, 250, 220), (250, 170, 60), pattern=koi, whiskers=True,
     glow_color=(255, 215, 60, 255))
fish("abyss_leviathan.png", (60, 35, 95), (110, 60, 140), (35, 20, 60), length=0.82, height=0.6, snout=10,
     pattern=abyss, spiky=True, eye_color=(255, 70, 70), glow_color=(140, 60, 255, 255))

# ------------------------------------------------------------------ bait icons (96x96)
def worm():
    img, d = canvas(96, 96)
    pts = [(18, 70), (24, 50), (40, 42), (58, 52), (66, 70), (78, 62), (80, 40), (70, 24)]
    line(d, pts, INK, 17)
    line(d, pts, (245, 140, 160), 11)
    for x, y in pts[2:6]:
        d.arc(box(x - 5, y - 5, x + 5, y + 5), 200, 340, fill=(200, 90, 110), width=2 * S)
    ell(d, (64, 16, 78, 30), (245, 140, 160), width=2.5)
    d.ellipse(box(68, 20, 72, 24), fill=INK)
    return img

def spoon():
    img, d = canvas(96, 96)
    line(d, [(48, 8), (48, 20)], (150, 150, 160), 3)
    ell(d, (42, 4, 54, 16), None, width=2.5)
    poly(d, [(48, 18), (66, 36), (64, 60), (48, 74), (32, 60), (30, 36)], (70, 150, 240))
    poly(d, [(48, 24), (58, 38), (48, 50), (40, 38)], (190, 230, 255), width=0)
    d.ellipse(box(43, 54, 53, 64), fill=(255, 80, 80), outline=INK, width=2 * S)
    line(d, [(48, 74), (48, 86), (40, 90), (34, 84)], INK, 3)
    for x, y in ((22, 22), (74, 28), (72, 70)):
        poly(d, [(x, y - 7), (x + 2, y - 2), (x + 7, y), (x + 2, y + 2), (x, y + 7), (x - 2, y + 2), (x - 7, y), (x - 2, y - 2)], (255, 255, 255), width=0)
    return img

def superbait():
    img, d = canvas(96, 96)
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5
        r = 36 if i % 2 == 0 else 16
        pts.append((48 + r * math.cos(a), 50 + r * math.sin(a)))
    poly(d, pts, (255, 205, 50))
    ell(d, (36, 38, 60, 62), (190, 110, 255), width=2.5)
    d.ellipse(box(41, 42, 48, 49), fill=(255, 255, 255))
    img = glow(img, (255, 210, 80, 255), 4)
    return img

save(worm(), "ui/bait_normal.png", 96, 96)
save(spoon(), "ui/bait_rare.png", 96, 96)
s = superbait(); save(s, "ui/bait_super.png", 96, 96)
# super bait as a catch (2:1)
img, d = canvas(256, 128)
img.paste(s.resize((128 * S, 128 * S)), (64 * S, 0), s.resize((128 * S, 128 * S)))
save(img, "fish/super_bait.png", 256, 128)

# ------------------------------------------------------------------ other UI icons
def book():
    img, d = canvas(96, 96)
    poly(d, [(18, 14), (74, 10), (80, 82), (24, 86)], (250, 245, 230))
    poly(d, [(14, 12), (70, 8), (76, 80), (20, 84)], (200, 70, 60))
    poly(d, [(14, 12), (22, 12), (28, 84), (20, 84)], (150, 45, 40), width=2)
    ell(d, (34, 34, 60, 52), (250, 220, 120), width=2.5)
    poly(d, [(58, 43), (68, 35), (68, 51)], (250, 220, 120), width=2.5)
    d.ellipse(box(38, 39, 42, 43), fill=INK)
    line(d, [(36, 64), (64, 62)], (250, 220, 120), 3)
    return img

def hourglass(sand_top=0.5):
    img, d = canvas(96, 96)
    glass = (220, 240, 255, 230)
    top = [(28, 18), (68, 18), (50, 48), (46, 48)]
    bot = [(46, 48), (50, 48), (68, 78), (28, 78)]
    poly(d, top, glass, width=2.5); poly(d, bot, glass, width=2.5)
    sand = (240, 190, 60)
    poly(d, [(36, 30), (60, 30), (50, 46), (46, 46)], sand, outline=None)
    poly(d, [(38, 68), (58, 68), (66, 76), (30, 76)], sand, outline=None)
    line(d, [(48, 46), (48, 70)], sand, 2)
    for y in (12, 78):
        d.rounded_rectangle(box(20, y, 76, y + 8), radius=3 * S, fill=(150, 95, 50), outline=INK, width=int(2.5 * S))
    line(d, [(26, 20), (26, 76)], (150, 95, 50), 4)
    line(d, [(70, 20), (70, 76)], (150, 95, 50), 4)
    return img

def plus():
    img, d = canvas(64, 64)
    ell(d, (6, 6, 58, 58), (90, 200, 110), width=3)
    line(d, [(32, 18), (32, 46)], (255, 255, 255), 7)
    line(d, [(18, 32), (46, 32)], (255, 255, 255), 7)
    return img

def coin():
    img, d = canvas(64, 64)
    ell(d, (4, 4, 60, 60), (250, 200, 50), width=3)
    ell(d, (12, 12, 52, 52), (255, 220, 90), outline=(210, 150, 30), width=2)
    line(d, [(26, 46), (26, 18), (36, 18)], (180, 110, 20), 5)
    d.arc(box(26, 18, 44, 34), 270, 90, fill=(180, 110, 20), width=5 * S)
    line(d, [(26, 34), (36, 34)], (180, 110, 20), 5)
    return img

def home():
    img, d = canvas(64, 64)
    poly(d, [(8, 32), (32, 10), (56, 32)], (230, 90, 70))
    poly(d, [(14, 30), (50, 30), (50, 56), (14, 56)], (250, 235, 200))
    poly(d, [(27, 40), (37, 40), (37, 56), (27, 56)], (150, 95, 50), width=2)
    return img

def bobber():
    img, d = canvas(48, 64)
    line(d, [(24, 4), (24, 14)], INK, 3)
    d.pieslice(box(8, 14, 40, 46), 180, 360, fill=(230, 50, 50))
    d.pieslice(box(8, 14, 40, 46), 0, 180, fill=(255, 255, 255))
    d.ellipse(box(8, 14, 40, 46), outline=INK, width=3 * S)
    line(d, [(9, 30), (39, 30)], INK, 2)
    line(d, [(24, 46), (24, 58)], INK, 4)
    d.arc(box(14, 18, 26, 30), 190, 260, fill=(255, 255, 255, 200), width=2 * S)
    return img

def player():
    # orange stick figure with a bucket hat; the rod hand is at (104, 92) of 120x180
    img, d = canvas(120, 180)
    orange = (245, 140, 40)
    w = 9
    line(d, [(48, 70), (48, 122)], orange, w)                       # body
    line(d, [(48, 122), (34, 172)], orange, w)                      # legs
    line(d, [(48, 122), (64, 150), (60, 172)], orange, w)
    line(d, [(48, 84), (78, 100), (104, 92)], orange, w)            # arm to rod
    line(d, [(48, 84), (70, 108), (100, 98)], orange, w)
    ell(d, (26, 22, 70, 66), orange, outline=orange, width=1)       # head
    ell(d, (32, 28, 64, 60), (255, 225, 190), outline=orange, width=1)
    d.ellipse(box(50, 38, 55, 44), fill=INK)
    d.ellipse(box(58, 38, 63, 44), fill=INK)
    d.arc(box(50, 44, 62, 54), 20, 160, fill=INK, width=2 * S)
    poly(d, [(22, 30), (74, 30), (66, 12), (32, 12)], (70, 120, 200), width=2.5)  # hat
    line(d, [(18, 30), (78, 30)], (50, 90, 160), 5)
    return img

save(book(), "ui/book.png", 96, 96)
save(hourglass(), "ui/hourglass.png", 96, 96)
save(plus(), "ui/plus.png", 64, 64)
save(coin(), "ui/coin.png", 64, 64)
save(home(), "ui/home.png", 64, 64)
save(bobber(), "ui/bobber.png", 48, 64)
save(player(), "player.png", 120, 180)
print("ok")
