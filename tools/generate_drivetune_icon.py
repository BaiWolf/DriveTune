#!/usr/bin/env python3
"""Reproduce the independent DriveTune launcher assets (no third-party artwork)."""
from pathlib import Path
from math import hypot
import struct
import zlib

RES = Path(__file__).resolve().parents[1] / "app/src/main/res"
BG, TEAL, WHITE = (20, 39, 60, 255), (80, 214, 204, 255), (255, 255, 255, 255)


def vector(monochrome=False):
    accent = "#FFFFFF" if monochrome else "#50D6CC"
    return f'''<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:pathData="M54,24 A30,30 0,1 1,54,84 A30,30 0,1 1,54,24"
        android:fillColor="#00000000" android:strokeColor="{accent}" android:strokeWidth="6" />
    <path android:pathData="M29,48 L41,48 M67,48 L79,48 M54,70 L54,81"
        android:fillColor="#00000000" android:strokeColor="{accent}" android:strokeWidth="5" android:strokeLineCap="round" />
    <path android:pathData="M57,39 L57,62 A9,7 0,1 1,52,56 L52,41 L67,37 L67,45 Z" android:fillColor="#FFFFFF" />
</vector>
'''


def line_dist(x, y, ax, ay, bx, by):
    dx, dy = bx-ax, by-ay
    t = max(0, min(1, ((x-ax)*dx+(y-ay)*dy)/(dx*dx+dy*dy)))
    return hypot(x-ax-t*dx, y-ay-t*dy)


def pixel(x, y, round_icon):
    if round_icon and hypot(x-54, y-54) > 53:
        return (0, 0, 0, 0)
    if not round_icon and hypot(max(0, abs(x-54)-31), max(0, abs(y-54)-31)) > 23:
        return (0, 0, 0, 0)
    color = BG
    if abs(hypot(x-54, y-54)-30) <= 3 or min(line_dist(x,y,*p) for p in ((29,48,41,48),(67,48,79,48),(54,70,54,81))) <= 2.5:
        color = TEAL
    if ((x-48)/9)**2 + ((y-62)/7)**2 <= 1 or (52 <= x <= 57 and 40 <= y <= 62) or (52 <= x <= 67 and 41-(x-52)*4/15 <= y <= 49-(x-52)*4/15):
        color = WHITE
    return color


def chunk(kind, data):
    return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind+data))


def png(size, round_icon):
    rows = bytearray()
    for py in range(size):
        rows.append(0)
        for px in range(size):
            colors = [pixel((px+(sx+.5)/4)*108/size,(py+(sy+.5)/4)*108/size,round_icon) for sy in range(4) for sx in range(4)]
            rows.extend(round(sum(c[i] for c in colors)/16) for i in range(4))
    return b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB',size,size,8,6,0,0,0)) + chunk(b'IDAT', zlib.compress(rows,9)) + chunk(b'IEND',b'')


if __name__ == '__main__':
    for name, mono in [('launcher_foreground',False),('launcher_monochrome',True)]:
        (RES/'drawable'/f'{name}.xml').write_text(vector(mono), encoding='utf-8', newline='\n')
    for dpi, size in [('mdpi',48),('hdpi',72),('xhdpi',96),('xxhdpi',144),('xxxhdpi',192)]:
        for filename, round_icon in [('ic_launcher.png',False),('ic_launcher_round.png',True)]:
            (RES/f'mipmap-{dpi}'/filename).write_bytes(png(size,round_icon))
