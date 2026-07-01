#!/usr/bin/env python3
"""Generate fire, charred, ash textures and JSON assets."""

import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/minecraftfiremod"
TEXTURES = ASSETS / "textures"
BLOCK_TEXTURES = TEXTURES / "block"
ITEM_TEXTURES = TEXTURES / "item"
MODELS = ASSETS / "models/block"
ITEM_MODELS = ASSETS / "models/item"
BLOCKSTATES = ASSETS / "blockstates"
LANG_EN = ASSETS / "lang/en_us.json"
LANG_RU = ASSETS / "lang/ru_ru.json"
FLAMMABLE = json.loads((Path(__file__).parent / "flammable_blocks.json").read_text())


def lerp(a, b, t):
    return a + (b - a) * t


def wood_tint(name: str) -> tuple[int, int, int]:
    if "spruce" in name:
        return (86, 66, 42)
    if "birch" in name:
        return (196, 179, 123)
    if "jungle" in name:
        return (153, 121, 71)
    if "acacia" in name:
        return (168, 90, 50)
    if "dark_oak" in name:
        return (60, 46, 26)
    if "mangrove" in name:
        return (114, 44, 44)
    if "cherry" in name:
        return (226, 170, 154)
    if "bamboo" in name:
        return (143, 119, 72)
    if "crimson" in name:
        return (122, 42, 58)
    if "warped" in name:
        return (43, 104, 99)
    if "wool" in name or "carpet" in name:
        color = name.split("_")[0]
        palette = {
            "white": (220, 220, 220), "orange": (216, 127, 51), "magenta": (178, 76, 216),
            "light_blue": (102, 153, 216), "yellow": (229, 229, 51), "lime": (127, 204, 25),
            "pink": (242, 127, 165), "gray": (76, 76, 76), "light_gray": (153, 153, 153),
            "cyan": (76, 127, 153), "purple": (127, 63, 178), "blue": (51, 76, 178),
            "brown": (102, 76, 51), "green": (127, 178, 51), "red": (153, 51, 51),
            "black": (25, 25, 25),
        }
        return palette.get(color, (120, 120, 120))
    return (143, 118, 78)


def fire_color(t, flicker):
    t = max(0.0, min(1.0, t + flicker))
    if t < 0.12:
        return (int(lerp(8, 35, t / 0.12)), 0, 0, int(lerp(0, 200, t / 0.12)))
    if t < 0.3:
        u = (t - 0.12) / 0.18
        return (int(lerp(35, 190, u)), int(lerp(0, 35, u)), 0, 255)
    if t < 0.55:
        u = (t - 0.3) / 0.25
        return (int(lerp(190, 255, u)), int(lerp(35, 150, u)), int(lerp(0, 30, u)), 255)
    if t < 0.8:
        u = (t - 0.55) / 0.25
        return (255, int(lerp(150, 230, u)), int(lerp(30, 100, u)), 255)
    u = (t - 0.8) / 0.2
    v = int(lerp(230, 255, u))
    return (v, v, int(lerp(100, 210, u)), int(lerp(220, 60, u)))


def generate_fire_frame(frame: int, total: int, size: int = 32) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    pixels = img.load()
    phase = (frame / total) * math.pi * 2
    center_x = size / 2
    for y in range(size):
        for x in range(size):
            nx = (x - center_x) / (size * 0.32)
            ny = 1.0 - y / max(1, size - 1)
            wave = (
                math.sin(nx * 2.8 + phase * 1.4) * 0.14
                + math.sin(nx * 6.0 - phase * 0.9) * 0.07
                + math.sin((nx + ny) * 4.0 + phase) * 0.05
            )
            edge = abs(nx) + wave
            flame_body = ny - edge * ny * 0.82
            flicker = math.sin(phase + x * 0.35 + y * 0.22) * 0.1
            if flame_body > 0:
                intensity = flame_body + flicker
                r, g, b, a = fire_color(intensity, flicker * 0.45)
                if a > 0:
                    pixels[x, y] = (r, g, b, a)
    return img.filter(ImageFilter.GaussianBlur(radius=0.55))


def generate_smolder_frame(frame: int, total: int, size: int = 32) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    phase = (frame / total) * math.pi * 2
    for i in range(10):
        cx = size // 2 + int(math.sin(phase + i * 0.7) * 4)
        cy = size - 3 - (i % 4)
        r = 1 + (i % 3)
        gray = 35 + int(25 * math.sin(phase + i * 0.9))
        draw.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(gray, gray - 5, gray - 8, 190))
    return img


def generate_charred_texture(source_name: str, size: int = 16) -> Image.Image:
    random.seed(source_name)
    base = wood_tint(source_name)
    img = Image.new("RGBA", (size, size), (0, 0, 0, 255))
    pixels = img.load()
    for y in range(size):
        for x in range(size):
            n = random.random()
            darken = 0.18 + random.random() * 0.12
            r = max(8, int(base[0] * darken))
            g = max(6, int(base[1] * darken))
            b = max(4, int(base[2] * darken))
            if n < 0.08:
                r, g, b = r // 2, g // 2, b // 2
            elif n > 0.92:
                r, g, b = min(255, r + 12), min(255, g + 6), b
            if random.random() < 0.06:
                r, g, b = 20, 18, 16
            pixels[x, y] = (r, g, b, 255)
    return img


def generate_ash_texture(size: int = 16) -> Image.Image:
    random.seed(777)
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    pixels = img.load()
    for y in range(size):
        for x in range(size):
            n = random.random()
            if n < 0.15:
                pixels[x, y] = (0, 0, 0, 0)
            else:
                gray = 120 + int(random.random() * 50)
                alpha = 180 + int(random.random() * 75)
                if random.random() < 0.05:
                    gray += 40
                pixels[x, y] = (gray, gray - 5, gray - 10, alpha)
    return img.filter(ImageFilter.GaussianBlur(radius=0.2))


def generate_ash_particle(size: int = 8) -> Image.Image:
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.ellipse((1, 1, size - 1, size - 1), fill=(150, 145, 140, 220))
    return img


def model_parent(name: str) -> str:
    if "stairs" in name:
        return "minecraft:block/stairs"
    if "slab" in name:
        return "minecraft:block/slab"
    if "fence_gate" in name:
        return "minecraft:block/template_fence_gate"
    if "fence" in name:
        return "minecraft:block/fence_inventory"
    if any(k in name for k in ("log", "stem", "hyphae", "bamboo_block")) and "stripped" in name or any(
        k in name for k in ("log", "stem", "hyphae", "bamboo_block")
    ):
        if "planks" not in name and "mosaic" not in name:
            return "minecraft:block/cube_column"
    return "minecraft:block/cube_all"


def model_texture_key(parent: str) -> str:
    if parent == "minecraft:block/cube_column":
        return "side"
    if parent == "minecraft:block/stairs":
        return "bottom"
    if parent == "minecraft:block/slab":
        return "bottom"
    if parent == "minecraft:block/template_fence_gate":
        return "texture"
    if parent == "minecraft:block/fence_inventory":
        return "texture"
    return "all"


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    fire_dir = BLOCK_TEXTURES / "realistic_fire"
    fire_dir.mkdir(parents=True, exist_ok=True)
    frames = 32
    for i in range(frames):
        generate_fire_frame(i, frames, 32).save(fire_dir / f"frame_{i:02d}.png")
        generate_smolder_frame(i, frames, 32).save(fire_dir / f"smolder_{i:02d}.png")

    generate_ash_texture(16).save(BLOCK_TEXTURES / "ash.png")
    generate_ash_texture(16).save(BLOCK_TEXTURES / "ash_layer.png")
    particle_dir = TEXTURES / "particle"
    particle_dir.mkdir(parents=True, exist_ok=True)
    generate_ash_particle(8).save(particle_dir / "ash_particle.png")

    charred_dir = BLOCK_TEXTURES / "charred"
    charred_dir.mkdir(parents=True, exist_ok=True)
    registry = []

    for source in FLAMMABLE:
        char_name = f"charred_{source}"
        tex_path = f"minecraftfiremod:block/charred/{source}"
        generate_charred_texture(source).save(charred_dir / f"{source}.png")

        parent = model_parent(source)
        tex_key = model_texture_key(parent)
        textures = {tex_key: tex_path}
        if parent == "minecraft:block/cube_column":
            textures["end"] = tex_path
            textures["side"] = tex_path

        write_json(MODELS / f"{char_name}.json", {"parent": parent, "textures": textures})
        write_json(ITEM_MODELS / f"{char_name}.json", {"parent": f"minecraftfiremod:block/{char_name}"})
        write_json(BLOCKSTATES / f"{char_name}.json", {"variants": {"": {"model": f"minecraftfiremod:block/{char_name}"}}})
        registry.append({"source": source, "charred": char_name})

    write_json(ROOT / "src/main/resources/data/minecraftfiremod/charred_registry.json", {"entries": registry})

    # Fire models (32 frames)
    for i in range(frames):
        for prefix, folder in [("realistic_fire", "realistic_fire/frame"), ("realistic_fire_smolder", "realistic_fire/smolder")]:
            write_json(MODELS / f"{prefix}_{i}.json", {
                "parent": "minecraft:block/template_fire_floor",
                "textures": {"fire": f"minecraftfiremod:block/{folder}_{i:02d}"},
            })

    # Ash models
    write_json(MODELS / "ash.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "minecraftfiremod:block/ash"}})
    write_json(MODELS / "ash_layer.json", {"parent": "minecraft:block/snow_height2", "textures": {"texture": "minecraftfiremod:block/ash_layer"}})
    write_json(ITEM_MODELS / "ash.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "minecraftfiremod:item/ash"}})
    generate_ash_texture(16).save(ITEM_TEXTURES / "ash.png")
    write_json(BLOCKSTATES / "ash.json", {"variants": {"": {"model": "minecraftfiremod:block/ash"}}})
    write_json(BLOCKSTATES / "ash_layer.json", {
        "variants": {f"layers={i}": {"model": f"minecraftfiremod:block/ash_layer_{i}"} for i in range(1, 9)}
    })
    for i in range(1, 9):
        write_json(MODELS / f"ash_layer_{i}.json", {
            "parent": f"minecraft:block/snow_height{i}",
            "textures": {"texture": "minecraftfiremod:block/ash_layer"},
        })

    # Fire blockstate (32 frames x 3 stages)
    multipart = []
    for stage in range(3):
        folder = "realistic_fire_smolder" if stage == 0 else "realistic_fire"
        for frame in range(frames):
            multipart.append({
                "when": {"stage": str(stage), "frame": str(frame)},
                "apply": {"model": f"minecraftfiremod:block/{folder}_{frame}"},
            })
    write_json(BLOCKSTATES / "realistic_fire.json", {"multipart": multipart})

    icon = generate_fire_frame(8, frames, 128)
    icon.save(ASSETS / "icon.png")

    en = {
        "block.minecraftfiremod.realistic_fire": "Realistic Fire",
        "block.minecraftfiremod.ash": "Ash Pile",
        "block.minecraftfiremod.ash_layer": "Ash Layer",
        "item.minecraftfiremod.ash": "Ash",
        "item.minecraftfiremod.charred_stick": "Charred Stick",
        "item.minecraftfiremod.charred_coal": "Charred Coal",
        "item.minecraftfiremod.charred_remains": "Charred Remains",
        "particle.minecraftfiremod.ash": "Ash",
    }
    ru = {
        "block.minecraftfiremod.realistic_fire": "Реалистичный огонь",
        "block.minecraftfiremod.ash": "Куча пепла",
        "block.minecraftfiremod.ash_layer": "Слой пепла",
        "item.minecraftfiremod.ash": "Пепел",
        "item.minecraftfiremod.charred_stick": "Обугленная палка",
        "item.minecraftfiremod.charred_coal": "Обугленный уголь",
        "item.minecraftfiremod.charred_remains": "Обугленные остатки",
        "particle.minecraftfiremod.ash": "Пепел",
    }
    for entry in registry:
        source = entry["source"].replace("_", " ").title()
        char_name = entry["charred"]
        en[f"block.minecraftfiremod.{char_name}"] = f"Charred {source}"
        ru[f"block.minecraftfiremod.{char_name}"] = f"Обугленный блок ({source.replace('_', ' ')})"

    write_json(LANG_EN, en)
    write_json(LANG_RU, ru)
    print(f"Generated {len(registry)} charred blocks, {frames} fire frames, ash assets")


if __name__ == "__main__":
    main()
