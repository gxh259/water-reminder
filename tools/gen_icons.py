#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Generate cute illustration-style launcher & notification icons (stdlib only)."""
import os
import math
import struct
import zlib

ROOT = os.path.dirname(os.path.abspath(__file__))
PROJ = os.path.dirname(ROOT)
RES = os.path.join(PROJ, "res")


def chunk(tag, data):
    return struct.pack(">I", len(data)) + tag + data + struct.pack(
        ">I", zlib.crc32(tag + data) & 0xFFFFFFFF)


def write_png(path, size, pixels):
    raw = bytearray()
    stride = size * 4
    for y in range(size):
        raw.append(0)
        raw.extend(pixels[y * stride:(y + 1) * stride])
    data = b"\x89PNG\r\n\x1a\n"
    data += chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0))
    data += chunk(b"IDAT", zlib.compress(bytes(raw), 9))
    data += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(data)


def drop(x, y):
    """Teardrop silhouette in the icon's local 0..1 space."""
    if y < 0.10 or y > 0.92:
        return False
    if y >= 0.55:
        return (x - 0.5) ** 2 + (y - 0.60) ** 2 <= 0.34 ** 2
    t = (y - 0.10) / 0.45
    return abs(x - 0.5) <= 0.34 * (t ** 0.62)


def inside(x, y):
    return drop((x - 0.11) / 0.78, (y - 0.11) / 0.78)


def coverage(cx, cy, size, fn):
    hit = 0
    for sy in range(3):
        for sx in range(3):
            x = (cx + (sx + 0.5) / 3) / size
            y = (cy + (sy + 0.5) / 3) / size
            if fn(x, y):
                hit += 1
    return hit / 9.0


def ellipse(x, y, cx, cy, rx, ry):
    return ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0


def face_part(hx, hy):
    """Return 'eye' / 'blush' / 'mouth' / None in drop-local coordinates."""
    if ellipse(hx, hy, 0.41, 0.55, 0.050, 0.070) or \
       ellipse(hx, hy, 0.59, 0.55, 0.050, 0.070):
        return "eye"
    if ellipse(hx, hy, 0.30, 0.665, 0.055, 0.038) or \
       ellipse(hx, hy, 0.70, 0.665, 0.055, 0.038):
        return "blush"
    v = ((hx - 0.5) / 0.080) ** 2 + ((hy - 0.700) / 0.050) ** 2
    if 0.45 < v < 1.15 and hy >= 0.700:
        return "mouth"
    return None


def make(path, size, launcher):
    px = bytearray(size * size * 4)
    for cy in range(size):
        for cx in range(size):
            nx = (cx + 0.5) / size
            ny = (cy + 0.5) / size
            i = (cy * size + cx) * 4
            a = coverage(cx, cy, size, inside)
            hx, hy = (nx - 0.11) / 0.78, (ny - 0.11) / 0.78
            part = face_part(hx, hy) if a > 0.35 else None

            if launcher:
                r = 0.22
                dx = max(abs(nx - 0.5) - (0.5 - r), 0.0)
                dy = max(abs(ny - 0.5) - (0.5 - r), 0.0)
                if dx * dx + dy * dy > r * r:
                    continue
                # background: blue gradient + soft glow
                t = ny
                red = int(0x57 + (0x2F - 0x57) * t)
                green = int(0xC6 + (0x8F - 0xC6) * t)
                blue = int(0xF2 + (0xD1 - 0xF2) * t)
                glow = max(0.0, 1 - math.hypot(nx - 0.28, ny - 0.22) / 0.75) * 0.16
                red = min(255, int(red + 255 * glow))
                green = min(255, int(green + 255 * glow))
                blue = min(255, int(blue + 255 * glow))
                # decorative bubbles
                for bx, by, br in ((0.18, 0.72, 0.030), (0.84, 0.30, 0.022), (0.80, 0.80, 0.018)):
                    if (nx - bx) ** 2 + (ny - by) ** 2 < br * br:
                        red, green, blue = min(255, red + 45), min(255, green + 40), min(255, blue + 30)
                if a <= 0.02:
                    px[i], px[i + 1], px[i + 2], px[i + 3] = red, green, blue, 255
                    continue
                # drop body: pale blue vertical gradient
                dt = min(1.0, max(0.0, (hy - 0.10) / 0.82))
                dr = int(0xF2 + (0xA8 - 0xF2) * dt)
                dg = int(0xFC + (0xDC - 0xFC) * dt)
                db = int(0xFF + (0xF5 - 0xFF) * dt)
                if part == "eye":
                    dr, dg, db = 0x2B, 0x4A, 0x63
                elif part == "blush":
                    dr, dg, db = 0xF5, 0x8F, 0xA8
                elif part == "mouth":
                    dr, dg, db = 0x2B, 0x4A, 0x63
                elif ellipse(hx, hy, 0.36, 0.42, 0.045, 0.090):
                    dr, dg, db = 0xFF, 0xFF, 0xFF
                px[i] = int(red * (1 - a) + dr * a)
                px[i + 1] = int(green * (1 - a) + dg * a)
                px[i + 2] = int(blue * (1 - a) + db * a)
                px[i + 3] = 255
            else:
                # notification icon: white silhouette with eyes/mouth cut out
                alpha = a
                if part in ("eye", "mouth"):
                    alpha = 0.0
                px[i], px[i + 1], px[i + 2] = 255, 255, 255
                px[i + 3] = int(255 * alpha)
    write_png(path, size, px)


def main():
    densities = [("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)]
    for name, scale in densities:
        make(os.path.join(RES, "mipmap-" + name, "ic_launcher.png"), int(48 * scale), True)
        make(os.path.join(RES, "drawable-" + name, "ic_stat_water.png"), int(24 * scale), False)
    print("cute icons generated")


if __name__ == "__main__":
    main()
