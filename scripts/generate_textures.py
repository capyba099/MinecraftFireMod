#!/usr/bin/env python3
"""Generate realistic fire animation frames and charred block textures."""

import math
import os
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
TEXTURES = ROOT / "src/main/resources/assets/minecraftfiremod/textures/block"


def lerp(a, b, t):
    return a + (b - a) * t


def fire_color(t, flicker):
    """Map 0..1 to fire gradient: black -> red -> orange -> yellow -> white."""
    t = max(0.0, min(1.0, t + flicker))
    if t < 0.15:
        return (int(lerp(10, 40, t / 0.15)), 0, 0, int(lerp(0, 180, t / 0.15)))
    if t < 0.35:
        u = (t - 0.15) / 0.2
        return (int(lerp(40, 180, u)), int(lerp(0, 40, u)), 0, 255)
    if t < 0.6:
        u = (t - 0.35) / 0.25
        return (int(lerp(180, 255, u)), int(lerp(40, 140, u)), int(lerp(0, 20, u)), 255)
    if t < 0.85:
        u = (t - 0.6) / 0.25
        return (255, int(lerp(140, 220, u)), int(lerp(20, 80, u)), 255)
    u = (t - 0.85) / 0.15
    v = int(lerp(220, 255, u))
    return (v, v, int(lerp(80, 200, u)), int(lerp(200, 80, u)))


def generate_fire_frame(frame: int, total: int, size: int = 16) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    pixels = img.load()
    phase = (frame / total) * math.pi * 2
    center_x = size / 2

    for y in range(size):
        for x in range(size):
            nx = (x - center_x) / (size * 0.35)
            ny = 1.0 - y / (size - 1)
            wave = math.sin(nx * 2.5 + phase * 1.3) * 0.12 + math.sin(nx * 5.0 - phase * 0.7) * 0.06
            edge = abs(nx) + wave
            flame_body = ny - edge * ny * 0.85
            flicker = math.sin(phase + x * 0.4 + y * 0.25) * 0.08
            if flame_body > 0:
                intensity = flame_body + flicker
                r, g, b, a = fire_color(intensity, flicker * 0.5)
                if a > 0:
                    pixels[x, y] = (r, g, b, a)

    img = img.filter(ImageFilter.GaussianBlur(radius=0.4))
    return img


def generate_smolder_frame(frame: int, total: int, size: int = 16) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    phase = (frame / total) * math.pi * 2
    for i in range(6):
        cx = size // 2 + int(math.sin(phase + i) * 2)
        cy = size - 2 - (i % 3)
        r = 1 + (i % 2)
        gray = 40 + int(20 * math.sin(phase + i * 0.8))
        draw.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(gray, gray, gray, 180))
    return img


def generate_charred_texture(base_name: str, size: int = 16) -> Image.Image:
    random.seed(base_name)
    img = Image.new("RGBA", (size, size), (0, 0, 0, 255))
    pixels = img.load()
    for y in range(size):
        for x in range(size):
            n = random.random()
            if n < 0.05:
                c = (25, 22, 20, 255)
            elif n < 0.2:
                c = (35, 30, 28, 255)
            elif n < 0.5:
                c = (45, 38, 34, 255)
            else:
                c = (55, 48, 42, 255)
            if random.random() < 0.08:
                c = (c[0] + 8, c[1] + 4, c[2], 255)
            pixels[x, y] = c
    return img


def main():
    fire_dir = TEXTURES / "realistic_fire"
    fire_dir.mkdir(parents=True, exist_ok=True)

    frames = 16
    for i in range(frames):
        generate_fire_frame(i, frames).save(fire_dir / f"frame_{i:02d}.png")
        generate_smolder_frame(i, frames).save(fire_dir / f"smolder_{i:02d}.png")

    generate_fire_frame(0, 1).save(TEXTURES / "realistic_fire_0.png")

    charred_blocks = [
        "charred_oak_planks",
        "charred_oak_log",
        "charred_spruce_planks",
        "charred_birch_planks",
        "charred_generic",
    ]
    for name in charred_blocks:
        generate_charred_texture(name).save(TEXTURES / f"{name}.png")

    item_dir = ROOT / "src/main/resources/assets/minecraftfiremod/textures/item"
    item_dir.mkdir(parents=True, exist_ok=True)
    for item in ["charred_stick", "charred_coal", "charred_remains"]:
        generate_charred_texture(item).save(item_dir / f"{item}.png")

    icon = generate_fire_frame(4, 16, 128)
    icon_dir = ROOT / "src/main/resources/assets/minecraftfiremod"
    icon_dir.mkdir(parents=True, exist_ok=True)
    icon.save(icon_dir / "icon.png")
    print(f"Generated textures in {TEXTURES}")

if __name__ == "__main__":
    main()
