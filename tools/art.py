#!/usr/bin/env python3
"""Makes the mod's textures and models. Textures are 16 by 16 pixels, in Minecraft's own colours. Needs Pillow.

Usage: python3 tools/art.py      (writes into src/main/resources, and the results are committed)
"""
import json
import random
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/evolutioncraft"

STONE = ["#686868", "#747474", "#7f7f7f", "#8f8f8f"]
FLINT = ["#222020", "#2e2d2d", "#3d3c3c", "#565656"]
BARK = ["#4c3d26", "#5f4a2b", "#745a36", "#917142"]
OCHRE = ["#7f3e2c", "#8e4631", "#a8502f", "#bf6721"]
SOOT = ["#151515", "#1f1e1e", "#2b2723", "#33302c", "#422e1f"]
STRAW = ["#6a5423", "#8c7330", "#ab903d", "#c4a94c", "#d9c268"]
REED = ["#64512a", "#7d6733", "#94803f", "#ab954e", "#c3ad63"]
CHALK = ["#a39c8c", "#b3ac9b", "#c2bbaa", "#cfc9b9"]
ASH = ["#33302d", "#403c39", "#4f4b47", "#625d58"]
CHARRED = ["#0f0d0c", "#181513", "#221d1a", "#2f2823"]
GLOW = ["#5a1a0b", "#9a2f0c", "#d8590f", "#f58a1f", "#ffc24a"]
HIDE = ["#4f331c", "#654326", "#7b5230", "#8f6440"]
FUR = ["#8d7757", "#ab9470", "#c9b48f", "#e0cfae"]

# The letters in the drawings of stone tools, from the outline to the light on the sharp edge
KNAPPED = {"o": "#0e0e0e", "d": "#222020", "m": "#2e2d2d", "n": "#3d3c3c", "l": "#565656", "h": "#7f7f7f", "w": "#b4b4b4"}


# Textures

def rgba(colour):
    return tuple(int(colour[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def grain(name, palette, seed, stretch=1):
    """A block surface that tiles: random patches of colour. Stretch makes them longer sideways, 0 gives fine grains."""
    dice = random.Random(seed)
    raw = [[dice.random() for _ in range(16)] for _ in range(16)]
    near = [(dx, dy) for dx in range(-stretch, stretch + 1) for dy in (0, 1)]
    smooth = [[sum(raw[(y + dy) % 16][(x + dx) % 16] for dx, dy in near) for x in range(16)] for y in range(16)]
    ranked = sorted(value for row in smooth for value in row)
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            share = ranked.index(smooth[y][x]) / 256
            image.putpixel((x, y), rgba(palette[int(share * len(palette))]))
    save_texture(f"block/{name}", image)


def straw(name, palette, seed):
    """Two layers of straws that hang down. The ragged ends of each layer throw a shadow on the one below it."""
    dice = random.Random(seed)
    image = Image.new("RGBA", (16, 16))
    layers = [[(dice.choice([3, 3, 4] if x % 2 else [1, 2, 2]), dice.randrange(3)) for x in range(16)] for _ in range(2)]
    for top, layer in zip((0, 8), layers):
        for x, (shade, longer) in enumerate(layer):
            for y in range(top + 3, top + 8):
                image.putpixel((x, y), rgba(palette[max(1, shade - (dice.random() < 0.15))]))
    for top, layer, below in zip((0, 8), layers, reversed(layers)):
        for x, (shade, longer) in enumerate(layer):
            end = top + 8 + longer
            for y in range(top + 8, top + 11):
                image.putpixel((x, y % 16), rgba(palette[shade if y < end else 0 if y == end else max(1, below[x][0] - 1)]))
    save_texture(f"block/{name}", image)


def weave(name, palette):
    """Flat strands that go over and under each other, two pixels high and four wide."""
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            along = (x + 4 * (y // 2 % 2)) % 8  # every second strand goes over where the one above it goes under
            shade = [2, 3, 3, 2, 1, 0, 0, 1][along] + (1 if y % 2 == 0 and along < 4 else 0)
            image.putpixel((x, y), rgba(palette[shade]))
    save_texture(f"block/{name}", image)


def bark(name, palette, seed):
    """Upright streaks, like the side of a trunk."""
    dice = random.Random(seed)
    image = Image.new("RGBA", (16, 16))
    for x in range(16):
        y = dice.randrange(16)
        for _ in range(4):  # one streak after the other, until the column is full
            shade = dice.randrange(len(palette))
            for _ in range(dice.randint(3, 7)):
                image.putpixel((x, y % 16), rgba(palette[shade]))
                y += 1
    for x in range(16):
        for y in range(16):
            if image.getpixel((x, y))[3] == 0:
                image.putpixel((x, y), rgba(palette[1]))
    save_texture(f"block/{name}", image)


def rings(name, palette, seed):
    """The end of a trunk."""
    dice = random.Random(seed)
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            ring = min(x, y, 15 - x, 15 - y)
            shade = 0 if ring == 0 else 1 + (ring // 2 + (dice.random() < 0.25)) % 3
            image.putpixel((x, y), rgba(palette[shade]))
    save_texture(f"block/{name}", image)


def pulse(name, spots, phases=(0, 1, 2, 1)):
    """Something that glows, now more and now less. Spots says how hot each pixel is, from 0 to 1. Everything else stays free."""
    image = Image.new("RGBA", (16, 16 * len(phases)))
    for frame, phase in enumerate(phases):
        for (x, y), heat in spots.items():
            shade = heat * (len(GLOW) - 1) + (0.6 * phase - 0.6 if (x * 7 + y * 3) % 5 < 3 else 0)
            image.putpixel((x, y + 16 * frame), rgba(GLOW[max(0, min(len(GLOW) - 1, round(shade)))]))
    save_texture(f"block/{name}", image)
    path = ASSETS / f"textures/block/{name}.png.mcmeta"
    path.write_text(json.dumps({"animation": {"interpolate": True, "frametime": 12}}, indent=2) + "\n")


def cracks(seed):
    """Lines that wander down the side of a trunk, for pulse. They meet again at the edge, so that it tiles."""
    dice = random.Random(seed)
    spots = {}
    for start in (2, 7, 12):
        x = start
        for y in range(16):
            spots[x % 16, y] = 0.6 + 0.4 * dice.random()
            for side in (-1, 1):
                if dice.random() < 0.35:
                    spots.setdefault(((x + side) % 16, y), 0.25 * dice.random())
            home = x - start
            x += dice.choice([-1, 0, 0, 1]) if y < 12 else -(home > 0) + (home < 0)
    return spots


def coals(seed):
    """Lumps with a glow between them, for pulse."""
    dice = random.Random(seed)
    middles = [(dice.uniform(0, 16), dice.uniform(0, 16)) for _ in range(14)]
    spots = {}
    for y in range(16):
        for x in range(16):
            near = sorted(min(abs(x - a), 16 - abs(x - a)) ** 2 + min(abs(y - b), 16 - abs(y - b)) ** 2 for a, b in middles)
            spots[x, y] = max(0.0, 1 - (near[1] - near[0]) / 7)
    return spots


def picture(colours, rows):
    """One letter per pixel, and a dot for nothing."""
    rows = rows.split()
    image = Image.new("RGBA", (len(rows[0]), len(rows)))
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter != ".":
                image.putpixel((x, y), rgba(colours[letter]))
    return image


def bar(name, edge, dark, middle, light, seed=None):
    """As long as Minecraft's experience bar and with the same 18 parts. With a seed, it's filled and every part looks a little different."""
    dice = random.Random(seed)
    image = Image.new("RGBA", (182, 5))
    for x in range(182):
        within = (x - 1) % 10
        for y in range(5):
            if x in (0, 181) or y in (0, 4) or within == 9:
                shade = edge
            elif seed is None:
                shade = dark if within in (0, 8) or y != 2 else middle
            else:
                bright = 2 - abs(within - 4) / 2.5 - (0 if y == 2 else 0.7) + dice.uniform(-0.45, 0.45)
                shade = light if bright > 1.4 else middle if bright > 0.35 else dark
            image.putpixel((x, y), rgba(shade))
    for corner in ((0, 0), (0, 4), (181, 0), (181, 4)):
        image.putpixel(corner, (0, 0, 0, 0))
    save_texture(f"gui/sprites/hud/{name}", image)


def drawing(name, colours, rows):
    """An item with a drawn picture."""
    save_texture(f"item/{name}", picture(colours, rows))
    save_json(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"evolutioncraft:item/{name}"}})
    save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}})


def spear(name, colours, rows, wood):
    """A spear, from a drawing of its head that points to the upper right. In the hand it has a longer shaft, like Minecraft's spears."""
    head = picture(colours, rows)
    for size, texture in ((16, name), (32, f"{name}_in_hand")):
        image = Image.new("RGBA", (size, size))
        for x in range(size - 7):
            y = size - 1 - x
            image.putpixel((x, y), rgba(wood[2 + (x * 7 % 5 == 0)]))
            image.putpixel((x + 1, y), rgba(wood[0]))
            if x > 0:
                image.putpixel((x - 1, y), rgba(wood[1]))
        image.alpha_composite(head, (size - head.width, 0))
        save_texture(f"item/{texture}", image if size == 16 else image.transpose(Image.Transpose.FLIP_LEFT_RIGHT))
        parent = "minecraft:item/generated" if size == 16 else "minecraft:item/spear_in_hand"
        save_json(f"models/item/{texture}", {"parent": parent, "textures": {"layer0": f"evolutioncraft:item/{texture}"}})
    flat = {"model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}, "when": ["gui", "ground", "fixed", "on_shelf"]}
    in_hand = {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}_in_hand"}
    model = {"type": "minecraft:select", "property": "minecraft:display_context", "cases": [flat], "fallback": in_hand}
    save_json(f"items/{name}", {"model": model, "swap_animation_scale": 1.95})


def flint_core():
    """
    What the flint on the ground is drawn with, two pixels for each of its cells. Left: the top of the stone, below it its sides:
    first the crust of an untouched flint, then a fresh break. Right: the same top, as bright as it gets.
    """
    dice = random.Random(6)
    image = Image.new("RGBA", (32, 32))
    for y in range(8):
        for x in range(8):
            shade = dice.choice([1, 2, 2, 3])
            for dx, dy, step in ((0, 0, 1), (1, 0, 0), (0, 1, 0), (1, 1, -1)):  # each cell is a small dent
                dark = ["#1b1a1a", *FLINT, "#6b6b6b"][shade + step]
                light = ["#6f747a", "#858a90", "#9a9fa5", "#afb4b9", "#c5c9cd", "#dadde0"][shade + step]
                image.putpixel((2 * x + dx, 2 * y + dy), rgba(dark))
                image.putpixel((2 * x + dx + 16, 2 * y + dy), rgba(light))
    for x in range(16):
        for y in range(3):
            image.putpixel((x, 16 + y), rgba(dice.choice(CHALK)))
            image.putpixel((x, 20 + y), rgba(dice.choice(FLINT)))
    for x in range(16, 32):
        for y in range(16, 32):
            image.putpixel((x, y), (255, 255, 255, 255))
    save_texture("entity/flint_core", image)


# Models

def box(start, end, turn=None, texture="all", glow=0):
    """A box from one corner to the other, in pixels. Turn is an angle around the upright line through a point. Glow goes up to 15."""
    (x1, y1, z1), (x2, y2, z2) = start, end
    faces = {
        "up": {"uv": [x1, z1, x2, z2]},
        "down": {"uv": [x1, 16 - z2, x2, 16 - z1]},
        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1]},
        "south": {"uv": [x1, 16 - y2, x2, 16 - y1]},
        "west": {"uv": [z1, 16 - y2, z2, 16 - y1]},
        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1]},
    }
    for face in faces.values():
        face["texture"] = f"#{texture}"
    if y1 == 0:
        faces["down"]["cullface"] = "down"
    element = {"from": list(start), "to": list(end), "faces": faces}
    if turn:
        element["rotation"] = {"origin": turn[0], "axis": "y", "angle": turn[1]}
    if glow:
        element["light_emission"] = glow
    return element


def model(name, textures, boxes):
    """A model made of several textures, the first of which is also its dust. Without a colon in the name, a texture is one of ours."""
    paths = {key: path if ":" in path else f"evolutioncraft:block/{path}" for key, path in textures.items()}
    save_json(f"models/block/{name}", {"textures": {"particle": next(iter(paths.values()))} | paths, "elements": boxes})


def block(name, boxes=None):
    """A block that lies in one of four directions. Without boxes it's a full cube."""
    texture = f"evolutioncraft:block/{name}"
    if boxes:
        model = {"textures": {"all": texture, "particle": texture}, "elements": boxes}
    else:
        model = {"parent": "minecraft:block/cube_all", "textures": {"all": texture}}
    save_json(f"models/block/{name}", model)
    save_json(f"blockstates/{name}", {"variants": {"": [{"model": texture}] + [{"model": texture, "y": y} for y in (90, 180, 270)]}})


def slab_and_stairs(name):
    """Both have the texture of the full block. The angles are the same as in Minecraft's own stairs."""
    full = f"evolutioncraft:block/{name}"
    for kind in ("slab", "slab_top", "stairs", "inner_stairs", "outer_stairs"):
        save_json(f"models/block/{name}_{kind}", {"parent": f"minecraft:block/{kind}", "textures": dict.fromkeys(("bottom", "top", "side"), full)})
    slab = {"bottom": f"{full}_slab", "top": f"{full}_slab_top", "double": full}
    save_json(f"blockstates/{name}_slab", {"variants": {f"type={kind}": {"model": model} for kind, model in slab.items()}})
    variants = {}
    for turn, facing in enumerate(("east", "south", "west", "north")):
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                corner = {"straight": 0, "left": -1 if half == "bottom" else 0, "right": 0 if half == "bottom" else 1}[shape.split("_")[-1]]
                model = {"model": f"{full}_{shape.split('_')[0]}_stairs" if "_" in shape else f"{full}_stairs"}
                angles = {"x": 180 if half == "top" else 0, "y": (turn + corner) % 4 * 90}
                if any(angles.values()):
                    model |= {axis: angle for axis, angle in angles.items() if angle} | {"uvlock": True}
                variants[f"facing={facing},half={half},shape={shape}"] = model
    save_json(f"blockstates/{name}_stairs", {"variants": variants})
    block_item(f"{name}_slab")
    block_item(f"{name}_stairs")


def block_item(name):
    save_json(f"items/{name}", {"model": {"type": "minecraft:model", "model": f"evolutioncraft:block/{name}"}})


# Files

def save_texture(name, image):
    path = ASSETS / f"textures/{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, optimize=True)


def save_json(name, content):
    path = ASSETS / f"{name}.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(content, indent=2) + "\n")


grain("loose_stone", STONE, seed=1)
block("loose_stone", [
    box((5, 0, 5), (11, 2, 11)),
    box((6, 2, 6), (10, 3, 10)),
    box((4, 0, 6), (5, 1, 10)),
    box((11, 0, 6), (12, 1, 9)),
    box((6, 0, 11), (10, 1, 12)),
])
grain("loose_flint", FLINT, seed=2)
block("loose_flint", [
    box((6, 0, 5), (9, 1, 11)),
    box((6.5, 1, 6), (8.5, 1.75, 9.5)),
    box((9, 0, 6), (10.5, 0.75, 9)),
    box((4.5, 0, 9), (6, 0.5, 10.5)),
])
grain("fallen_branch", BARK, seed=3, stretch=2)
block("fallen_branch", [
    box((2, 0, 7), (14, 1.5, 8.5)),
    box((6, 0, 8), (7, 1, 12.5), turn=([6.5, 0, 8], -22.5)),
    box((9.5, 0, 4), (10.5, 1, 7.5), turn=([10, 0, 7.5], -22.5)),
    box((12, 1, 7.25), (15, 2, 8.25)),
])
grain("red_ochre", OCHRE, seed=4)
block("red_ochre", [
    box((5, 0, 5), (9, 2, 9)),
    box((6, 2, 6), (8, 3, 8)),
    box((9, 0, 7), (11.5, 1.5, 10)),
    box((4, 0, 10), (6, 1, 12)),
    box((10, 0, 4), (11, 1, 5)),
])
grain("dark_earth", SOOT, seed=5, stretch=0)
block("dark_earth")
block_item("dark_earth")

drawing("loose_stone", {"o": "#3d3d3d", "d": "#616161", "m": "#7f7f7f", "l": "#a6a6a6", "h": "#c0c0c0"}, """
................
................
................
......oooo......
....oollmmoo....
...olhhlmmmmo...
..olhhllmmmmdo..
..olhllmmmmmddo.
.olllmmmmmdmddo.
.ommmmmdmmmdddo.
.omdmmmmmmddddo.
..ommmmmddddoo..
...ooddddddo....
.....oooooo.....
................
................
""")
drawing("red_ochre", {"o": "#492319", "d": "#7f3e2c", "m": "#a8502f", "l": "#bf6721", "h": "#d97b30"}, """
................
................
................
.....oooo.......
....ohllmoo.....
...ohllmmmmo....
..ohllmmmmmdo...
..ollmmmdmmdo...
..olmmmmmmddoo..
..omdmmmmdddolo.
...ommmdddooomdo
...oodddddoomddo
..olmoooooo.oooo
..ommdo.........
...ooo..........
................
""")

drawing("plant_fibre", {"o": "#2f3d1a", "d": "#4a5f27", "m": "#658036", "l": "#86a04a", "h": "#a9bd6a"}, """
................
..........o..o..
.....o...olo.lo.
....olo..omoolo.
.....olo.omoomo.
..o...omoomomo..
.olo..odmhmomo..
..olo..omlmdo...
...omo.odmmo....
....odoommdo....
.....oddmdo.....
......omddo.....
.....omdodo.....
....omdo.odo....
....odo...o.....
.....o..........
""")
drawing("ember", {"o": "#2f2a14", "d": "#5f5426", "m": "#8a7a3a", "l": "#b3a052", "r": "#9a2f0c", "f": "#f58a1f", "y": "#ffd76a", "s": "#9b9690"}, """
.........s......
........s.......
........s.......
.........s......
.......s........
......ryfr......
.....rfyyfr.....
...omrfyyyfrmo..
..olmmrfyfrmmlo.
.oldmlmrrrmlmdlo
.odlmmldmldmmldo
..odllmmlmmlldo.
...oodmllmmdoo..
.....oodddoo....
.......ooo......
................
""")
drawing("fire_drill", {"o": "#2e2010", "d": "#5a4220", "m": "#7d5f33", "l": "#a2814b", "h": "#c2a468", "k": "#6b5728", "c": "#cdb878", "b": "#1d1510", "r": "#d9591a", "y": "#ffb648"}, """
.......oo.......
......ohlo......
......olmo......
......olmo......
.kk...olmo......
kcck.okcckok....
k..ckkcccckck...
....cckccckkck.k
.....okcccko.kck
......kcck....k.
......olmo......
......olmo......
..ooooryyroooo..
.ohllhlbbhllhldo
.odmmdmmdmmdmmdo
..ooooooooooooo.
""")
CORD = {"o": "#3d3118", "d": "#6b5728", "m": "#8f783a", "l": "#b39a55", "h": "#cdb878"}
drawing("cord", CORD, """
................
................
.....oooooo.....
...oolhdlhdoo...
..olhdoooooldo..
..ohdo.....ohlo.
.oldo.......odo.
.ohlo.......olo.
.olhdo.....ohdo.
..odlhooooolho..
...oodhldhldo...
....oooooolhdo..
..........oolho.
............odlo
.............oo.
................
""")
drawing("flint_flake", KNAPPED, """
................
................
..........oo....
........oohwo...
.......olnhwo...
......olmnlho...
.....olnmmlwo...
.....onmdnhwo...
....olmdmnlo....
....onmdmlwo....
....omdmnho.....
.....odmlwo.....
.....oodho......
.......oo.......
................
................
""")
drawing("flint_knife", KNAPPED | {"D": "#5a4a20", "C": "#8f783a", "L": "#b79c55", "H": "#d6c38a"}, """
................
.............o..
...........oohw.
..........olnhw.
.........olmnlo.
........olnmlwo.
.......olnmdho..
......olmmnlwo..
......onmdmlo...
.....oDdmnho....
....oLHDDoo.....
...oCLDCHo......
..oHCDLHDo......
..oLDCLDo.......
...oCHDo........
....ooo.........
""")
drawing("hand_axe", KNAPPED, """
................
............ooo.
..........oolwo.
........oolnhwo.
......oolnmlhmo.
....oolnnmlnmo..
...ollnmmllnmo..
..ollnmmnlnmdo..
.olhnmmnlnmmo...
.ollnmnlnmmdo...
.olnnnlmnmddo...
.olnnlmmmddo....
.onnlnmmddoo....
..onnmmddo......
...oddddo.......
....oooo........
""")
drawing("scraper", KNAPPED, """
................
................
................
....oooooooo....
...onmmdmmmmo...
..olnmmmdmmndo..
.olnmmdmmnmmndo.
.olnmmmmnmmmmdo.
.ollnmdmmmmnmmo.
.ohlnnmmmdnmnlo.
..ohllnmmnnllo..
..owhhllnllhho..
...owwhhhhhwo...
....oowwwwoo....
......oooo......
................
""")
drawing("spear_point", KNAPPED, """
................
.............oo.
...........oowo.
.........oolhwo.
........olnlho..
.......olnlhmo..
......olnmlho...
.....olnmlhmo...
.....onnmlmo....
....olnmlndo....
....onnmndo.....
...olnmmdo......
...onmmoo.......
..olmdo.........
..oddo..........
..ooo...........
""")
spear("flint_spear", KNAPPED | {"c": CORD["m"], "k": CORD["h"], "b": CORD["o"]}, """
......oo
....oohw
...olnho
..olnlwo
..onmho.
.bkmlo..
bckcoo..
.cbk....
""", wood=["#281e0b", "#493615", "#755821", "#896727"])

straw("thatch", STRAW, seed=6)
save_json("models/block/thatch", {"parent": "minecraft:block/cube_all", "textures": {"all": "evolutioncraft:block/thatch"}})
save_json("blockstates/thatch", {"variants": {"": {"model": "evolutioncraft:block/thatch"}}})
block_item("thatch")
slab_and_stairs("thatch")

weave("basket", REED)
block("basket", [
    box((3, 0, 3), (13, 1, 13)),
    box((2, 0, 2), (14, 9, 3)),
    box((2, 0, 13), (14, 9, 14)),
    box((2, 0, 3), (3, 9, 13)),
    box((13, 0, 3), (14, 9, 13)),
    box((1.5, 8, 1.5), (14.5, 10, 3)),
    box((1.5, 8, 13), (14.5, 10, 14.5)),
    box((1.5, 8, 3), (3, 10, 13)),
    box((13, 8, 3), (14.5, 10, 13)),
])
block_item("basket")

flint_core()
save_json("models/block/flint_core", {"textures": {"particle": "evolutioncraft:block/loose_flint"}})
save_json("blockstates/flint_core", {"variants": {"": {"model": "evolutioncraft:block/flint_core"}}})

bark("charred_log", CHARRED, seed=8)
rings("charred_log_top", CHARRED, seed=9)
pulse("glowing_cracks", cracks(seed=3))
cube = {"from": [0, 0, 0], "to": [16, 16, 16]}
sides = ("north", "south", "west", "east")
charred = cube | {"faces": {side: {"texture": "#side", "cullface": side} for side in sides} | {end: {"texture": "#end", "cullface": end} for end in ("up", "down")}}
glowing = cube | {"faces": {side: {"texture": "#cracks", "cullface": side} for side in sides}, "light_emission": 15}
trunk = {"side": "charred_log", "end": "charred_log_top"}
model("charred_log", trunk, [charred])
model("smouldering_log", trunk | {"cracks": "glowing_cracks"}, [charred, glowing])
save_json("blockstates/smouldering_log", {"variants": {
    f"axis={axis},lit={lit}": {"model": f"evolutioncraft:block/{name}"} | angles
    for lit, name in (("true", "smouldering_log"), ("false", "charred_log"))
    for axis, angles in (("x", {"x": 90, "y": 90}), ("y", {}), ("z", {"x": 90}))
}})

# The fire pit: a ring of stones, the logs one by one, and what the fire looks like
grain("ash", ASH, seed=10, stretch=0)
pulse("embers", coals(seed=12))
model("fire_pit", {"stone": "loose_stone", "ash": "ash"}, [
    box((3, 0, 3), (13, 0.5, 13), texture="ash"),
    box((5.25, 0, 0.75), (10.5, 4, 4.5), texture="stone"),
    box((5.5, 0, 11.5), (10.75, 4, 15.25), texture="stone"),
    box((0.75, 0, 5.5), (4.5, 4, 10.75), texture="stone"),
    box((11.5, 0, 5.25), (15.25, 4, 10.5), texture="stone"),
    box((1.5, 0, 2), (6, 3, 5.5), turn=([3.75, 0, 3.75], 45), texture="stone"),
    box((10, 0, 2), (14.5, 3.5, 5.5), turn=([12.25, 0, 3.75], -45), texture="stone"),
    box((1.5, 0, 10.5), (6, 3.5, 14), turn=([3.75, 0, 12.25], -45), texture="stone"),
    box((10, 0, 10.5), (14.5, 3, 14), turn=([12.25, 0, 12.25], 45), texture="stone"),
])
LOGS = [
    box((3.75, 0.5, 6), (12.25, 3, 8.5), turn=([8, 0, 8], 45), texture="log"),
    box((3.75, 0.5, 8), (12.25, 3, 10.5), turn=([8, 0, 8], -45), texture="log"),
    box((3.5, 3, 7), (12.5, 5.5, 9.5), turn=([8, 0, 8], 20), texture="log"),
    box((6.5, 5.5, 3.5), (9, 8, 12.5), turn=([8, 0, 8], 15), texture="log"),
]
parts = [{"apply": {"model": "evolutioncraft:block/fire_pit"}}]
for number, log in enumerate(LOGS, start=1):
    enough = "|".join(str(wood) for wood in range(number, len(LOGS) + 1))
    model(f"fire_pit_log_{number}", {"log": "fallen_branch"}, [log])
    hot = [json.loads(json.dumps(log).replace("#log", f"#{layer}")) for layer in ("log", "cracks")]
    hot[1]["light_emission"] = 15
    model(f"fire_pit_burning_log_{number}", {"log": "charred_log", "cracks": "glowing_cracks"}, hot)
    parts.append({"when": {"wood": enough, "fire": "cold"}, "apply": {"model": f"evolutioncraft:block/fire_pit_log_{number}"}})
    parts.append({"when": {"wood": enough, "fire": "glowing|burning"}, "apply": {"model": f"evolutioncraft:block/fire_pit_burning_log_{number}"}})
model("fire_pit_embers", {"embers": "embers"}, [
    box((4.5, 0.5, 4.5), (11.5, 1, 11.5), texture="embers", glow=15),
    box((6, 1, 6.5), (8.5, 2.25, 9), turn=([7.25, 0, 7.75], 30), texture="embers", glow=15),
    box((8.5, 1, 8), (10.5, 2, 10), turn=([9.5, 0, 9], -20), texture="embers", glow=15),
    box((8, 1, 5), (9.5, 1.75, 6.5), texture="embers", glow=15),
])
parts.append({"when": {"fire": "glowing|burning"}, "apply": {"model": "evolutioncraft:block/fire_pit_embers"}})
FLAME = {"uv": [0, 0, 16, 16], "texture": "#fire"}
upright = {"rotation": {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}, "shade_direction_override": "up", "light_emission": 15}
model("fire_pit_flames", {"fire": "minecraft:block/campfire_fire"}, [
    {"from": [2.5, 1.5, 8], "to": [13.5, 16.5, 8], "faces": {"north": FLAME, "south": FLAME}} | upright,
    {"from": [8, 1.5, 2.5], "to": [8, 16.5, 13.5], "faces": {"west": FLAME, "east": FLAME}} | upright,
])
parts.append({"when": {"fire": "burning"}, "apply": {"model": "evolutioncraft:block/fire_pit_flames"}})
save_json("blockstates/fire_pit", {"multipart": parts})
block_item("fire_pit")

# How warm you are
bar("warmth_background", "#170f0b", "#3a2a22", "#2b1e18", None)
bar("warmth", "#3b1206", "#a93b12", "#e0701c", "#ffc24d", seed=11)
bar("warmth_freezing", "#12232f", "#4f7f9c", "#8fc0d8", "#e4f6ff", seed=12)
save_texture("gui/sprites/hud/getting_warmer", picture({"o": "#3b1206", "r": "#b93c12", "f": "#f0801f", "y": "#ffd35e"}, """
....o....
...oro...
...orro..
..orffro.
.orffyfro
.orfyyfro
.orfyyfro
..orffro.
...oooo..
"""))
save_texture("gui/sprites/hud/getting_colder", picture({"o": "#17303f", "b": "#8cc4e0", "w": "#eefaff"}, """
...obo...
.o.owo.o.
obo.w.obo
.oowwwoo.
bwwwbwwwb
.oowwwoo.
obo.w.obo
.o.owo.o.
...obo...
"""))


# Blood on the ground

def puddle(name, seed):
    """A big spot with an uneven rim, and some drops around it. It's darker where it's thin."""
    dice = random.Random(seed)
    spots = [(8, 8, 4.4)] + [(8 + dice.uniform(-4, 4), 8 + dice.uniform(-4, 4), dice.uniform(1, 2.6)) for _ in range(7)]
    image = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            depth = max(radius - ((x + 0.5 - mx) ** 2 + (y + 0.5 - my) ** 2) ** 0.5 for mx, my, radius in spots)
            if depth > 0:
                image.putpixel((x, y), rgba("#4a0d0b" if depth < 0.8 else dice.choice(["#6b1310", "#6b1310", "#741814"])))
    for _ in range(5):
        image.putpixel((dice.randrange(16), dice.randrange(16)), rgba("#5a100e"))
    save_texture(f"block/{name}", image)
    flat = {"from": [0, 0.25, 0], "to": [16, 0.25, 16], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#blood"}}}
    model(name, {"blood": name}, [flat])


puddle("blood", seed=3)
puddle("blood_2", seed=8)
save_json("blockstates/blood", {"variants": {"": [{"model": f"evolutioncraft:block/{name}", "y": y} for name in ("blood", "blood_2") for y in (0, 90, 180, 270)]}})

# Hides, and the clothes that are made of them. Each kind of fur has its own pictures

def shades(colour):
    """From the outline to the light."""
    return ["#" + "".join(f"{min(255, round(part * light)):02x}" for part in rgba(colour)[:3]) for light in (0.3, 0.62, 0.8, 1, 1.16)]


# The colour of the fur, a second one, where the second one is, the ears, and the horns
FURS = {
    "camel": ("#c8953f", "#8a6126", "back", "side", None),
    "cow": ("#4a3324", "#c4c0b8", "patches", "side", "#d8d0bc"),
    "donkey": ("#85725e", "#4b3f36", "back", "long", None),
    "fox": ("#cc6724", "#e6dccb", "belly", "pointed", None),
    "goat": ("#d9d3c5", "#a88f7a", "back", "side", "#8d8272"),
    "horse": ("#6b3c1e", "#2c1a10", "back", "pointed", None),
    "llama": ("#dfca98", "#a87a42", "belly", "long", None),
    "mammoth": ("#7f4f2c", "#573620", "streaks", "side", "#ddd2b6"),
    "mooshroom": ("#a31a18", "#c4c0b8", "patches", "side", "#d8d0bc"),
    "mule": ("#4a2a17", "#1f130c", "back", "long", None),
    "pig": ("#dd8a86", "#c2676a", "belly", "side", None),
    "polar_bear": ("#e4e4d8", "#bdbcaa", "belly", "round", None),
    "sheep": ("#dedad0", "#b9b2a4", "curls", "side", None),
    "wolf": ("#c2b7b4", "#77706f", "back", "pointed", None),
}
# The left one on a hood, and where it is. The other one is its mirror image. The letter i is the inside
EARS = {
    "pointed": (3, 0, "o... olo. oilo omlo"),
    "round": (2, 1, ".oo. oilo omlo .oo."),
    "long": (3, 0, "oo.. olo. oilo omlo"),
    "side": (0, 4, ".ooo omil .ooo"),
}
HORN = (4, 0, "o... Ho.. oHo.")


def blotches(seed, share):
    """Which pixels of a tile belong to large patches that cover about this share of it."""
    dice = random.Random(seed)
    middles = [(dice.uniform(0, 16), dice.uniform(0, 16)) for _ in range(12)]

    def distance(x, y, middle):
        return min(abs(x - middle[0]), 16 - abs(x - middle[0])) ** 2 + min(abs(y - middle[1]), 16 - abs(y - middle[1])) ** 2

    return {(x, y) for x in range(16) for y in range(16) if min(range(12), key=lambda i: distance(x, y, middles[i])) < 12 * share}


PATCHES = blotches(seed=293, share=0.4)


def has_second_colour(kind, x, y, across, along):
    """Across goes from 0 at the spine to 1 at the belly, and along from 0 at the head to 1 at the tail."""
    if kind == "patches":
        return (x % 16, y % 16) in PATCHES
    if kind == "curls":
        return (x + 2 * (y // 2 % 2)) % 4 == 0 and y % 2 == 0
    if kind == "streaks":
        return (x * 7 + y // 5 * 3) % 5 < 2
    return across < 0.17 if kind == "back" else across > 0.7 or along > 0.93


def side_by_side(image, drawn, colours, left, top):
    """The same drawing twice, the second one as its mirror image on the other side."""
    sprite = picture(colours, drawn)
    image.alpha_composite(sprite, (left, top))
    image.alpha_composite(sprite.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (image.width - left - sprite.width, top))


def furry(name, plain, rows, inside="", ears=False):
    """An item with one picture for each kind of fur. The letters o, d, m, l and h become fur, except those inside, and g, f and w its second colour."""
    save_texture(f"item/{name}", picture(plain, rows))
    cases = []
    for fur, (main, second, kind, ear, horn) in FURS.items():
        first, other = (dict(zip("odmlh", shades(colour))) for colour in (main, second))
        image = picture(plain | first | dict(zip("gfw", shades(second)[2:])) | {letter: plain[letter] for letter in inside}, rows)
        for y, row in enumerate(rows.split()):
            for x, letter in enumerate(row):
                if letter in set("dmlh") - set(inside) and has_second_colour(kind, x, y, abs(x - 7.5) / 7, y / 15):
                    image.putpixel((x, y), rgba(other[letter]))
        if ears:
            sprites = [(EARS[ear], first | {"i": "#b5675a"})] + ([(HORN, {"o": first["o"], "H": horn})] if horn else [])
            for (x, y, drawn), colours in sprites:
                side_by_side(image, drawn, colours, x, y)
        save_texture(f"item/{name}/{fur}", image)
        save_json(f"models/item/{name}/{fur}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"evolutioncraft:item/{name}/{fur}"}})
        cases.append({"when": fur, "model": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}/{fur}"}})
    save_json(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": f"evolutioncraft:item/{name}"}})
    save_json(f"items/{name}", {"model": {"type": "minecraft:select", "property": "minecraft:component", "component": "evolutioncraft:fur",
                                          "cases": cases, "fallback": {"type": "minecraft:model", "model": f"evolutioncraft:item/{name}"}}})


PELT = """
................
.oo..........oo.
.omoo.oooo.oomo.
.odmmoommoommdo.
..odmmlllllmdo..
...omlhhhhlmo...
...omlhhhhlmo...
...omlhhhhlmo...
...omlhhhllmo...
...omlhhhllmo...
..odmlllllmmdo..
.odmmdmllmdmmdo.
.omdoodmmdoodmo.
.oo...omdo...oo.
......oddo......
.......oo.......
"""
furry("raw_hide", {"o": "#2a1a12", "d": "#5a3d28", "m": "#7d5a3c", "l": "#b5675a", "h": "#cf8a7c"}, PELT, inside="lh")
furry("scraped_hide", {"o": "#6b553c", "d": "#a98f6c", "m": "#cbb48e", "l": "#dfcdab", "h": "#efe3c8"}, PELT, inside="lh")
furry("smoked_hide", {"o": "#24150b", "d": "#4f331c", "m": "#654326", "l": "#7b5230", "h": "#8f6440"}, PELT)

# The same hide on the ground, twice as large, with a head

HEAD = """
...oooooo...
..ommllmmo..
.ommllllmmo.
.ombmllmbmo.
.oomllllmoo.
..omllllmo..
..oolllloo..
...onllno...
....oooo....
"""


def rug(name, fur=None):
    first = dict(zip("odmlh", shades(FURS[fur][0]))) if fur else {"o": "#24150b", "d": "#4f331c", "m": "#654326", "l": "#7b5230", "h": "#8f6440"}
    if fur:
        first["o"] = shades(shades(FURS[fur][0])[1])[2]  # on the ground, a dark outline would look like a stone
    other, kind = (dict(zip("odmlh", shades(FURS[fur][1]))), FURS[fur][2]) if fur else (None, None)
    dice = random.Random(5)
    rows = PELT.split()
    image = Image.new("RGBA", (32, 32))
    for y in range(32):
        for x in range(32):
            letter = rows[y // 2][x // 2]
            if letter == ".":
                continue
            place = (x, y) if kind == "patches" else (x // 2, y // 2)
            colours = other if kind and letter != "o" and has_second_colour(kind, *place, abs(x - 15.5) / 14, y / 31) else first
            # Single hairs, so that it isn't only a small picture made large
            tone = "odmlh".index(letter) + (dice.choice((-1, 0, 0, 0, 1)) if letter != "o" else 0)
            image.putpixel((x, y), rgba(colours["odmlh"[max(0, min(4, tone))]]))
    head = Image.new("RGBA", (32, 9))
    head.alpha_composite(picture(first | {"b": "#0e0b0a", "n": "#1a1110"}, HEAD), (10, 0))
    if fur:
        ear, horn = FURS[fur][3:]
        side_by_side(head, EARS[ear][2], first | {"i": "#b5675a"}, {"side": 7, "round": 9}.get(ear, 10), 3 if ear == "side" else 0)
        if horn:
            side_by_side(head, HORN[2], {"o": first["o"], "H": horn}, 12, 0)
    # Seen from above, its nose points away from the body
    image.alpha_composite(head.transpose(Image.Transpose.FLIP_TOP_BOTTOM), (0, 0))
    save_texture(f"block/{name}", image)
    flat = {"uv": [0, 0, 16, 16], "texture": "#rug"}
    model(name, {"rug": name}, [{"from": [-8, 0.5, -8], "to": [24, 0.5, 24], "faces": {"up": flat, "down": {"uv": [0, 16, 16, 0], "texture": "#rug"}}}])


rug("hide_rug")
for fur in FURS:
    rug(f"hide_rug/{fur}", fur)
save_json("blockstates/hide_rug", {"variants": {
    f"facing={facing},fur={fur}": {"model": "evolutioncraft:block/hide_rug" + ("" if fur == "plain" else f"/{fur}")} | ({"y": turn} if turn else {})
    for facing, turn in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for fur in ["plain", *FURS]
}})
CLOTHES = {"o": "#24150b", "d": "#4f331c", "m": "#654326", "l": "#7b5230", "h": "#8f6440",
           "g": "#8d7757", "f": "#c9b48f", "w": "#e0cfae", "k": "#8f783a", "c": "#d6c38a", "b": "#170d07"}
furry("hide_hood", CLOTHES, """
................
.....oooooo.....
...oolhhhhloo...
..omlhhllhhlmo..
..olhhllllhhlo..
.omllfwfwfwllmo.
.omlfgbbbbgfllo.
.omfgbbbbbbgfmo.
.olwbbbbbbbbwlo.
.omfbbbbbbbbfmo.
.omwgbbbbbbgwdo.
..omfgbbbbgfdo..
..odmfwggwfddo..
...oodmccmdoo...
.....ookcoo.....
.......oo.......
""", ears=True)
furry("hide_cloak", CLOTHES, """
................
....ooggggoo....
..oogfwffwfgoo..
.omlgfwccwfgdmo.
.olhlmkcckmldlo.
omhllmmkcmmlmdmo
olhlmmlkmmlmmdlo
omllomlmmlmdoddo
.omdomlmmlmdodo.
..oo.olmmldo.o..
....omlmmlmdo...
....olmmlmmdo...
...omlmmlmmddo..
...ogfwfgfwfgo..
....oggfggfgo...
.....ooooooo....
""")
furry("hide_leggings", CLOTHES, """
................
...oooooooooo...
..okcckcckcckko.
..omlhlkcllmmdo.
..olhllckllmmdo.
..olhllmmllmddo.
..olhlmddmllmdo.
..olhlmo.olmmdo.
..olhmo..olmmdo.
..olhmo..olmmdo.
..omlmo..omlmdo.
..olhmo..olmmdo.
..olhmo..olmmdo.
..ogfgo..ogfggo.
..owfwo..owfwgo.
..oooo....oooo..
""")
furry("foot_wraps", CLOTHES, """
................
................
..oooo....oooo..
.ogfwgo..ogfwgo.
.owgfwo..owgfwo.
.okcmko..okcmko.
.omkcmo..omkcmo.
.okmcko..okmcko.
.omckmo..omckmo.
.okcmko..okcmko.
.olmkcooolmkcoo.
olhlmkcolhlmkcmo
olhllmkolhllmkdo
omlmmmdomlmmmddo
.oooooo.ooooooo.
................
""")


def worn(layer, parts, cords):
    """What the clothes look like on somebody, on the sheet that Minecraft cuts up for that. A part is a rectangle, and whether it's the rim."""
    kinds = {"hide": (HIDE, FUR, None, None, None)}
    kinds |= {f"hide/{fur}": (shades(main)[1:], shades(second)[1:], kind, ear, horn) for fur, (main, second, kind, ear, horn) in FURS.items()}
    for name, (hide, rim, kind, ear, horn) in kinds.items():
        dice = random.Random(layer)
        sheet = Image.new("RGBA", (64, 32))
        for left, top, width, height, is_rim in parts:
            for x in range(left, left + width):
                tone = dice.randrange(1, 4)
                for y in range(top, top + height):
                    if dice.random() < 0.45:  # fur hangs down, so a hair is longer than it's wide
                        tone = dice.randrange(1, 4)
                    at_the_edge = x in (left, left + width - 1) or y == top + height - 1
                    second = is_rim or (kind and has_second_colour(kind, x, y, *across_and_along(layer, x, y)))
                    sheet.putpixel((x, y), rgba((rim if second else hide)[max(0, tone - 1) if at_the_edge else tone]))
        for x, y in cords:
            sheet.putpixel((x, y), rgba(CORD["h"] if (x + y) % 2 else CORD["m"]))
        if kind and layer == "humanoid":
            face(sheet, hide, rim, ear, horn)
        save_texture(f"entity/equipment/{layer}/{name}", sheet)


def across_and_along(layer, x, y):
    """The spine runs over the top of the hood, down its back, and down the back of the cloak. The belly is in front."""
    spine = {"humanoid": ((8, 0, 8, 8), (24, 8, 8, 8), (32, 20, 8, 12)), "humanoid_leggings": ()}[layer]
    for left, top, width, height in spine:
        if left <= x < left + width and top <= y < top + height:
            return abs(x - left - width / 2 + 0.5) / 4, 0
    return 1 if layer == "humanoid" and 21 <= x < 27 and y >= 22 else 0.5, 0


def face(sheet, hide, rim, ear, horn):
    """The animal's own face is on the front of the hood, above the player's. Its ears and horns are on the layer above that, so they stick out."""
    for x in range(8, 16):
        sheet.putpixel((x, 8), rgba(hide[2]))
        sheet.putpixel((x, 9), rgba("#0e0b0a" if x in (9, 14) else rim[1] if x in (11, 12) else hide[1]))
    # Pixels of the front, the top, and the side next to them
    left_ear = {"pointed": [(40, 8), (41, 8), (40, 7), (41, 7), (39, 8), (40, 9)],
                "round": [(40, 8), (41, 8), (40, 7), (41, 7), (39, 8)],
                "long": [(40, 8), (40, 7), (41, 7), (40, 6), (39, 8), (40, 9), (40, 10), (39, 9), (39, 10)],
                "side": [(39, 9), (40, 9), (39, 10), (38, 9), (40, 10)]}[ear]
    left_horn = [(42, 7), (42, 8), (42, 6)] if horn else []
    for pixels, colour in ((left_ear, hide[0]), (left_horn, horn)):
        for x, y in pixels:
            for mirrored in (x, 87 - x):
                sheet.putpixel((mirrored, y), rgba(colour))


worn("humanoid", [
    (0, 8, 8, 8, False), (16, 8, 8, 8, False), (24, 8, 8, 8, False), (8, 0, 8, 8, False),  # the hood
    (8, 8, 8, 2, True), (8, 10, 1, 6, True), (15, 10, 1, 6, True), (9, 15, 6, 1, True),  # and its rim
    (16, 20, 24, 12, False), (20, 16, 8, 4, False), (16, 20, 24, 2, True), (16, 30, 24, 2, True),  # the cloak
    (40, 20, 16, 9, False), (44, 16, 4, 4, False), (40, 28, 16, 2, True),  # its sleeves
    (0, 25, 16, 7, False), (0, 24, 16, 2, True), (8, 16, 4, 4, False),  # the foot wraps
], [(23, 22), (24, 22), (23, 23), (24, 24), (23, 25)]
     + [(x, 27 + (x + 1) % 3) for x in range(16)] + [(x, 29 - (x + 1) % 3) for x in range(16)])
worn("humanoid_leggings", [
    (16, 27, 24, 5, False), (0, 20, 16, 10, False), (4, 16, 4, 4, False), (0, 29, 16, 1, True),
], [(x, 27) for x in range(16, 40)] + [(23, 28), (24, 28), (24, 29)])
for name in ["hide"] + [f"hide/{fur}" for fur in FURS]:
    save_json(f"equipment/{name}", {"layers": {layer: [{"texture": f"evolutioncraft:{name}"}] for layer in ("humanoid", "humanoid_leggings")}})

# What's inside an animal
MEAT = """
................
.....oooooo.....
...oolllhhloo...
..ollllhhhhllo..
.olllmllhhllllo.
.ollmmmllllfmlo.
.olmmmmmllffmmo.
.olfmmmmlffmmdo.
.ommffmmmmmmddo.
..ommmmmmmmddo..
...oommmmdddoo..
.....oodddoowwo.
.......ooo.oWwo.
...........owWWo
............owwo
.............oo.
"""
drawing("raw_meat", {"o": "#3d1210", "d": "#7c2222", "m": "#a8322f", "l": "#c9453f", "h": "#e06a60", "f": "#e8b9a8", "w": "#d9d2bf", "W": "#f2eddf"}, MEAT)
drawing("cooked_meat", {"o": "#2b160a", "d": "#5a2e14", "m": "#7d4420", "l": "#9a5a2c", "h": "#b97a42", "f": "#c9955e", "w": "#c9bfa6", "W": "#e6ddc8"}, MEAT)
INNARDS = """
................
.........ooo.oo.
........ohrrorro
..oooo..orhrrrro
.ollllooorrrrrdo
ollhlllllorrrdo.
olhllllllmorrdo.
ollllllllmmodo..
ollllllllmmooo..
olllllllmmmokko.
.ollllmmmmokhkko
.ommmmmmmmokkkdo
..oommmddookkdo.
....oooo..okkdo.
...........ooo..
................
"""
drawing("raw_innards", {"o": "#2a0d10", "l": "#7a2a28", "h": "#b5524a", "m": "#5c1d1f", "r": "#c23a36", "d": "#8f2424", "k": "#a8483f"}, INNARDS)
drawing("cooked_innards", {"o": "#21110a", "l": "#6b4028", "h": "#a87448", "m": "#4f2d1b", "r": "#8f5330", "d": "#5f3520", "k": "#7f4a2b"}, INNARDS)
drawing("mammoth_tusk", {"o": "#4a4030", "d": "#a89a78", "m": "#cbbf9f", "l": "#e4dbc0", "h": "#f6f0dc", "r": "#6e4a34"}, """
................
.............oo.
............oho.
...........oho..
...........olo..
..........ohmo..
..........olmo..
.........ohldo..
........ohlmo...
.......ohlmdo...
......ohlmdo....
...ooohllmdo....
..orhllmmdo.....
..ordmmddo......
...oroooo.......
....o...........
""")
drawing("mammoth_spawn_egg", {"o": "#24130a", "d": "#573620", "m": "#7f4f2c", "l": "#935f38", "h": "#a87249", "t": "#f0e8d0", "b": "#0e0b0a"}, """
................
.....oooooo.....
....olhhhllo....
...olhhhlllmo...
...ollhlllmmo...
..ollllllmmmmo..
..olblllmmbmmo..
..ollmmmmmmmdo..
..otlmdmmdmmto..
..ottmdmmdmtto..
..ottmdmmdmtto..
...ottdmmdtto...
...ommdmmdmdo...
....odddmddo....
.....oooooo.....
................
""")

# The mammoth. client/MammothModel.java has the same boxes and the same places on the sheet

def paint_box(sheet, at, size, paint):
    """All six sides of a box, laid out as Minecraft expects them. Paint gets the side, a place on it from its upper left corner, and how big it is."""
    (u, v), (width, height, depth) = at, size
    sides = {
        "top": (u + depth, v, width, depth), "bottom": (u + depth + width, v, width, depth),
        "right": (u, v + depth, depth, height), "front": (u + depth, v + depth, width, height),
        "left": (u + depth + width, v + depth, depth, height), "back": (u + 2 * depth + width, v + depth, width, height),
    }
    for side, (left, top, across, down) in sides.items():
        for x in range(across):
            for y in range(down):
                colour = paint(side, x, y, across, down)
                if colour:
                    sheet.putpixel((left + x, top + y), rgba(colour))


def shaggy(seed, light=0.0, ragged=0, colour=FURS["mammoth"][0]):
    """Long hair that hangs down in strands, lighter on top and darker below. Ragged is by how many pixels its ends differ."""
    dice = random.Random(seed)
    strands = {}

    def paint(side, x, y, across, down):
        if (side, x // 2) not in strands:
            strands[side, x // 2] = [dice.uniform(-0.1, 0.1), dice.randint(0, ragged)]
        strand = strands[side, x // 2]
        if side in ("top", "bottom") and ragged or y >= down - strand[1] - (x % 2 if ragged else 0):
            return None
        if dice.random() < 0.12:
            strand[0] = dice.uniform(-0.12, 0.12)
        shade = 1.05 + light + strand[0] + dice.uniform(-0.05, 0.05) - (0.05 if x % 2 else 0)
        shade -= 0.35 if side == "bottom" else -0.08 if side == "top" else 0.22 * y / down
        if dice.random() < 0.05:
            shade -= 0.18
        return "#" + "".join(f"{max(0, min(255, round(part * shade))):02x}" for part in rgba(colour)[:3])

    return paint


def with_marks(paint, marks):
    """Marks are single pixels on a side."""
    return lambda side, x, y, across, down: marks.get((side, x, y)) or paint(side, x, y, across, down)


IVORY = ["#9c8f70", "#c9bd9b", "#ddd2b6", "#ece4cd", "#f6f1e0"]


def ivory(seed):
    dice = random.Random(seed)
    return lambda side, x, y, across, down: IVORY[max(0, min(4, dice.choice((2, 3, 3)) + {"top": 1, "bottom": -1}.get(side, 0)))]


mammoth = Image.new("RGBA", (256, 128))
paint_box(mammoth, (0, 0), (28, 28, 42), shaggy(1))
paint_box(mammoth, (140, 0), (22, 6, 14), shaggy(2, light=0.12))
paint_box(mammoth, (0, 70), (28, 9, 42), shaggy(3, light=-0.2, ragged=5))
eye = {(3, 8): "#0e0b0a", (4, 8): "#0e0b0a", (3, 9): "#0e0b0a", (4, 9): "#0e0b0a", (3, 7): "#2a160c", (4, 7): "#2a160c", (3, 10): "#a5744c", (4, 10): "#a5744c"}
eyes = {("left", x, y): colour for (x, y), colour in eye.items()} | {("right", 15 - x, y): colour for (x, y), colour in eye.items()}
eyes |= {("left", 3, 8): "#e8dcc8", ("right", 12, 8): "#e8dcc8"}
paint_box(mammoth, (140, 20), (20, 20, 16), with_marks(shaggy(4), eyes))
paint_box(mammoth, (140, 56), (14, 5, 12), shaggy(5, light=0.12))
nails = {(side, x, y): IVORY[1] if y == 19 else IVORY[2] for side in ("front", "left", "right") for x in (1, 2, 4, 5, 7, 8) for y in (18, 19)}
paint_box(mammoth, (140, 73), (10, 20, 10), with_marks(shaggy(6, light=-0.12), nails))


def skin(seed):
    """The trunk has short hair, and folds all around it."""
    smooth, fold = (shaggy(seed, light=light, colour="#86654c") for light in (0, -0.22))
    return lambda side, x, y, across, down: (fold if side not in ("top", "bottom") and y % 3 == 2 else smooth)(side, x, y, across, down)


paint_box(mammoth, (180, 73), (8, 12, 8), skin(7))
paint_box(mammoth, (212, 73), (6, 12, 6), skin(8))
paint_box(mammoth, (236, 73), (5, 7, 5), skin(9))
paint_box(mammoth, (140, 103), (4, 4, 12), ivory(10))
paint_box(mammoth, (172, 103), (3, 3, 12), ivory(11))
paint_box(mammoth, (202, 103), (2, 2, 9), ivory(12))
paint_box(mammoth, (224, 90), (8, 10, 2), shaggy(13, colour="#75523a"))
paint_box(mammoth, (224, 109), (3, 16, 3), shaggy(14))
save_texture("entity/mammoth", mammoth)
