#!/usr/bin/env python3
"""Generuje tekstury, dzwieki (.ogg) i resource pack dla modu Mroczne Swieta.
Wymaga: Pillow, numpy, ffmpeg (z libvorbis). Uruchom: python3 tools/generate_assets.py
"""
import json, math, os, random, subprocess, tempfile, wave
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/mroczne_swieta")
PACK = os.path.join(ROOT, "resourcepack/MroczneSwieta-ResourcePack")
rng = random.Random(1224)


def jitter(c, amt=8):
    return tuple(max(0, min(255, v + rng.randint(-amt, amt))) for v in c)


def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


# ------------------------------------------------------------------ ENTITY
FUR = (58, 38, 30)
FUR_DARK = (36, 24, 20)
COAT = (122, 16, 20)
COAT_DARK = (86, 10, 14)
TRIM = (222, 222, 214)
BLACK = (14, 12, 12)
GOLD = (190, 150, 40)
EYE = (255, 48, 28)


def faces(u, v, w, h, d):
    return {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }


def paint_box(img, u, v, w, h, d, fn):
    for name, (fx, fy, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                c = fn(name, x, y, fw, fh)
                if c is not None:
                    img.putpixel((fx + x, fy + y), c)


def make_krampus():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))

    def head(face, x, y, fw, fh):
        c = jitter(FUR_DARK, 7)
        if face == "front":
            if y == 3 and x in (1, 2, 5, 6):
                return EYE + (255,)
            if y == 2 and x in (1, 2, 5, 6):
                return BLACK + (255,)
            if y == 6:
                return (TRIM + (255,)) if x in (1, 3, 4, 6) else (BLACK + (255,))
            if y == 5 and x in (2, 3, 4, 5):
                return BLACK + (255,)
        return c + (255,)

    paint_box(img, 0, 0, 8, 8, 8, head)

    def hat(face, x, y, fw, fh):  # warstwa "hat": podarta czapka Mikolaja
        if face in ("top",):
            return jitter(COAT, 8) + (255,)
        if face == "bottom":
            return None
        if y <= 1:
            if face == "front" and x in (5, 6) and y == 1 and rng.random() < 0.6:
                return None  # dziura w czapce
            return jitter(COAT, 8) + (255,)
        if y == 2:
            return jitter(TRIM, 6) + (255,)
        return None

    paint_box(img, 32, 0, 8, 8, 8, hat)

    def body(face, x, y, fw, fh):
        if face in ("top", "bottom"):
            return jitter(COAT_DARK, 6) + (255,)
        if y >= fh - 2:
            return jitter(TRIM, 6) + (255,)
        if y == 8:
            if face == "front" and x in (3, 4):
                return GOLD + (255,)
            return BLACK + (255,)
        if face == "front" and x in (3, 4) and y < 8:
            return jitter(TRIM, 6) + (255,)  # bialy kozuch przodu
        return jitter(COAT, 9) + (255,)

    paint_box(img, 16, 16, 8, 12, 4, body)

    def arm(face, x, y, fw, fh):
        if face in ("top", "bottom"):
            return jitter(COAT_DARK, 6) + (255,)
        if y <= 7:
            return jitter(COAT, 9) + (255,)
        if y == 8:
            return jitter(TRIM, 6) + (255,)
        return jitter(FUR_DARK, 6) + (255,)  # lapy

    paint_box(img, 40, 16, 4, 12, 4, arm)
    paint_box(img, 32, 48, 4, 12, 4, arm)

    def leg(face, x, y, fw, fh):
        if face in ("top", "bottom"):
            return jitter(BLACK, 4) + (255,)
        if y >= 8:
            return jitter(BLACK, 6) + (255,)  # buty
        return jitter(FUR, 8) + (255,)

    paint_box(img, 0, 16, 4, 12, 4, leg)
    paint_box(img, 16, 48, 4, 12, 4, leg)
    save(img, os.path.join(ASSETS, "textures/entity/krampus.png"))


# ------------------------------------------------------------------ ITEMS
def make_candy_cane():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pts = [(4, 14), (4, 13), (4, 12), (4, 11), (4, 10), (4, 9), (4, 8), (4, 7), (4, 6),
           (5, 5), (6, 4), (7, 4), (8, 4), (9, 5), (10, 6), (10, 7), (10, 8)]
    mask = set()
    for i, (x, y) in enumerate(pts):
        col = (206, 24, 32) if (i // 2) % 2 == 0 else (240, 240, 236)
        for dx in (0, 1):
            mask.add((x + dx, y))
            img.putpixel((x + dx, y), col + (255,))
    # ciemny obrys
    for (x, y) in list(mask):
        for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if 0 <= nx < 16 and 0 <= ny < 16 and (nx, ny) not in mask:
                img.putpixel((nx, ny), (48, 8, 12, 255))
    # przeklenstwo: krew kapie z haka, zielone "oko" na lasce
    for y in (9, 10, 11):
        img.putpixel((10, y), (120, 8, 12, 255))
    img.putpixel((11, 8), (120, 8, 12, 255))
    img.putpixel((4, 10), (60, 255, 90, 255))
    save(img, os.path.join(ASSETS, "textures/item/cursed_candy_cane.png"))


def make_rod():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    brown, dark = (96, 62, 38), (58, 36, 22)
    for i in range(13):
        x, y = 2 + i, 14 - i
        img.putpixel((x, y), brown + (255,))
        if i % 3 == 0:
            img.putpixel((x + 1, y), dark + (255,))
    # galazki na koncu
    for (x, y) in [(11, 2), (12, 1), (13, 2), (14, 3), (12, 4), (14, 1), (13, 4)]:
        img.putpixel((x, y), jitter(brown, 10) + (255,))
    # czerwona wstazka
    for (x, y) in [(6, 10), (7, 10), (6, 9), (7, 9), (5, 11), (8, 8)]:
        img.putpixel((x, y), (190, 20, 26, 255))
    save(img, os.path.join(ASSETS, "textures/item/krampus_rod.png"))


# ------------------------------------------------------------------ BLOCK
def make_present():
    paper, ribbon = (118, 14, 20), (18, 14, 14)
    side = Image.new("RGBA", (16, 16))
    top = Image.new("RGBA", (16, 16))
    bottom = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            side.putpixel((x, y), jitter(paper, 8) + (255,))
            top.putpixel((x, y), jitter(paper, 8) + (255,))
            bottom.putpixel((x, y), jitter((70, 8, 12), 5) + (255,))
    for y in range(16):                       # wstazka
        for x in (7, 8):
            side.putpixel((x, y), ribbon + (255,))
    for y in range(16):
        for x in (7, 8):
            top.putpixel((x, y), ribbon + (255,))
    for x in range(16):
        for y in (7, 8):
            top.putpixel((x, y), ribbon + (255,))
    for (x, y) in [(5, 5), (6, 5), (9, 5), (10, 5), (5, 6), (10, 6), (6, 9), (9, 9), (5, 10), (10, 10), (6, 10), (9, 10)]:
        top.putpixel((x, y), (40, 6, 10, 255))   # kokarda
    top.putpixel((7, 7), (60, 255, 90, 255))     # zielone oko
    top.putpixel((8, 8), (60, 255, 90, 255))
    for (x, y) in [(3, 4), (4, 4), (11, 11), (12, 11)]:  # szparki-oczy na boku
        side.putpixel((x, y), (255, 210, 60, 255))
    save(side, os.path.join(ASSETS, "textures/block/cursed_present_side.png"))
    save(top, os.path.join(ASSETS, "textures/block/cursed_present_top.png"))
    save(bottom, os.path.join(ASSETS, "textures/block/cursed_present_bottom.png"))


def make_icon(path, size):
    img = Image.new("RGBA", (size, size), (14, 10, 22, 255))
    d = ImageDraw.Draw(img)
    for i in range(size):
        d.line([(0, i), (size, i)], fill=(14 + i * 40 // size, 10, 22 + i * 20 // size, 255))
    s = size / 64
    d.ellipse([12 * s, 38 * s, 52 * s, 78 * s], fill=(230, 235, 245, 255))        # sniezny pagorek
    d.polygon([(22 * s, 40 * s), (32 * s, 8 * s), (42 * s, 40 * s)], fill=(150, 14, 20, 255))  # czapka
    d.rectangle([20 * s, 38 * s, 44 * s, 44 * s], fill=(230, 230, 224, 255))
    d.ellipse([30 * s, 4 * s, 36 * s, 10 * s], fill=(230, 230, 224, 255))
    d.ellipse([25 * s, 47 * s, 30 * s, 52 * s], fill=(255, 48, 28, 255))           # oczy
    d.ellipse([34 * s, 47 * s, 39 * s, 52 * s], fill=(255, 48, 28, 255))
    save(img, path)


# ------------------------------------------------------------------ SOUNDS
SR = 44100


def lowpass(x, fc):
    a = 1.0 - math.exp(-2.0 * math.pi * fc / SR)
    out = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc += a * (v - acc)
        out[i] = acc
    return out


def echo(x, delays=(0.11, 0.23, 0.37), gains=(0.45, 0.3, 0.2)):
    out = np.pad(x, (0, int(SR * max(delays))))
    for d, g in zip(delays, gains):
        n = int(SR * d)
        out[n:n + len(x)] += x * g
    return out


def write_ogg(name, data):
    data = np.asarray(data, dtype=np.float64)
    data = data / (np.max(np.abs(data)) or 1.0) * 0.89
    pcm = (data * 32767).astype(np.int16)
    out = os.path.join(ASSETS, "sounds", name + ".ogg")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        wav = os.path.join(tmp, name + ".wav")
        with wave.open(wav, "wb") as w:
            w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
            w.writeframes(pcm.tobytes())
        for codec in (["-c:a", "libvorbis", "-q:a", "4"], ["-c:a", "vorbis", "-strict", "-2"]):
            r = subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-ac", "1", *codec, out])
            if r.returncode == 0:
                return
    raise RuntimeError("ffmpeg nie potrafi zakodowac Vorbis")


def bell_hit(freq, dur, amp):
    t = np.arange(int(SR * dur)) / SR
    s = np.zeros_like(t)
    for ratio, a, dec in [(1, 1.0, 4.0), (2.76, 0.6, 6.0), (5.4, 0.35, 9.0), (8.93, 0.2, 12.0)]:
        s += a * np.sin(2 * np.pi * freq * ratio * t) * np.exp(-dec * t)
    return amp * s * (1 - np.exp(-t * 900))


def make_bells():
    total = np.zeros(int(SR * 3.8))
    onsets = [0.0, 0.17, 0.33, 0.52, 0.61, 0.97, 1.31, 1.44, 1.93, 2.35]
    for i, t0 in enumerate(onsets):
        f = rng.choice([2093, 2349, 2637, 3136]) * (1 + rng.uniform(-0.03, 0.03))
        hit = bell_hit(f, 1.4, 1.0 - i * 0.07)
        n = int(SR * t0)
        total[n:n + len(hit)] += hit
    # powolne "rozstrojenie": pitch opada w czasie
    t = np.arange(len(total)) / SR
    warped = np.interp(t * (1 - 0.14 * t / t[-1]), t, total)
    return echo(lowpass(warped, 7000))


def make_ambient():
    dur = 1.8
    t = np.arange(int(SR * dur)) / SR
    f0 = 46 * (1 + 0.05 * np.sin(2 * np.pi * 5 * t)) * (1 + 0.35 * np.exp(-t * 2.0))
    phase = np.cumsum(2 * np.pi * f0 / SR)
    saw = 2 * ((phase / (2 * np.pi)) % 1) - 1
    growl = saw * (0.6 + 0.4 * np.sin(2 * np.pi * 27 * t))
    noise = lowpass(np.random.default_rng(3).normal(size=len(t)), 900)
    sig = lowpass(growl, 520) * 0.9 + noise * 0.35
    return sig * np.sin(np.pi * t / dur) ** 1.4


def make_hurt():
    dur = 0.7
    t = np.arange(int(SR * dur)) / SR
    f = 430 * np.exp(-t * 2.2) + 120
    phase = np.cumsum(2 * np.pi * f / SR)
    sig = np.sign(np.sin(phase)) * 0.4 + (2 * ((phase / (2 * np.pi)) % 1) - 1) * 0.6
    sig += 0.5 * np.random.default_rng(4).normal(size=len(t)) * np.exp(-t * 9)
    sig = np.tanh(2.5 * lowpass(sig, 3200))
    return sig * np.exp(-t * 4.0) * (1 - np.exp(-t * 400))


def make_scare():
    dur = 2.4
    t = np.arange(int(SR * dur)) / SR
    swell = np.clip(t / 1.2, 0, 1) ** 2
    sig = np.zeros_like(t)
    for f in (392.0, 415.3, 587.3, 622.3):         # klaster dysonansowy
        sig += np.sin(2 * np.pi * f * t * (1 + 0.01 * np.sin(2 * np.pi * 6 * t)))
    sig *= swell * (t < 1.2)
    n = int(SR * 1.2)
    boom_t = np.arange(len(t) - n) / SR
    boom = np.sin(2 * np.pi * 55 * boom_t) * np.exp(-boom_t * 3.5)
    boom += 0.9 * np.random.default_rng(5).normal(size=len(boom_t)) * np.exp(-boom_t * 12)
    boom += 0.5 * bell_hit(1180, dur - 1.2, 1.0)[: len(boom_t)]
    sig[n:] += boom * 2.2
    return echo(sig, (0.09, 0.2), (0.35, 0.2))


# ------------------------------------------------------------------ RESOURCE PACK
def pack_colormaps():
    def grad(path, c_cold, c_warm, c_dry):
        img = Image.new("RGB", (256, 256))
        for y in range(256):
            for x in range(256):
                tx, ty = x / 255.0, y / 255.0
                # x: 0 = cieplo, 1 = zimno; y: 0 = wilgotno, 1 = sucho
                c = [c_warm[i] * (1 - tx) + c_cold[i] * tx for i in range(3)]
                c = [c[i] * (1 - ty * 0.5) + c_dry[i] * ty * 0.5 for i in range(3)]
                img.putpixel((x, y), tuple(int(v) for v in c))
        save(img, path)

    base = os.path.join(PACK, "assets/minecraft/textures/colormap")
    grad(os.path.join(base, "grass.png"), (150, 168, 176), (112, 120, 78), (96, 84, 70))
    grad(os.path.join(base, "foliage.png"), (66, 74, 62), (96, 34, 30), (80, 44, 34))
    grad(os.path.join(base, "dry_foliage.png"), (90, 60, 50), (110, 50, 36), (88, 56, 40))


def pack_snow():
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            v = rng.randint(-7, 4)
            img.putpixel((x, y), (228 + v, 232 + v, 244 + v // 2, 255))
    for _ in range(5):                                   # krew na sniegu
        x, y = rng.randint(0, 15), rng.randint(0, 15)
        img.putpixel((x, y), (150, 24, 30, 255))
        if x < 15:
            img.putpixel((x + 1, y), (170, 40, 44, 255))
    save(img, os.path.join(PACK, "assets/minecraft/textures/block/snow.png"))


SPLASHES = [
    "Ho ho ho... nie odwracaj się!", "Krampus widzi, kiedy śpisz!", "Kto zjadł pierniczka z piwnicy?",
    "Dzwoneczki za plecami!", "Lista niegrzecznych jest długa.", "Wesołych... Świąt?",
    "Nie otwieraj prezentu!", "Cicha noc. Zbyt cicha.", "Śnieg jest dziś czerwony!",
    "To nie jest renifer.", "Coś puka w komin.", "Jingle hells!",
    "Mikołaj ma dziś wolne. Krampus nie.", "Węgiel w skarpecie? Szczęściarz.",
    "Choinka patrzy.", "Opłatek smakuje jakoś inaczej.", "Pod choinką coś oddycha.",
    "Wigilia z dodatkowym nakryciem...", "Nie ufaj bałwanowi!", "Merry Screamas!",
    "Krampus is coming to town!", "Don't look at the star on the tree.",
]

LANG_PL = {
    "item.minecraft.coal": "Węgiel (z listy niegrzecznych)",
    "item.minecraft.cookie": "Pierniczek z nieznanego źródła",
    "item.minecraft.snowball": "Kulka śniegu (nie pytaj, skąd ta czerwień)",
    "block.minecraft.snow_block": "Zimny, cichy śnieg",
    "block.minecraft.carved_pumpkin": "Wpatrzona dynia",
    "block.minecraft.spruce_sapling": "Sadzonka przyszłej choinki",
}
LANG_EN = {
    "item.minecraft.coal": "Coal (naughty list edition)",
    "item.minecraft.cookie": "Gingerbread of Unknown Origin",
    "item.minecraft.snowball": "Snowball (don't ask about the red)",
    "block.minecraft.snow_block": "Cold, Quiet Snow",
    "block.minecraft.carved_pumpkin": "Staring Pumpkin",
    "block.minecraft.spruce_sapling": "Future Christmas Tree",
}


def build_pack():
    os.makedirs(PACK, exist_ok=True)
    with open(os.path.join(PACK, "pack.mcmeta"), "w", encoding="utf-8") as f:
        json.dump({"pack": {
            "description": "§4Mroczne Święta §r- świąteczny horror (1.21.11)",
            "min_format": [75, 0], "max_format": [75, 0]}}, f, ensure_ascii=False, indent=2)
    make_icon(os.path.join(PACK, "pack.png"), 64)
    pack_colormaps()
    pack_snow()
    tdir = os.path.join(PACK, "assets/minecraft/texts")
    os.makedirs(tdir, exist_ok=True)
    with open(os.path.join(tdir, "splashes.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(SPLASHES) + "\n")
    ldir = os.path.join(PACK, "assets/minecraft/lang")
    os.makedirs(ldir, exist_ok=True)
    for name, data in (("pl_pl.json", LANG_PL), ("en_us.json", LANG_EN)):
        with open(os.path.join(ldir, name), "w", encoding="utf-8") as f:
            json.dump(data, f, ensure_ascii=False, indent=2)


if __name__ == "__main__":
    make_krampus(); make_candy_cane(); make_rod(); make_present()
    make_icon(os.path.join(ASSETS, "icon.png"), 128)
    write_ogg("bells", make_bells())
    write_ogg("krampus_ambient", make_ambient())
    write_ogg("krampus_hurt", make_hurt())
    write_ogg("present_scare", make_scare())
    build_pack()
    print("Gotowe.")
