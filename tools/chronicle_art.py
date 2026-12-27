#!/usr/bin/env python3
"""Paints the Chronicle: the cave wall, the drawings on it and the button in the inventory. Needs Pillow.

Usage: python3 tools/chronicle_art.py      (writes into src/main/resources, and the results are committed)
"""
import json
import math
import random
from array import array
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

GUI = Path(__file__).resolve().parent.parent / "src/main/resources/assets/evolutioncraft/textures/gui"

CHARCOAL = "#2b1c16"
RED = "#9c3a20"
YELLOW = "#bd7424"
WHITE = "#f2e6cd"

SIZE = 32  # a drawing is 32 by 32 pixels
FINE = 8  # and is drawn this many times larger first


# Lines. Each is a list of points and a width

def points(text):
    return [tuple(float(number) for number in point.split(",")) for point in text.split()]


def straight(text, width=1.5):
    return points(text), width


def curve(text, width=1.5):
    """A line that bends smoothly through all of its points."""
    through = points(text)
    ends = [through[-2], *through, through[1]] if through[0] == through[-1] else [through[0], *through, through[-1]]
    line = []
    for a, b, c, d in zip(ends, ends[1:], ends[2:], ends[3:]):
        for step in range(8):
            t = step / 8
            line.append(tuple(0.5 * (2 * q + (r - p) * t + (2 * p - 5 * q + 4 * r - s) * t ** 2 + (3 * q - p - 3 * r + s) * t ** 3)
                              for p, q, r, s in zip(a, b, c, d)))
    return [*line, through[-1]], width


def circle(x, y, radius, width=1.5):
    return [(x + radius * math.cos(i * math.pi / 8), y + radius * math.sin(i * math.pi / 8)) for i in range(17)], width


# Paint

def mask(lines=(), areas=()):
    """What these lines and filled areas cover, from 0 to 255."""
    image = Image.new("L", (SIZE * FINE, SIZE * FINE))
    pen = ImageDraw.Draw(image)
    for area, _ in areas:
        pen.polygon([(x * FINE, y * FINE) for x, y in area], fill=255)
    for line, width in lines:
        radius = width * FINE / 2
        fine = [(x * FINE, y * FINE) for x, y in line]
        pen.line(fine, fill=255, width=round(width * FINE))
        for x, y in fine:
            pen.ellipse((x - radius, y - radius, x + radius, y + radius), fill=255)
    return image.resize((SIZE, SIZE), Image.Resampling.BOX)


def rough(cover, dice, weakest):
    """Stone is rough, so paint doesn't stick everywhere."""
    grain = Image.new("L", cover.size)
    grain.putdata([round(255 * dice.uniform(weakest, 1)) for _ in range(cover.width * cover.height)])
    return ImageChops.multiply(cover, grain)


def colour(text, cover):
    image = Image.new("RGBA", cover.size, text)
    image.putalpha(cover)
    return image


def drawing(name, lines, paint, bare=None):
    """Four pictures next to each other: a smudge, half of the lines, all of the lines, and all of it with colour.
    With a bare area, the last one has no lines. The paint was blown around that area instead, as people did with their hands."""
    sheet = Image.new("RGBA", (4 * SIZE, SIZE))
    smudge = mask(lines, [area for _, area in paint]).filter(ImageFilter.GaussianBlur(2.2)).point(lambda value: value * 0.5)
    stages = [
        [(CHARCOAL, smudge, 0.55)],
        [(CHARCOAL, mask(lines[:(len(lines) + 1) // 2]), 0.6)],
        [(CHARCOAL, mask(lines), 0.6)],
        [(pigment, mask(areas=[area]), 0.45) for pigment, area in paint] + [(CHARCOAL, mask(lines), 0.75)],
    ]
    if bare:
        blown = [(pigment, mask(areas=[area]).filter(ImageFilter.GaussianBlur(1.6))) for pigment, area in paint]
        stages[3] = [(pigment, ImageChops.subtract(cover, mask(areas=[bare])), 0.5) for pigment, cover in blown]
    for stage, layers in enumerate(stages):
        dice = random.Random(name)
        image = Image.new("RGBA", (SIZE, SIZE))
        for pigment, cover, weakest in layers:
            image.alpha_composite(colour(pigment, rough(cover, dice, weakest)))
        sheet.paste(image, (stage * SIZE, 0))
    save(f"chronicle/{name}", sheet)


def save(name, image):
    path = GUI / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, optimize=True)


# The drawings

def person(x, y, height, arms, legs=2.2):
    """A small figure whose feet stand at this point. Arms are the points where the hands are."""
    head, hip = y - height, y - height * 0.42
    neck = head + height * 0.2
    lines = [circle(x, head + height * 0.09, height * 0.085), straight(f"{x},{neck} {x},{hip}", 2)]
    lines += [curve(f"{x},{neck + height * 0.07} {hand}", 1.3) for hand in arms]
    return lines + [curve(f"{x},{hip} {x + side},{(hip + y) / 2 - 0.5} {x + side * 1.15},{y}", 1.4) for side in (-legs, legs)]


drawing("awake", [
    *person(16, 27, 17, ["12.5,17 11.5,20.5", "19.5,17 20.5,20.5"]),
    curve("5,28 12,27.4 20,28.2 27,27.6", 1.2),
], [(YELLOW, curve("4,28 12,27 20,28 28,27 27,30 16,30.5 5,30 4,28"))])

drawing("sharp_edge", [
    straight("18,2 24,10 25,17 21,25 13,30 8,23 7,15 11,7 18,2", 1.7),
    straight("18,2 16,11 18,20 13,30", 1.3),
    straight("16,11 11,7", 1.1),
    straight("18,20 25,17", 1.1),
    straight("10,13 12,19 10,24", 1),
], [(YELLOW, straight("18,2 24,10 25,17 21,25 13,30 18,20 16,11 18,2")), (RED, straight("7,15 11,7 16,11 18,20 13,30 8,23 7,15"))])

drawing("hand_axe", [
    straight("16,1 20,7 24,14 25,21 22,27 16,31 10,27 7,21 8,14 12,7 16,1", 1.8),
    straight("16,1 15,9 18,16 15,23 16,31", 1.3),
    straight("12,7 15,9 20,7", 1.1),
    straight("8,14 13,15 15,23", 1.1),
    straight("24,14 18,16", 1.1),
    straight("7,21 12,21 10,27", 1.1),
    straight("25,21 20,21 22,27", 1.1),
], [(YELLOW, straight("16,1 20,7 24,14 18,16 15,9 12,7 16,1")), (YELLOW, straight("8,14 13,15 15,23 16,31 10,27 7,21 8,14")),
    (RED, straight("24,14 25,21 22,27 16,31 15,23 18,16 24,14")), (RED, straight("12,7 15,9 18,16 15,23 13,15 8,14 12,7"))])

drawing("cord", [
    curve("9,2 13,4 19,9 13,14 19,19 13,24 11,27 7,30", 2),
    curve("23,2 19,4 13,9 19,14 13,19 19,24 21,27 25,30", 2),
    curve("11,27 11,29 10,31", 1.1),
    curve("21,27 21,29 22,31", 1.1),
    curve("16,27 16,30", 1),
], [(YELLOW, curve("13,4 19,4 17,6.5 19,9 17,11.5 19,14 17,16.5 19,19 17,21.5 19,24 13,24 15,21.5 13,19 15,16.5 13,14 15,11.5 13,9 15,6.5 13,4"))])

drawing("carried_fire", [
    curve("5,20 9,25 16,27 23,25 27,20", 1.8),
    curve("5,20 8,21 11,22 16,22.5 21,22 24,21 27,20", 1.3),
    curve("16,27 15.5,30", 2.4),
    curve("12,21 10,16 13,12 13,8 17,11 18,15 20,13 21,17 19,21", 1.5),
    curve("15,21 14.5,18 16,15.5 17.5,18 17,21", 1.1),
], [(YELLOW, curve("12,21 10,16 13,12 13,8 17,11 18,15 20,13 21,17 19,21 12,21")), (RED, curve("14,21 14,18 16,15 18,18 17,21 14,21")),
    (RED, curve("5,20 16,23 27,20 23,25 16,27 9,25 5,20"))])

drawing("cooked_meat", [
    curve("8,13 8,7 13,3 20,4 23,9 20,14 13,16 8,13", 1.7),
    straight("21,12 25,15", 2.6),
    circle(26.5, 14, 1.3, 1.4),
    circle(24.8, 16.6, 1.3, 1.4),
    curve("12,8 15,6.5 18,7.5", 1),
    curve("7,31 5,27 8,21 10,25 11,28", 1.3),
    curve("13,31 11.5,26 15,19 18,25 18,31", 1.3),
    curve("20,29 20,26 23,21 26,26 24,31", 1.3),
], [(RED, curve("8,13 8,7 13,3 20,4 23,9 20,14 13,16 8,13")),
    (YELLOW, curve("7,31 5,27 8,21 10.5,26 15,19 19,26 23,21 26,26 24,31 7,31"))])

drawing("others_like_us", [
    *person(16, 28, 18, ["12,16 10,19", "20,16 22,19"]),
    *person(6.5, 28, 14, ["8.5,20 10,19", "4,20 3,23"], 1.8),
    *person(25.5, 28, 15, ["23.5,19.5 22,19", "28,20 29,23"], 1.8),
], [(YELLOW, curve("1,28 8,27.5 16,28.5 24,27.5 31,28 30,30.5 16,31 2,30.5 1,28")), (RED, curve("14.5,14 17.5,14 18,20 14,20 14.5,14")),
    (RED, curve("5,18 8,18 8,22 5,22 5,18")), (RED, curve("24,17 27,17 27,22 24,22 24,17"))])

drawing("kindling", [
    straight("3,27 29,27 29,30 3,30 3,27", 1.4),
    straight("16,2 16,26", 2.2),
    curve("12,9 11,12 16,13.6 21,12 20,9", 1.3),
    straight("20,9 18.4,10.6", 1.2),
    straight("20,9 21.8,10.4", 1.2),
    curve("20,25 19,22 22,20 21,17 24,14", 1.2),
    curve("12,25 13,22 10,20 11,17 8,15", 1.2),
    curve("25,25 24,22 27,20", 1),
], [(YELLOW, straight("3,27 29,27 29,30 3,30 3,27")), (RED, curve("11,27 13,23 16,21 19,23 21,27 11,27"))])

drawing("bound_stone", [
    straight("30,1 28,10 23,15 17,9 22,4 30,1", 1.6),
    straight("20,12 3,29", 2.8),
    straight("30,1 23,8 20,12", 1.1),
    straight("23,8 28,10", 1),
    straight("16,10 22,16", 1.4),
    straight("13.6,12.4 19.6,18.4", 1.4),
    straight("11.2,14.8 17.2,20.8", 1.4),
    curve("17,21 20,23 19,27", 1.1),
    curve("11,15 8,14 6,16", 1.1),
], [(YELLOW, straight("19,10 22,13 5,30 2,27 19,10")), (RED, straight("30,1 28,10 23,15 17,9 22,4 30,1"))])

drawing("hides", [
    straight("4,3 5,30", 1.8),
    straight("28,3 27,30", 1.8),
    straight("2,5 30,4", 1.8),
    straight("2,28 30,28", 1.8),
    curve("10,9 14,11 16,9 18,11 22,9 21,14 22,19 23,24 18,22 16,24 14,22 9,24 10,19 11,14 10,9", 1.5),
    *[straight(line, 0.9) for line in ("10,9 5,5", "22,9 27,5", "9,24 5,28", "23,24 27,28", "11,15 5,16", "21,15 27,16")],
], [(YELLOW, curve("10,9 14,11 16,9 18,11 22,9 21,14 22,19 23,24 18,22 16,24 14,22 9,24 10,19 11,14 10,9"))])

drawing("second_skin", [
    circle(16, 5.5, 2.9, 1.6),
    curve("13,9 9,12 7,18 5,25", 1.7),
    curve("19,9 23,12 25,18 27,25", 1.7),
    straight("5,25 8,24 9,26.5 12,25 14,27 16,25 18,27 20,25 23,26.5 24,24 27,25", 1.3),
    straight("16,10 16,25", 1.2),
    straight("12.5,27 12,31", 1.8),
    straight("19.5,27 20,31", 1.8),
    *[straight(line, 1) for line in ("12.5,12 11.5,15", "19.5,12 20.5,15", "10,17 9,20", "13.5,17 13,20", "18.5,17 19,20", "22,17 23,20", "11.5,21 11,23", "20.5,21 21,23")],
], [(YELLOW, curve("13,9 9,12 7,18 5,25 9,26 14,26 16,25 18,26 23,26 27,25 25,18 23,12 19,9 16,10 13,9")),
    (RED, curve("12,8 16,11 20,8 23,12 19,13 16,14 13,13 9,12 12,8"))])

drawing("great_beast", [
    curve("10,10 9,5 13,2.5 17,7 22,6 28,10 30,17 29,22", 1.8),
    curve("10,10 7,13 6,19 5,24 3,26", 1.7),
    curve("10,16 9.5,20 8.5,25 6,28", 1.4),
    curve("11,17 9,24 4,30 0.8,26.5", 1.7),
    curve("13,17 12,22 13,29", 1.6),
    straight("13,29.5 17,29.5", 1.7),
    curve("17,29 17.5,24 23,24 23.5,29", 1.5),
    straight("23.5,29.5 28,29.5", 1.7),
    curve("29,22 28.5,26 28,29", 1.6),
    curve("14,9 16,11 15,14.5 13,13", 1.1),
    circle(11.2, 9.6, 0.5, 0.9),
    *[straight(line, 1) for line in ("19,10 18.5,14", "22,9 22,13", "25,11 25.5,15", "20,16 19.5,20", "23,16 23,20", "26,17 26.5,21")],
], [(RED, curve("10,10 9,5 13,2.5 17,7 22,6 28,10 30,17 29,22 28,29 23.5,29 23,24 17.5,24 17,29 13,29 12,20 9.5,19 8.5,25 5,28 3,26 6,19 7,13 10,10")),
    (WHITE, curve("11,17 9,24 4,30 0.8,26.5 4,28 7.5,22 11,17"))])

HAND = "11,31 11,26 8,23 4,19 2.5,15.5 4.5,14.5 9.5,19 8.4,11 8,6 10,5.6 11.6,10 12.4,16 13,9 13.2,3 15.6,3 15.6,9 16,16 17.8,9 19,4.6 21,5.2 20.4,10 19.4,17 22,12.4 23.8,9.4 25.6,10.4 24.2,15 22,22 20,26.5 20,31"
drawing("hands_on_the_wall", [
    curve("11,31 11,26 8,23 4,19 2.5,15.5 4.5,14.5 9.5,19", 1.5),
    curve("9.5,19 8.4,11 8,6 10,5.6 11.6,10 12.4,16", 1.5),
    curve("12.4,16 13,9 13.2,3 15.6,3 15.6,9 16,16", 1.5),
    curve("16,16 17.8,9 19,4.6 21,5.2 20.4,10 19.4,17", 1.5),
    curve("19.4,17 22,12.4 23.8,9.4 25.6,10.4 24.2,15 22,22 20,26.5 20,31", 1.5),
], [(RED, curve("3,29 1,18 2,8 9,1 18,0 27,5 30,14 28,24 25,30 3,29"))], bare=straight(HAND))

drawing("straight_stone", [
    straight("5,12 19,9 19,26 5,29 5,12", 1.6),
    straight("5,12 13,5 27,2 19,9", 1.6),
    straight("27,2 27,19 19,26", 1.6),
    straight("9,17 10,17", 1),
    straight("14,22 15,22", 1),
    straight("13,14 14,14", 1),
], [(WHITE, straight("5,12 19,9 19,26 5,29 5,12")), (YELLOW, straight("19,9 27,2 27,19 19,26 19,9"))])

drawing("red_bone", [
    curve("2,21 7,16 14,18 20,16 24,21 29,24 27,30 15,31 4,30 2,21", 1.7),
    straight("14.5,18 22.5,2", 1.3),
    straight("17.5,18.5 25.3,3.2", 1.3),
    *[straight(f"{x},{y} {x + 3.4},{y - 1}", 1.2) for x, y in ((21.6, 5), (20.2, 7.8), (18.8, 10.6), (17.4, 13.4), (16, 16.2))],
    curve("8,22 11,24 10,27", 1.1),
    curve("20,22 23,25", 1.1),
], [(YELLOW, curve("2,21 7,16 14,18 20,16 24,21 29,24 27,30 15,31 4,30 2,21")), (RED, straight("14.5,19 22.5,2 25.6,3.2 17.6,19.5 14.5,19"))])

drawing("hard_water", [
    straight("6,2 27,8 23,17 25,24 12,30 9,17 6,2", 1.6),
    straight("12,9 19,16", 1.2),
    straight("12.5,14 15.5,17", 1.2),
    straight("17,20 21,24", 1.2),
], [(WHITE, straight("6,2 27,8 23,17 25,24 12,30 9,17 6,2"))])

drawing("not_the_first", [
    *person(11, 28, 13, ["8.5,20 7.5,23", "13.5,20 14.5,23"], 1.7),
    curve("4,29 12,28.4 20,29.2 28,28.6", 1.2),
    circle(20, 5.5, 2.6, 1),
    curve("17,11 15.5,16 15,20", 1),
    curve("23,11 24.5,16 25,20", 1),
    curve("18,20 17.5,24 17,28", 1),
    curve("22,20 22.5,24 23,28", 1),
], [(RED, circle(20, 5.5, 3)), (RED, curve("17.5,10 22.5,10 23,20 23,28 21,28 20,21 19,28 17,28 17,20 17.5,10")),
    (YELLOW, curve("3,29 12,28 20,29 29,28 28,31 16,31.4 4,31 3,29"))])


# The wall

def patches(size, across, seed):
    """Soft random spots from 0 to 1 on a square, which fit together at its edges. Across is how many there are side by side."""
    dice = random.Random(seed)
    spots = Image.new("F", (across, across))
    spots.putdata([dice.random() for _ in range(across * across)])
    tiled = Image.new("F", (3 * across, 3 * across))
    for i in range(9):
        tiled.paste(spots, (i % 3 * across, i // 3 * across))
    return array("f", tiled.resize((3 * size, 3 * size), Image.Resampling.BICUBIC).crop((size, size, 2 * size, 2 * size)).tobytes())


def together(size, layers):
    parts = [(patches(size, across, seed=across), weight) for across, weight in layers.items()]
    return [sum(part[i] * weight for part, weight in parts) for i in range(size * size)]


def wall(size=512, shades=12):
    stains = together(size, {6: 0.45, 14: 0.35, 38: 0.2})
    height = together(size, {26: 3.2, 58: 1.8, 122: 0.9, 256: 0.45, 512: 0.18})
    dice = random.Random(8)
    for _ in range(36):  # cracks
        x, y, angle = dice.uniform(0, size), dice.uniform(0, size), dice.uniform(0, math.tau)
        for _ in range(dice.randint(30, 120)):
            angle += dice.uniform(-0.5, 0.5)
            x, y = x + math.cos(angle), y + math.sin(angle)
            height[int(y) % size * size + int(x) % size] -= 0.45
    image = Image.new("P", (size, size))
    dark, light = (150, 119, 82), (226, 204, 165)
    image.putpalette([round(a + (b - a) * i / (shades - 1)) for i in range(shades) for a, b in zip(dark, light)])
    for y in range(size):
        for x in range(size):
            # Light falls from the upper left, so whatever rises towards it is bright
            rise = height[y * size + x] - height[(y - 1) % size * size + (x - 1) % size]
            bright = 0.56 + 0.4 * (stains[y * size + x] - 0.5) + 0.42 * rise
            image.putpixel((x, y), min(shades - 1, max(0, int(bright * shades))))
    save("chronicle/wall", image)


def shadow(size=64):
    """Darkness that comes in from the edges, as if a small fire lit the wall."""
    image = Image.new("RGBA", (size, size))
    for y in range(size):
        for x in range(size):
            across, down = abs(2 * (x + 0.5) / size - 1), abs(2 * (y + 0.5) / size - 1)
            far = (across ** 4 + down ** 4) ** (1 / 4)
            image.putpixel((x, y), (28, 14, 8, round(215 * min(1, max(0, far - 0.66) / 0.5) ** 1.6)))
    save("chronicle/shadow", image)
    (GUI / "chronicle/shadow.png.mcmeta").write_text('{\n  "texture": {\n    "blur": true\n  }\n}\n')


def marks():
    dice = random.Random(3)
    chosen = mask([curve("2,3 9,2 17,3.2 25,2.2 30,2.8", 2.4)])
    save("chronicle/chosen", colour(RED, rough(chosen, dice, 0.6)).crop((0, 0, 32, 6)))
    new = mask([circle(3, 3, 0.9, 1.8)])
    save("chronicle/new", colour(RED, rough(new, dice, 0.85)).crop((0, 0, 6, 6)))
    # The line around a button. It's white, so that the button can choose the colour, and only its middle part is repeated
    frame = mask([curve("3,2.5 8,1.6 14,2.2 20,1.8 26,2.4 29,2.2 30.2,6 29.6,10 30,14 29.4,17.6 24,18.4 17,17.8 10,18.3 4,17.9 2,17 2.5,12 1.8,8 3,2.5", 1.4)])
    save("sprites/chronicle/frame", colour("#ffffff", rough(frame, dice, 0.55)).crop((0, 0, 32, 20)))
    (GUI / "sprites/chronicle/frame.png.mcmeta").write_text(
        json.dumps({"gui": {"scaling": {"type": "nine_slice", "width": 32, "height": 20, "border": 8}}}, indent=2) + "\n")


def button(name, outline, edge, face, shade, print_colour):
    """The size and shape of Minecraft's recipe book button."""
    image = Image.new("RGBA", (20, 18))
    pen = ImageDraw.Draw(image)
    pen.rounded_rectangle((0, 0, 19, 17), 2, fill=edge, outline=outline)
    pen.line((2, 16, 18, 16), fill=shade)
    pen.line((18, 2, 18, 16), fill=shade)
    pen.rectangle((2, 2, 17, 15), fill=face)
    hand = """
        ...r.r.r...
        .r.r.r.r...
        .r.r.r.r...
        .r.r.r.r..r
        .rrrrrrr.rr
        .rrrrrrrrrr
        .rrrrrrrrr.
        ..rrrrrrr..
        ..rrrrrr...
        ...rrrrr...
        ...rrrr....""".split()
    for y, row in enumerate(hand):
        for x, letter in enumerate(row):
            if letter == "r":
                image.putpixel((x + 4, y + 4), print_colour)
    save(f"sprites/chronicle/{name}", image)


wall()
shadow()
marks()
button("button", "#000000", "#efe0c0", "#c8ae84", "#6f5838", (156, 58, 32, 255))
button("button_highlighted", "#00073e", "#ffffff", "#e6d3ac", "#6f5838", (181, 66, 34, 255))
