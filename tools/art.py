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


def picture(colours, rows):
    """One letter per pixel, and a dot for nothing."""
    rows = rows.split()
    image = Image.new("RGBA", (len(rows[0]), len(rows)))
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter != ".":
                image.putpixel((x, y), rgba(colours[letter]))
    return image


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

def box(start, end, turn=None):
    """A box from one corner to the other, in pixels. Turn is an angle around the upright line through a point."""
    (x1, y1, z1), (x2, y2, z2) = start, end
    faces = {
        "up": {"uv": [x1, z1, x2, z2], "texture": "#all"},
        "down": {"uv": [x1, 16 - z2, x2, 16 - z1], "texture": "#all"},
        "north": {"uv": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "texture": "#all"},
        "south": {"uv": [x1, 16 - y2, x2, 16 - y1], "texture": "#all"},
        "west": {"uv": [z1, 16 - y2, z2, 16 - y1], "texture": "#all"},
        "east": {"uv": [16 - z2, 16 - y2, 16 - z1, 16 - y1], "texture": "#all"},
    }
    if y1 == 0:
        faces["down"]["cullface"] = "down"
    element = {"from": list(start), "to": list(end), "faces": faces}
    if turn:
        element["rotation"] = {"origin": turn[0], "axis": "y", "angle": turn[1]}
    return element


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
