# Evolution Craft: game design

The design of the whole game. Each version has its own detailed spec in `docs/superpowers/specs/`.

## The game in short

You start as what looks like one of the first humans, alone and with nothing. You gather a tribe and lead it from the first sharp stone to the stars. There are no monsters and no magic: what can kill you is cold, hunger, animals and, later, other tribes.

Along the way you find things nobody in your tribe could have made. Slowly you realise that you aren't the first humanity. You're what's left of the last one.

The starting point is Vintage Story: crafting with your hands and a slow climb through real technology. Evolution Craft has to go further (Vintage Story is expected to stop around early steam power) and avoid a weakness its players describe, that the ages after bronze add little that's new.

## Rules for every feature

1. **Each age changes how you live.** A better number on a tool isn't an age.
2. **Each age creates the need for the next.** Fire draws people, people need food, food needs farms.
3. **First by hand, then handed over.** You do a thing yourself until you've mastered it. After that your tribe, and later your machines, can do it for you.
4. **The world remembers.** What you leave behind stays in the world and decays.
5. **There's always a hint.** The Chronicle never leaves a player without something to try next.
6. **Real, not fantasy.** If it couldn't exist in our world, it isn't in the game. The last age may speculate, but it has to be plausible.
7. **Players work it out themselves.** The story shows clues. It doesn't explain what a player can conclude alone.

## Story

**What players believe at first:** this is human evolution from the very beginning.

**What's true:** an earlier humanity got at least as far as we have, and collapsed. The tribes are its descendants, thrown back to the Stone Age. That's why everyone looks like a modern human from the first day.

**How it comes out:** each age lets the tribe understand one more clue (see the table of ages). The clues are what a civilisation would really leave behind: concrete, rust, glass, a thin layer of soot in the ground, ore that's already been mined, and things on the Moon, where nothing weathers.

**The voice:** the tribe itself writes the Chronicle. In the Stone Age it has few words and describes what it sees, so the player often recognises something long before the tribe does: a stone with "one face, flat like still water" is concrete. Over the ages the writing turns into records, letters, science and logs. Old finds get new pages once the tribe can understand them.

**The ending:** in the last age you learn why the last humanity fell, and your tribe faces the same choice. It repeats the mistake or breaks the cycle.

**Still open:** what exactly caused the fall. It has to fit every clue already placed: the soot, the empty ore seams, the repeating signal and the archive on the Moon.

## Systems that run through every age

### Learning

1. You do or see something in the world, and that makes a **discovery** possible.
2. Simple discoveries you understand at once, with your own hands.
3. Bigger ones start as an idea. You tell the tribe at the evening fire and choose which idea it thinks about next. Thinking takes some evenings, and fewer when more people are there, fed and warm.
4. When the tribe knows enough, it can end the age.

Step 3 is the part that plays like a research tree. It grows with the ages: the evening fire, then elders and apprentices, scholars, universities and laboratories.

### Survival

The owner's model for the survival part is a video of 68 seconds: ["I added Extreme realism to Minecraft!"](https://www.instagram.com/reel/DhdkbKQSauO/) by mynekraft01. In the owner's words: "it is what I want for the survival part, but ours will be better because we have lore and more features."

What the video shows, in its order, and what we have after build step 5. The owner agreed to the last column on 2026-12-27.

| The video | Ours after step 5 | Decided |
|---|---|---|
| Punching a tree costs health, and the tree doesn't notice | Bare hands do nothing to a tree | 0.1: it hurts too |
| Gravel hides flint. One hit on a rock splits it into two blades | Flint lies on the ground, and gravel gives it as in Minecraft. You shape it strike by strike | Keep ours |
| A blade on a stick is a knife. It cuts grass, and three strands make a rope | Built: a flake cuts grass, three fibres make a cord, and both together a flint knife that lasts longer | Keep ours |
| The rope ties the other blade to a stick, and that's the axe | A hand axe without a handle | 0.1: an axe with a handle, opened by Bound Stone |
| The whole tree tips over to one side and lies there | The whole tree comes down, as items at its foot | 0.1: it tips over, away from you, lies there as logs, and hurts whoever stands in its way |
| A stack of logs burns into charcoal | Nothing | 0.1: wood that burns under earth |
| Thirst has its own bar. River water is poison until it has gone through sand, gravel and charcoal | Nothing | 0.1: thirst, water that can make you ill, a filter in a basket, a water skin made of hide |
| Iron comes out of the rock in crumbs, nine make a lump, two ingots make a cleaver | Nothing | 0.3 and 0.4, the ages of metal |
| A dead cow stays a cow. You haul it home, hang it up and cut it open: heart, lungs, kidneys. Without a grate the floor turns red | Built: the body stays, you drag it with a cord and cut it up. Blood on the ground draws wolves | 0.3: hang it up, a cleaver, and a grate |
| A goat becomes a rug, and the rug becomes a coat | Built: a hide can lie on the floor or be worn, and looks like its animal | Keep ours |
| It snows. Trees lose their leaves, and every crop has its season | Nothing | 0.1: seasons, with a winter that takes the berries. 0.2: crops by season |
| Seeds only sprout under a roof in winter | Nothing | 0.2, with the first farms |
| In winter you eat what was dried in the smoker | Food never spoils. Only hides are smoked | 0.1: raw food spoils, smoked food keeps |
| Going out in a T-shirt means freezing | Built: warmth, frost, clothes | Keep ours |
| The flint axe snaps, and you start again | Tools wear out and break | Keep ours |
| It works on the ender dragon too | No dragon, by rule 6 | Leave out |

How each of these works in version 0.1 is in the Stone Age spec.

### The Chronicle

The in-game book: the story so far, what the tribe knows, hints about what's close, and what's needed for the next age. It looks like its age, from a painted cave wall through clay tablets, scrolls and printed books to a screen.

### Tribes and players

Players choose whether they share a tribe.

- Everyone starts as the founder of their own tribe, or asks to join one that exists.
- You can change your mind later, at a tribe's home fire. A player of that tribe has to accept you.
- Each tribe has its own people, home, knowledge and age. Tribes in one world can be in different ages.
- When tribes merge, they pool what they know.
- You can use things another tribe made. You can't make them until your own tribe knows how.
- Trade and war between tribes become part of the game in the Bronze Age.

### Homes and ruins

- Places a tribe lives in never decay, even while nobody is online.
- Places it leaves fall apart, get overgrown and end up buried. In later ages they can be dug up.
- When a tribe ends an age, generations pass. Everything it left behind becomes a ruin at once. Other tribes' places aren't touched.

### Ruins of the last humanity

The part the owner most wants to expand after the first version. Version 0.1 has one kind of ruin with three strange finds. What to add after that is still open, so talk it through with the owner before designing it.

### Death

You carry on as someone else in your tribe. Your body stays where it fell, with your things. Discoveries you hadn't told the tribe die with you; what the tribe knows is safe.

## The ages

One version per age. Each has to be complete by itself and end where the next begins.

| Version | Age | How life changes | What you find out |
|---|---|---|---|
| 0.1 | Stone Age | Wandering, hunting, keeping a fire alive | Someone once made perfectly straight stones |
| 0.2 | First farms | Settling down: crops, animals, clay | A thin dark line runs through the earth everywhere |
| 0.3 | Bronze Age | Metal, the first town, trade and war with other tribes | The easy ore has already been dug out |
| 0.4 | Iron Age and antiquity | Steel, roads, laws, writing | Their writing can be copied but not read |
| 0.5 | Middle Ages to Renaissance | Wind and water power, guilds, printing, sailing | The same ruins stand on every coast |
| 0.6 | Industrial Age | Coal, steam, railways, factories | The dark line is soot from their factories |
| 0.7 | Electric Age | Power grids, oil, cars, radio, flight | One of their signals is still repeating |
| 0.8 | Atomic and computer age | Reactors, computers, rockets | Computers finally let you read their writing |
| 0.9 | Space Age | The Moon and Mars | Their archive is on the Moon, where nothing rots |
| 1.0 | Future | Fusion, robots, AI | Why they fell, and whether you will too |

## Decisions

Settled unless the owner reopens them. "Owner" means the owner chose it; "accepted" means it was proposed and the owner agreed; "default" was decided along the way without asking, and can change without asking.

| Date | Decision | By | Why or what to know |
|---|---|---|---|
| 2026-12-25 | Minecraft 26.4.1 with NeoForge | Owner | Newest version. NeoForge is still in beta for it, and Create, Patchouli and KubeJS don't exist there |
| 2026-12-25 | "Humanity did this before" is the main story, with a tribe to lead and your own camps turning into ruins | Owner | Three story options combined |
| 2026-12-25 | No monsters, magic, villagers, Nether or End | Owner | A fully realistic world |
| 2026-12-25 | Learning by living, with a small part that works like a research tree | Owner | See Learning |
| 2026-12-25 | The first version is the Stone Age with survival, tribe, ruins and Chronicle all in a basic form | Owner | Chosen over adding them one by one |
| 2026-12-25 | Players choose whether they share a tribe | Owner | Replaced the proposal of one shared tribe per world |
| 2026-12-25 | The ten ages above, one version each | Accepted | Each age has to be playable by itself |
| 2026-12-25 | Death makes you someone else in the tribe | Accepted | Makes the tribe matter, and leaves graves to find later |
| 2026-12-25 | Lived-in places never decay | Accepted | Nobody should lose a base they still use |
| 2026-12-25 | The mod changes the whole game and needs its own profile; early worlds may not carry over | Accepted | Say so clearly wherever the mod is offered |
| 2026-12-25 | Textures and models are made with code for now | Accepted | An artist can replace them later |
| 2026-12-25 | The Stone Age spec is approved | Owner | Build it in the order of its section 17 |
| 2026-12-25 | After the first version, the ruins of the last humanity are what gets expanded most | Owner | Version 0.1 keeps its one kind of ruin. What to add is still open |
| 2026-12-25 | No fantasy landscape: the deep dark, mushroom islands, the pale garden, giant mushrooms and glowing cave plants are gone | Accepted | Rule 6. Real land takes their place. Later versions can't change land that's already explored |
| 2026-12-25 | Minecraft's tutorial ends after moving and looking around | Accepted | The rest tells players to punch a tree and make planks, and neither works here |
| 2026-12-25 | The bar that points to other players is off | Accepted | It gives away where everyone is, and it sits where the warmth display goes. A server can still switch it on |
| 2026-12-25 | The ice crystals in ice caves stay, with a different purpose | Owner | Which purpose is still open. Until then they're as in plain Minecraft |
| 2026-12-25 | A discovery makes no sound | Owner | It was suggested because the line above the hotbar is easy to miss |
| 2026-12-26 | Claude may accept Minecraft's EULA for the owner where a test needs it | Owner | A normal server doesn't start without it |
| 2026-12-25 | A discovery writes its name above the hotbar. In the Chronicle, a red dot marks what you haven't looked at yet, and it opens there | Default | The spec doesn't say how you notice that something is new |
| 2026-12-25 | What isn't finished says in the Chronicle what to do with it: "Only I know this. If I die, it is gone. I will tell it at the fire." and "We think about it in the evening, at the fire." | Default | Two lines that aren't in the spec |
| 2026-12-25 | Cooked fish doesn't count for Cooked Meat | Default | Its hint and its page are about meat |
| 2026-12-25 | When you play alone, the game pauses while the Chronicle is open | Default | As with Minecraft's own books |
| 2026-12-25 | No other mod is required | Default | Less can break on a beta loader. Revisit if a library saves real work |
| 2026-12-26 | A shape of stone counts whichever way round it lies. Its outline points away from you and can be switched off again | Default | The spec doesn't say either |
| 2026-12-26 | While the outline of a mastered shape is on the stone, strikes that would spoil that shape do nothing | Default | Holding the button strikes too, and a slip shouldn't break the stone. Without the outline you can strike as you like |
| 2026-12-26 | Breaking a stone on the ground gives what it is: the whole flint, the finished tool, or 2 flakes | Default | Nobody should lose a finished tool by hitting it |
| 2026-12-26 | The recipe book shows what your discoveries open. No message says so | Default | Minecraft's message comes with a sound |
| 2026-12-26 | Only real trees fall, so there have to be leaves on them that nobody put there. The whole tree falls even if the axe breaks on the way, and everything lands at its foot | Default | A house made of logs has to stay up |
| 2026-12-26 | The hand axe cuts one log as fast as Minecraft's wooden axe. It hits 1.2 times per second, the flake and the scraper 2 times | Default | The spec only gives uses and damage |
| 2026-12-26 | Ferns and dry grass give fibre too | Default | They look like something you could twist |
| 2026-12-26 | Thatch and baskets burn. A basket that's broken drops what was in it | Default | Thatch burns like Minecraft's hay |
| 2026-12-27 | The survival part follows the video "I added Extreme realism to Minecraft!", only better, because of the story and the other features | Owner | See Survival |
| 2026-12-27 | What the video adds comes in as proposed: trees that tip over, a knife and an axe with a handle, cutting up animals, thirst, food that spoils and seasons in version 0.1, crops by season in 0.2, ore in crumbs and the cleaver with the metals | Accepted | Two more build steps for 0.1. The Stone Age spec says how it works |
| 2026-12-27 | When somebody tells the tribe something new, the others get a short line about it above the hotbar, without a sound | Default | The spec doesn't say how they notice |
| 2026-12-27 | The first fire a tribe lights becomes its home, and a line says so to everyone in the tribe. At another fire you can move there with a button, but not where another tribe lives. Who joins a tribe comes to its home | Default | Nobody should lose their home to a click of somebody else |
| 2026-12-27 | Telling needs a burning fire. If it only glows, it needs wood first | Default | The spec says "at your burning home fire" |
| 2026-12-27 | The game goes on while you sit at the fire, also when you play alone | Default | The meat keeps cooking, and evening comes |
| 2026-12-27 | A fire that only glows still counts as alive: it gives embers, and it teaches how a fire lives through the night. For that it has to be lit before the last colour has left the sky, about 90 seconds after the lightning | Default | Lightning only comes at sunset, so the first evening would never count otherwise |
| 2026-12-27 | Rain puts a fire out after 30 seconds without a break, and every shower counts from the beginning. Snow doesn't put it out, and rain doesn't put out a tree that lightning has struck | Default | The spec says 30 seconds of rain. The first fire shouldn't be lost before anyone gets there |
| 2026-12-27 | Wood in a fire pit that somebody breaks is lost, and food falls out | Default | Wood that has burnt can't be picked up |
| 2026-12-27 | Meat that's half cooked when the fire goes out stays where it is, and goes on when the fire burns again | Default | Nobody loses their food |
| 2026-12-27 | After a day the struck log is only charred. It stays in its tree and drops nothing | Default | The spec only says that it burns for one day |
| 2026-12-27 | The recipe for a fire pit comes with Sharp Edge, and only the recipe for the fire drill needs Kindling. Carrying embers, using a drill and smoking hides work for everyone who has the things | Default | The first ember needs a place to go |
| 2026-12-27 | Looking away stops the fire drill | Default | As with Minecraft's brush |
| 2026-12-27 | Only fire pits keep you warm, no campfires, lava or torches | Default | The spec only names fire pits. None of the others is found or made in this age |
| 2026-12-27 | Leaves keep the rain off, but they aren't a roof | Default | Otherwise every forest would be a house |
| 2026-12-27 | Night is as long as you could sleep. At 0 warmth, the first damage comes after 8 seconds | Default | The spec doesn't say when they begin |
| 2026-12-27 | Warmth is a bar where Minecraft shows experience. A small flame or snowflake over it says which way it's going. Below 30 it turns to ice, and at 0 the hearts look frozen | Default | The spec only asks for frost at the edges |
| 2026-12-27 | Hide clothes protect and wear like leather clothes | Default | The spec only says how warm they are |
| 2026-12-27 | Young animals leave no hide | Default | As with leather in Minecraft |
| 2026-12-27 | Animals leave hides already in build step 4 | Default | Without hides there are no clothes, and cold land would stay closed until step 5 |
| 2026-12-27 | Wild wolves turn round about 14 blocks from a burning fire, also when they hunt somebody. Tame wolves aren't afraid of it, and a fire that only glows keeps none away | Default | They're fast, so this keeps them 10 blocks away |
| 2026-12-27 | Raw tropical fish is as risky as other raw fish, and it can't be cooked | Default | It can't in Minecraft either |
| 2026-12-27 | The strength of the cold can be set from 0 to 10, for all worlds or for one. 0 switches it off | Default | The spec asks for the setting, but not how far it goes |
| 2026-12-27 | How thirst, spoiling food, smoking, charcoal, the axe with a handle and the seasons work, with all their numbers | Default | The owner agreed to have them and left the details to Claude. They're in the Stone Age spec, sections 3 and 5 |
| 2026-12-31 | Animals that leave no meat in Minecraft, like horses, wolves and goats, give "Raw Meat". It's worth as much as beef and can be cooked. Raw innards always make you ill | Default | The spec says so. Only the name is new |
| 2026-12-31 | Innards are one thing in the inventory, not a heart, a liver and kidneys | Default | One portion from each animal, as in the spec |
| 2026-12-31 | One look for each kind of animal: every horse gives the same brown hide, and every sheep a white one | Default | Otherwise there would be hundreds of pictures |
| 2026-12-31 | If clothes are made from as many hides of one animal as of another, the first one in the grid decides | Default | The spec says what most hides are |
| 2026-12-31 | The hood shows the face of its animal, with ears and horns, for everyone who sees you | Default | The spec says painted on |
| 2026-12-31 | Cows count as big when you drag them, goats, sheep, pigs, wolves and foxes as small | Default | The spec only says small and big |
| 2026-12-31 | You can only drag one animal at a time. The cord comes off when you're more than 10 blocks away, die or leave, and then it lies next to the animal | Default | Nobody should lose a cord |
| 2026-12-31 | What an animal carried, like a saddle or a chest, falls down at once | Default | It isn't part of its body |
| 2026-12-31 | Wolves leave the hide and the bones. However many there are, a piece of meat is enough for them for 10 seconds | Default | The spec says a piece every 10 seconds |
| 2026-12-31 | Where there's only blood, wolves sniff at it and leave again. They don't care about bodies near a burning fire | Default | The spec only says that they come |
| 2026-12-31 | Wolves have to see you to hunt you, so a hut hides you. Pups don't hunt. When it gets light, they let go | Default | The spec only says at night and within 24 blocks |
| 2026-12-31 | Before a charge, a mammoth turns to you and trumpets for 1.5 seconds. It runs in a straight line, so you can step aside. Then it rests for 2 seconds | Default | The spec only says how much damage it does. This way you can win with your feet |
| 2026-12-31 | Whoever hurt a mammoth has helped to kill it, also somebody from another tribe | Default | The spec only speaks of your own tribe |
| 2026-12-31 | In cold land there's about one herd of mammoths every 250 blocks | Default | The spec only says where they live. This way you find them, but they stay special |
| 2026-12-31 | There are no young mammoths | Default | Nobody asked for them yet |
| 2026-12-31 | Two players in one tribe discover Others Like Us as soon as the tribe has understood fire, even if they met before that | Default | Otherwise friends who start together could never find it |
| 2026-12-31 | A rug lies on one block and reaches half a block farther with its head and its tail. A click picks it up. It warms you wherever it's under you | Default | The spec only says on the ground under you |
| 2026-12-31 | Sounds of animals and mammoths are Minecraft's own, some of them deeper, with their own subtitles | Default | The spec says no own sounds in this age |
