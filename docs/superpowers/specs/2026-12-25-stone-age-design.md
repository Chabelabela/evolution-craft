# Stone Age (version 0.1): design

Approved by the owner on 2026-12-25. On 2026-12-27 the owner agreed to more survival, after a video (see "Survival" in `docs/GAME_DESIGN.md`), and left the details to Claude. It's worked into sections 3, 5, 6 and 17: tools with a grip, trees that tip over, thirst, food that spoils, seasons, and animals that are cut up.
The story, the rules for every feature and the decisions behind this are in `docs/GAME_DESIGN.md`.

## Goal

A player starts alone, learns to live in the Stone Age, gathers a tribe, finds the first traces of the last humanity, ends the age, and comes back to their own first camp as a ruin. It should take about 4 to 6 hours, with one winter in it. Every system is there in a basic form.

"Day" means a Minecraft day (20 minutes), counted on the world's clock, so sleeping through a night counts too.

### How a first game goes

1. You wake up alone. You pick up stones, flint and branches, and strike a flint until a sharp flake breaks off.
2. You cut grass, twist cord and shape a hand axe. At sunset lightning hits a tree nearby.
3. You carry an ember to a ring of stones before it dies. The fire keeps you warm and keeps the wolves away.
4. You hunt, drag the animal home before the wolves smell it, and cut it up at the fire.
5. Someone sees your smoke and waits at the edge of the light. You offer food, and there are two of you.
6. In the evenings you tell the others what you discovered and choose what to think about: making fire, spears, hides, clothes.
7. The leaves turn and the berries go. What you smoked in autumn is what you eat in winter.
8. You find walls that no river made. What lies there is older than anyone can explain.
9. With clothes and spears you go into the cold land together and bring down a mammoth.
10. You leave your hand prints on the rock and let the years pass. When you return, the hands are still there. The camp isn't.

## 1. The world

| Rule | How |
|---|---|
| New worlds only have the overworld | Our own version of the `minecraft:normal` world type |
| No monsters, villagers or fantasy creatures | A biome modifier removes everything in the tag `evolutioncraft:banished`. Phantoms, patrols, sieges, traders and village cats are switched off, and a check stops any that would appear another way |
| No vanilla structures | The 52 `has_structure` biome tags are replaced with empty ones |
| No fantasy landscape | No deep dark, mushroom islands or pale garden, no giant mushrooms, and no glowing plants in caves. Real land takes their place, see below |
| No vanilla recipes or advancements | A `filter` in the mod's `pack.mcmeta` |
| No experience or enchanting | Experience doesn't drop. The warmth display takes the bar's place |
| Trees, stone and ore can't be broken by hand | Tag `evolutioncraft:needs_tool` |
| Minecraft's tutorial ends after moving and looking around | The rest tells players to punch a tree and make planks, and neither works here |
| The bar that points to other players is off | The game rule `locator_bar` is off by default. The bar gives away where everyone is, and it sits where the warmth display goes |

All of section 1 was built in step 1. How each rule was read in detail is at the top of `docs/superpowers/plans/2026-12-25-step-1-project-and-world.md`.

**Banished:** every monster except the ocelot (a real animal that Minecraft lists as a monster), and also allay, happy ghast, mooshroom, glow squid, sniffer, strider, skeleton horse, trader llama, wandering trader, villager and the iron, snow and copper golems. Commands and spawn eggs still work.

**Real land instead of fantasy:** where Minecraft would put a mushroom island there's an island with the land that fits its climate, from snowy plains to desert. The pale garden becomes a dark forest, and in the deep dark the caves simply go on. Bone meal doesn't make a mushroom giant either.

**Where you start:** the world spawn moves to the nearest biome in `evolutioncraft:starting_land` (plains, sunflower plains, forest, flower forest, birch forest, meadow, savanna).

**Lying on the ground,** picked up by hand: loose stones, flint, fallen branches (1 or 2 sticks), and red ochre near rivers, on stony shores and in savanna and badlands. They don't come back once taken, which is a reason to move on.

**The dark line:** one block of dark earth, 8 blocks (give or take 1) below the surface, under all land. Nothing explains it in this version. It's there from the start because later versions can't add it to land that has already been explored.

## 2. Discoveries and the Chronicle

### States

| State | Meaning | In the Chronicle |
|---|---|---|
| Hidden | You can't use everything it needs yet | Not shown |
| Hinted | It could happen now | A smudge and a hint |
| Yours | It happened to you, but the tribe hasn't heard it. If you die, it's lost | A half-finished drawing |
| Told | The tribe has heard it and can think about it (tribe ideas only) | The drawing and how far the thinking is |
| Known | Everyone in the tribe knows it | The finished drawing and its page |

- **Hands-on** discoveries work for you from the moment they happen, and become Known when you tell the tribe.
- **Tribe ideas** have to be told and then thought through before anyone can use them.
- A need is met when you can use that discovery yourself: it's Known, or it's a hands-on one of Yours.
- You tell the tribe at your burning home fire, at any time of day. This also works when the tribe is only you.
- If the trigger happens while something it needs is missing, it's reset so it can happen again.

### Thinking

Each evening the tribe works on one idea, chosen at the home fire. The evening is counted once, at tick 15000 or when the night is slept through, whichever comes first. Everyone within 8 blocks of the burning home fire counts: a player adds 2 thoughts, a person adds 1 if they're fed and warm. If nobody chose an idea, the tribe takes the one it heard first. The five ideas cost 34 thoughts together, which is about 7 evenings for one player with three people.

### The twelve discoveries

| # | Discovery | Kind | Needs | It happens when you | It opens |
|---|---|---|---|---|---|
| 1 | Sharp Edge | Hands-on | | strike a flake off a flint | Cutting grass for fibre, and cutting up animals |
| 2 | Hand Axe | Hands-on | 1 | finish a hand axe | Felling trees |
| 3 | Cord | Hands-on | 1 | twist fibre into cord | Baskets, straw beds, flint knife, dragging animals |
| 4 | Carried Fire | Hands-on | 1 | take an ember from burning wood | Lighting a fire pit |
| 5 | Cooked Meat | Hands-on | 4 | eat cooked meat | Its page |
| 6 | Others Like Us | Hands-on | 4 | are joined by a person or another player | Giving people work |
| 7 | Kindling | Idea, 4 thoughts | 4 | keep the home fire burning from sunset to sunrise | Fire drill |
| 8 | Bound Stone | Idea, 6 thoughts | 2, 3 | finish a spear point | Flint spear, axe with a handle |
| 9 | Hides | Idea, 6 thoughts | 1, 4 | pick up a raw hide | Scraped and smoked hides |
| 10 | Second Skin | Idea, 8 thoughts | 3, 9 | fall below 30 warmth | Hide clothes |
| 11 | The Great Beast | Hands-on | 6, 8 | help to kill a mammoth | Its page |
| 12 | Hands on the Wall | Idea, 10 thoughts | 6, 7 | pick up red ochre | Hand prints, ending the age |

### The words

The first page, there from the start: "I am awake. It is cold. There is no one."

| Discovery | Hint | Idea | Page |
|---|---|---|---|
| Sharp Edge | Some stones ring when you hit them. Put one down and strike it with another. | | The stone broke. The broken side bit my hand. It bites grass. It bites skin. It bites everything. |
| Hand Axe | One bite is small. Keep breaking the stone until it fills the hand. | | It fits my hand. Now the tree feels me. |
| Cord | Long grass caught my foot and held it. One is weak. Many, twisted, are not. | | Twisted grass forgets that it was grass. It holds. |
| Carried Fire | When the sky shouts, it throws fire into the trees. Dry grass would take a little of it. | | I carried a small piece of it away. I hid it from the wind and fed it, and it stayed with me. It will leave if I forget it. |
| Cooked Meat | Fire changes wood. What does it do to meat? | | The meat fell in. I was angry. Then I ate it, and I was not angry. |
| Others Like Us | The smoke stands tall in the evening. I am not the only one with eyes. | | They stood where the light ends. I held out food. They have hands like mine. |
| Kindling | Keep the fire alive through a whole night, and watch how it lives. | My hands get warm when I rub them. Wood could do that, if it were fast enough. | Wood on wood, fast, until it smokes. We do not wait for the sky any more. |
| Bound Stone | The wolf's teeth reach me before my hand reaches the wolf. A narrow stone. A long stick. | A stick, a stone, a cord. They belong together. We do not see how yet. | Three things became one thing. It reaches further than teeth. |
| Hides | The animal was warm inside its skin. | The skin went hard and it smells. On the animal it was soft. | Scrape it clean. Hang it in the smoke. It stays soft, and it stays. |
| Second Skin | The cold goes through me. It does not go through the beasts. | The wolf sleeps in the snow. I have what the wolf has. It is just not on me yet. | We tied the skins around us. The winter looked at us and did not know us. |
| The Great Beast | Where it is coldest, the ground shakes when they walk. One of us is not enough. | | It fell like a hill falls. We told it again every night, and every night it was bigger. |
| Hands on the Wall | The red earth by the water stays on the hands for days. | The old ones will stop one day. Who will say that we were here? | We put our hands on the stone and blew red earth over them. We took our hands away, and our hands stayed. |

### Strange finds

Three things from the last humanity, found in its ruins (section 10). Each gets a page when it's told at the fire. The game never says what they are.

| Find | What it really is | Page |
|---|---|---|
| The Straight Stone | Concrete | No river made this. It has one face, flat like still water. We tried to make another. We could not. |
| The Red Bone | Rusted steel bar | There was a bone inside the stone. It was red, and it came off as dust. No animal has bones like that. |
| The Hard Water | Glass | A piece of water that does not melt. It bites better than any stone we have broken. We did not break this one. |

When all three are told, one more page appears: "We thought that we were the first."

### The Chronicle screen

It opens with a key (J by default) or a button in the inventory, and looks like a painted cave wall. On the left are the drawings of this age, on the right is the text of the chosen one, and at the bottom is what's still needed to end the age.

The Chronicle only hints. Which button does what is said plainly in the item tooltips, and in a short line on the screen the first time it matters.

## 3. Stone, cord and wood

### Shaping stone

1. Sneak and right-click the ground with a flint to put it down. It shows as 8 by 8 cells with cut corners (52 cells).
2. Right-click an edge cell with a loose stone. A flake 3 cells wide and 2 deep breaks off, running inward from the side you hit. The cells you're about to remove light up first.
3. Sneaking makes it a light strike: 3 wide and 1 deep.
4. When at most 2 cells too many are left around a shape, the stone glows and you can pick up the finished tool with an empty hand.
5. If no shape fits any more, the stone shatters into 2 flakes. Every flint also gives a flake on the first strike and on every third one after it.

The first time, you work from the drawing in the Chronicle: the hand axe is next to the hint for Hand Axe, the spear point next to Bound Stone and the scraper next to Hides. Once your tribe has made a shape, right-clicking the stone with an empty hand shows its outline and switches between the shapes that still fit.

```
Hand axe     Scraper      Spear point
...##...     ........     ...##...
...##...     ........     ...##...
..####..     ........     ..####..
..####..     .######.     ..####..
.######.     ########     ..####..
.######.     ########     ..####..
.######.     .######.     ...##...
..####..     ..####..     ...##...
```

A simulation of these exact shapes and strikes needs 5 strikes for the hand axe, 4 for the scraper and 7 for the spear point. An exact finish takes one more each.

**Mastering:** once a tribe has finished a shape three times by hand, its players can hold the strike button for 2 seconds to finish it, and toolmakers can make it too.

### Made in the hands

The 2 by 2 grid in the inventory. There's no crafting table in this age. "Wears" means the tool loses one use instead of being used up.

| Makes | From | Needs |
|---|---|---|
| Cord | 3 fibre | |
| Basket | 4 cord | |
| Thatch | 4 fibre | |
| 4 thatch slabs | 2 thatch | |
| 3 thatch stairs | 3 thatch | |
| 2 straw beds | 2 thatch, 1 cord | |
| Fire pit | 4 loose stones | |
| 4 sticks | 1 log, hand axe (wears) | |
| Wooden spear | 1 stick, flake or knife (wears) | |
| Flint knife | 1 flake, 1 cord | |
| Axe with a handle | 1 hand axe, 1 stick, 1 cord | Bound Stone |
| Flint spear | 1 stick, 1 spear point, 1 cord | Bound Stone |
| Fire drill | 2 sticks, 1 cord | Kindling |
| Scraped hide | 1 raw hide, scraper (wears) | Hides |
| Hide hood | 1 smoked hide, 1 cord | Second Skin |
| Hide foot wraps | 1 smoked hide, 2 cord | Second Skin |
| Hide leggings | 2 smoked hides, 1 cord | Second Skin |
| Hide cloak | 3 smoked hides, 1 cord | Second Skin |
| Water skin | 1 smoked hide, 1 cord | Hides |
| Smoking rack | 3 sticks, 1 cord | |

### Tools

| Tool | Uses | Damage | For |
|---|---|---|---|
| Flint flake | 20 | 2 | Cutting grass (1 or 2 fibre each), sharpening sticks, cutting up animals |
| Flint knife | 60 | 3 | The same, and twice as fast at cutting up animals. It's a flake with a grip of cord |
| Hand axe | 60 | 4 | Trees, splitting logs, cutting up animals |
| Axe with a handle | 120 | 5 | The same as the hand axe, and twice as fast at trees |
| Scraper | 30 | 1 | Hides |
| Wooden spear | As in Minecraft | As in Minecraft | Early hunting. It's the vanilla item |
| Flint spear | 80 | 6 | Hunting, mammoths. Jabs and charges like vanilla spears |

**Felling:** breaking a trunk with a hand axe brings down every connected log above it, up to 128. It takes as long as one log plus 20% for each further log, and wears the axe once per log.

**Trees tip over:** a felled tree falls away from whoever cut it, within 2 seconds. Its logs lie where it came down and can be taken from there. Whoever stands in its way is hurt, the more the higher the tree.

**Bare hands:** hitting a trunk with an empty hand costs half a heart per second. The tree doesn't notice.

**Charcoal:** logs that lie under earth on all sides and are lit with an ember or the fire drill turn into charcoal within half a day. If air gets to them before that, they burn away.

## 4. Fire

**The first fire comes from the sky.** At sunset, lightning strikes a tree 30 to 50 blocks from one of a tribe's players, if that player can use Sharp Edge and the tribe doesn't know Kindling, has no burning fire and hasn't had a strike for two days. One log becomes a smouldering log: it glows, sends up tall smoke, burns for one day and never spreads.

**Embers:** right-click any burning wood with fibre. An ember lasts 3 minutes, shown as a shrinking bar, and dies at once in rain or water.

**The fire pit:**

- Fuel: a stick burns 1 minute, a log 5, and it holds up to 20. A night takes about 9 minutes, so two logs last until morning. Sleeping through the night burns the fuel of those hours.
- Lit with an ember, or by holding the fire drill for 5 seconds (10 uses). Neither works in rain.
- When the fuel runs out it glows for 2 minutes, and new fuel brings it back. After that it's cold.
- Rain under open sky puts it out in 30 seconds.
- It cooks up to four things at once: meat and fish in 30 seconds, and scraped hides into smoked hides in 60.
- It gives light 14 while burning and 5 while glowing.
- Wild wolves stay 10 blocks away from a burning fire.

## 5. Cold and food

Warmth runs from 0 to 100. Every second the game adds up these cold points:

| Cause | Points |
|---|---|
| Land: (0.8 − biome temperature) × 8, at least 0, at most 8 | 0 to 8 |
| Night | +3 |
| Rain or snow falling on you | +2 |
| Wet: in water, or out of it for less than 30 seconds | +4 |
| A roof overhead | −1 |
| Each piece of hide clothing | −1.5 |
| A fire pit within 5 blocks: burning, or glowing | −8, or −3 |

Above 0, you lose 0.1 warmth per point each second. At 0 or below, you gain 1 per second.

- Below 30: frost at the edges of the screen, 10% slower.
- Below 10: 20% slower, no sprinting.
- At 0: 1 damage every 8 seconds.
- While you're losing warmth you can't fall asleep.

A simulated full night (500 seconds) from 100 warmth and 20 health, which gives the shape we want: each discovery opens colder land, and the mammoths live in the coldest.

| Land | Nothing | Roof | Fire | Full hide clothes | Clothes and fire |
|---|---|---|---|---|---|
| Plains | Dies | Freezing, unhurt | Warm | Warm | Warm |
| Forest | Dies | 3 health left | Warm | Warm | Warm |
| Meadow | Dies | Dies | Warm | Warm | Warm |
| Taiga | Dies | Dies | Warm | 30 warmth left | Warm |
| Snowy plains | Dies | Dies | 30 warmth left | Dies | Warm |
| Snowy taiga | Dies | Dies | Dies | Dies | Warm |

A smoked hide on the ground under you takes away one more point.

**Food:** Minecraft's own hunger and food values. Raw meat and fish have a 50% chance of 30 seconds of the Hunger effect; cooked food is always safe. Sweet berry bushes also grow in plains and forests.

**Food spoils:** raw meat, innards and fish keep for 1 day, cooked food and berries for 3, smoked food for 12. In winter and in snowy land everything keeps twice as long. The tooltip says how it is. Spoiled food always makes you ill. Food from the same day stacks.

**Smoking:** a rack stands over a fire pit and holds four pieces of raw meat or fish. Over a burning or glowing fire they're smoked after 2 minutes.

### Thirst

A row of ten drops above the food, 20 points. You lose 1 point a minute, so it lasts about a day, and 2 in hot land, while sprinting or while ill. Below 6 you can't sprint, and at 0 you take 1 damage every 8 seconds.

| Water | What it does |
|---|---|
| Flowing water and rivers | 3 points a gulp. 1 gulp in 10 makes you ill |
| Still water | 3 points a gulp. 1 gulp in 3 makes you ill |
| The sea | Takes 2 points |
| Filtered water | 3 points a gulp, always safe |

- **Drinking:** right-click water with an empty hand, or drink from a water skin. A skin holds 5 gulps.
- **Filter:** a basket with sand, gravel and charcoal in it. Pour a skin of water in, and it comes out clean after 10 seconds. It's good for 20 skins.
- **Ill** means 2 minutes of the Hunger effect, and thirst that runs twice as fast.

### Seasons

A year has 12 days, 3 for each season. A new world starts on the first day of summer, so the first winter comes after 6 days. Hot land, with a biome temperature of 0.95 or more, has no seasons.

| | Spring | Summer | Autumn | Winter |
|---|---|---|---|---|
| Cold points | +1 | 0 | +1 | +3 |
| Trees | Fresh green | Green | Red and yellow, leaves fall | Bare, except conifers |
| Ground | The snow melts | | Paler grass | Snow falls and lies, still water freezes |
| Berries | None | Ripe | Ripe | None |
| Wolves | Hunt at night | Hunt at night | Hunt at night | Hunt by day too |

## 6. Animals

### Bodies

An animal with a hide, or a mammoth, doesn't fall apart into things when it dies. Its body stays, whoever killed it. Smaller animals and fish are picked up as in Minecraft, and young ones leave nothing.

- **Cutting it up:** hold the right button on it with a flake, a knife or a hand axe. A knife needs 1 second for each piece, the others 2, and each piece wears the tool once. The hide comes off first, then innards and meat, and bones last.
- **Innards** are the heart, the liver and the kidneys, one portion from each animal. Raw they always make you ill. Cooked they're a good meal.
- **Dragging:** right-click the body with a cord to tie it to you. You're 30% slower with a small animal and 50% with a big one, and can't sprint. Right-click again to let go, and you get the cord back. A mammoth can't be moved.
- **Blood:** cutting up an animal leaves blood on the ground. It's gone after a day, or washed off within 30 seconds of rain.
- **Wolves smell it:** at night, wild wolves come to blood and bodies within 48 blocks and eat a piece of meat every 10 seconds. A burning fire keeps them away, so home is the place to do it.
- **Left alone,** a body is gone after a day. Its bones and tusks are left lying there.

Hanging an animal up, the cleaver and the grate under it come with metal, in version 0.3.

### Wolves

They also live in plains, snowy plains, meadows, birch and dark forests and windswept hills. At night, wild wolves hunt players, people and prey within 24 blocks in packs of 3 or 4. By day they behave as in Minecraft, and they can still be tamed with bones.

### Mammoths

New animals. They live in snowy plains, snowy taiga, taiga, groves and windswept hills in herds of 2 to 4. They have 120 health, do 10 damage with a charge, and leave you alone until one is hurt; then every mammoth within 16 blocks fights back. A body has 10 to 14 meat, 4 to 6 raw hides, 4 to 6 bones and 2 tusks. Everyone in the tribe who hurt it has helped to kill it.

### Hides

Cows, horses, donkeys, mules, goats, sheep, pigs, llamas, camels, wolves, foxes and polar bears give 1 raw hide instead of leather. Cows, horses, donkeys, mules, llamas, camels and polar bears also give 1 or 2 bones. Those that leave no meat in Minecraft give raw meat, which is worth as much as beef.

- A hide keeps the look of its animal, also when it has been scraped and smoked.
- A smoked hide can be laid on the ground as a rug and picked up again.
- Hide clothes look like the animal that most of their hides came from. The hood has its ears or horns painted on.

## 7. The tribe

**Home:** the first fire pit a tribe lights is its home. Any other fire pit can be made the home later. Everything within 48 blocks counts as lived in.

**How people come:** in an evening with the home fire burning and fewer than 6 people in the tribe, there's a 50% chance that someone sees the smoke. For a tribe without people, the second such evening is certain. They appear out of sight 30 to 50 blocks away, walk to the edge of the light and wait. Give them food and they join. If nobody does, they leave at dawn.

**People** have a name (from a list of 60), one of 8 looks, 20 health, 9 slots and at most one job. By day they work or stay near home, at sunset they come to the fire, and at night they sleep around it. In danger they run to the fire, and hunters fight. The limit is 6 people per tribe, not counting players. A merged tribe may be larger, but nobody new comes until it's below 6.

**Work:** give someone a tool and that's their job. Sneak and right-click with an empty hand to take it back. Right-click with an empty hand to say "come with me" or "go home".

| Tool | Job | What they do |
|---|---|---|
| Any spear | Hunter | Hunts within 48 blocks of home, brings back meat and hides, and fights beside you within 24 blocks |
| Basket | Gatherer | Collects what lies on the ground, fibre and berries within 32 blocks |
| Loose stone | Toolmaker | Turns flint from the baskets into mastered shapes and keeps two of each |
| Stick | Fire keeper | Feeds the home fire and cooks raw meat from the baskets |

**Stores:** baskets within 8 blocks of the home fire belong to the tribe. A basket has 18 slots and isn't locked, so other tribes can take from it.

**Needs:** each person eats one food item a day, from a basket or your hand, and needs the home fire burning at night. That's what "fed and warm" means. After a day without one of them, they work at half speed and don't think. After three days in a row they leave at dawn; the fire screen warns you a day before.

**The fire screen** (right-click the home fire with an empty hand):

- **Tell:** your untold discoveries and strange finds, and a button to tell them.
- **Think:** the ideas the tribe has heard, how far each is, and which one it works on.
- **People:** name, job, fed, warm.
- **Tribe:** its name, joining and leaving, "make this our home", and ending the age when it's possible.

## 8. Playing together

- **First time in a world:** if other tribes exist, you're asked whether to start your own or ask to join one.
- **Later:** at another tribe's home fire, "Ask to join". One of its players accepts or declines within 5 minutes, so somebody from that tribe has to be online. Until you're accepted, you're in your own tribe.
- **What you bring:** everything your tribe knows is pooled with theirs, and for an idea both are thinking about, the further one counts. If you were your tribe's last player, its people come too and its home is given up. Otherwise its people and home stay with the others.
- **Leaving:** at your home fire. You start a new tribe that knows everything the old one knows, without people or a home. The last player of a tribe can't leave it.
- Inside a tribe you can't hurt each other or your people. Between tribes, the server's PvP rule decides.
- You can use what another tribe made, but you can't make it until your own tribe knows how.

## 9. Death

- Everything you carried stays in your remains, marked with your name, where you fell.
- If your tribe has people, you choose who you become (after 15 seconds, the person nearest to home). You wake up in their place with their tool and items, and they're no longer a separate person.
- If there are none, you wake at your home fire, or at the world spawn if you have no home.
- Untold discoveries are lost and can be made again. What the tribe knows stays.
- With the `keep_inventory` rule on, you keep your things and leave no remains.
- A person who dies leaves remains with their name and items.

## 10. Ruins

### The last humanity

One kind of ruin, spread about 320 blocks apart on land: a sunken foundation 9 to 15 by 7 to 11 blocks, with one to three broken walls up to 4 high, rust-stained pillars, moss and earth over it. 60 to 80% of the original has crumbled away. The size, the damage and the overgrowth vary. Its concrete can't be broken with anything in this age. Each ruin holds two different strange finds out of the three, half buried in the rubble, where they can be picked up by hand. Two or three ruins are usually enough for all of them.

### Your own places

The game remembers every block a player or person places, and which tribe placed it. Nothing else ever decays. Places within 48 blocks of any tribe's home fire are safe, even while nobody is online. Everything else ages by the days since the last sign of life there: a home, a fire pit burning within 16 blocks, or a block being placed. So a hunting camp lasts as long as someone keeps lighting its fire.

| Stage | After | What happens |
|---|---|---|
| Left | 3 days | Fires go cold, straw beds fall apart, a third of the thatch falls |
| Overgrown | 8 days | The rest of the thatch falls. Half the logs rot away, the others turn rotten. Grass and moss spread over the floor |
| Buried | 20 days | All wood is gone. Up to two layers of earth cover the floor. Baskets and remains become buried remains that keep only what lasts: stone, flint, bone, tusk, ochre and strange finds |

- Hand prints never fade.
- Moving back stops the ageing but doesn't repair anything.
- Land that isn't loaded catches up when someone comes near.
- The fire screen says how far the home reaches, so players know what's safe.

## 11. Ending the age

**Possible when** the tribe knows at least 10 of the 12 discoveries, including Hands on the Wall; it has at least three members, players and people together; and there's a hand print within 48 blocks of the home fire. Hand prints are painted by right-clicking bare stone with red ochre.

**The question at the fire:** "Let the years pass? What you leave here will be a ruin when your children's children return. Take what you need." Every player of the tribe who's online has to agree.

**Then:**

1. The screen fades: "Our children fed the fire. Then their children. Then no one did."
2. All the tribe's places outside other tribes' homes become Buried. A grave with their name appears near the old fire for each of its people.
3. The players wake up in the morning, 200 to 400 blocks away, with everything they carried. Around them are as many people as before, with the same jobs and tools, but new names and faces.
4. The Chronicle closes the Stone Age and opens the next chapter: "The old ones tell of a valley where hands wait on the stone. I want to see if it is true." The page has an arrow that points to the old home.

This is where version 0.1 ends. The world stays playable, and version 0.2 starts from here.

## 12. Settings

Per world, on the server: `ruins.enabled` (on), `ruins.speed` (1.0), `cold.strength` (1.0), `thirst.strength` (1.0), `seasons.enabled` (on) and `seasons.days` (3 for each season).

Operators get commands to learn a discovery, add a person, move a player to another tribe, age a place and let the years pass.

## 13. Not in this version

Sickness beyond bad food and water, injuries, clay, children, burial, hostile tribes, trade, light you can carry, boats, own sounds or music (it reuses Minecraft's), recipes in JEI, translations and Fabric.

## 14. How it's built

- Mod id `evolutioncraft`, package `io.github.chabelabela.evolutioncraft`, Java 25. No other mod is required. Exact versions are in `docs/DEV_NOTES.md`.
- The server decides everything. Clients only send requests: tell, think about this, make this our home, name the tribe, ask, accept, leave, choose who to become, agree to end the age.

### Parts

| Package | Does | Uses |
|---|---|---|
| `world` | Section 1: rules, start, things on the ground, dark line | |
| `tribe` | Who belongs to which tribe, home, joining, leaving | |
| `knowledge` | Discoveries, telling, thinking, the Chronicle's content | `tribe` |
| `crafting` | Shaping stone, recipes that need a discovery, felling | `knowledge` |
| `fire` | Lightning, embers, fire pit, fire drill | `knowledge` |
| `animals` | Bodies, hides, wolves, mammoths | `knowledge`, `fire` |
| `survival` | Warmth, thirst, food, seasons | `fire`, `animals` |
| `people` | The person entity, jobs, needs, arrivals, and becoming someone else when you die | `tribe`, `fire`, `crafting` |
| `ruins` | The old ruin, strange finds, ageing, letting the years pass | `tribe`, `knowledge`, `people` |
| `client` | Screens, HUD and renderers. Nothing else may depend on it | all |

These rules are plain Java without Minecraft classes, so they can be tested on their own: strikes and shapes, warmth, thinking, discovery states, and ageing.

### Content as data

Later ages should mostly add files, not code. Discoveries (`knowledge`) and stone shapes (`knapping_shape`) are datapack registries. So are the kinds of old ruins (`old_ruin`: size, damage, where they appear, what can be found in them), because the owner wants to expand those most. What each block turns into at each stage is a data map (`weathering`). Texts are in the language file under `knowledge.evolutioncraft.<id>.title`, `.hint`, `.idea` and `.page`.

### Where things are saved

| What | Where |
|---|---|
| Tribes: players, people, home, known and told discoveries, thinking, mastered shapes, last lightning | One saved file on the overworld |
| Untold discoveries, warmth, wetness | On the player, sent only to that player |
| Placed blocks, their tribe, and the last sign of life | On the chunk |
| A person's items and position | On the entity. The tribe also keeps their name, job and needs, so the fire screen works when they're far away |

### Reused from Minecraft

Hidden advancements detect when a discovery happens, with our own triggers only where Minecraft has none. Also the campfire cooking recipe type, spears, the straw bed, the two-row container screen and the wall-decal block type (for hand prints).

### Art

Pixel art at 16 by 16 in Minecraft's own colours, made with code: about 25 items, 20 blocks, 8 people, one mammoth and hide clothes for each kind of animal. For the Chronicle, the cave wall and 17 drawings of 32 by 32, which look painted: the twelve discoveries, the three finds, the first page and the last.

## 15. When things go wrong

| Situation | What happens |
|---|---|
| No tree near enough for the lightning | It strikes the ground and leaves a smouldering log there |
| The player misses the ember | Another strike comes, at most every second evening |
| The home fire pit is destroyed | The home stays where it is. A new fire pit within 8 blocks takes its place |
| Everyone in the tribe has died | You go on alone, with everything the tribe knew |
| A person is far away when the home moves | They appear near the new home once their area loads and nobody is looking |
| No suitable land 200 to 400 blocks away when the years pass | Search up to 1,000 blocks. If there's still none, the tribe stays and only its places age |
| A player is offline when the years pass | They're moved, and see the same words, when they return |
| Two tribes' homes overlap | A place anyone lives in doesn't decay |
| Two players who died choose the same person | The first choice counts, and the other player chooses again |
| Someone opens a world that was made without the mod | A chat message says this world wasn't made for Evolution Craft and should be opened without it |

## 16. Testing

- **Plain tests (JUnit):** every shape can be finished in at most 8 strikes; the warmth table in section 5; thinking; discovery states; ageing stages.
- **Tests in the game (GameTest):** the world rules; each discovery's trigger; recipes before and after their discovery; fire pit fuel, rain and sleeping; wolves and fire; cutting up, dragging and eating a body; mammoths; thirst, spoiling and the seasons; each job; joining, leaving and pooling knowledge; dying into another person; each stage of decay; the years passing with one and with two tribes.
- **Screenshots:** the Chronicle, the fire screen, stone shaping, a person, a body, a mammoth, each season, a ruin and each stage of decay.
- **Play:** the first game described at the top, played from start to end.

**Version 0.1 is done when** all tests pass, the first game can be played from start to end on a dedicated server and alone, two players can do it as one tribe and as two, and the owner has played it and is happy with it.

## 17. Build order

Each step gets its own plan, ends with a game that starts and tests that pass, and can be done by a session that has only read these documents.

1. **Project and world:** Gradle project, automatic checks on GitHub, section 1.
2. **Discoveries:** tribes with players only, discovery states and the Chronicle, tried out with the test commands.
3. **Stone, cord and wood:** section 3.
4. **Fire, cold and food:** sections 4 and 5, the home, and telling the tribe at the fire.
5. **Animals:** section 6, and the flint knife.
6. **Wood, water and supplies:** the axe with a handle, trees that tip over, bare hands and charcoal from section 3, and thirst, food that spoils and smoking from section 5.
7. **Seasons:** the end of section 5.
8. **People:** arrivals, jobs, needs, thinking and the full fire screen (the rest of sections 2 and 7).
9. **Together and death:** sections 8 and 9.
10. **Ruins:** section 10.
11. **The end of the age:** section 11, then balancing from full playthroughs.
