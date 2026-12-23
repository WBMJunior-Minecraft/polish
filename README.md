# Polish

Polish fixes the small things vanilla gets visibly wrong, adds gentle animations where the game jumps, and shows information the game already knows but keeps to itself. Every feature is its own switch, so you can keep only the ones you like.

## At a glance

- **Minecraft:** 1.21.1. This is the `1.21.1` branch, and the [`main` branch](https://github.com/WBMJunior-Minecraft/polish) is for 26.1 to 26.4.1
- **Loaders:** Fabric and NeoForge 21.1.60 or newer
- **Install on:** your own game only. It works on any server, and the server never needs it
- **Optional:** Mod Menu on Fabric, for the settings screen

## What it does

**Fixes**

- **Item model seams:** closes the see-through cracks along the edges of flat item models, like tools and swords. Newer NeoForge builds for 1.21.1 already close them, and there Polish leaves it to NeoForge.
- **Tooltips fit the screen:** long tooltip lines wrap to the room that's left, and a tooltip taller than the screen splits into pages. The item's name stays at the top of every page; pages turn by themselves every 3 seconds while you hover, and you can flip them yourself with Shift+scroll (or Page Up and Page Down). The yellow arrows at the bottom show which way there's more, and a little Shift key and mouse wheel show how to flip.
- **Long titles scroll:** a title, subtitle or action bar message too wide for the screen scrolls back and forth inside the screen, so you can read all of it, fast enough to show the whole line before it fades.
- **Armor trims on one line:** a trim takes one tooltip line, like "Coast Armor Trim (Gold Material)", instead of three.

**Information**

- **Despawning items blink:** dropped items blink in their last 20 seconds, at three steady speeds: slowly for the first 10 seconds, medium for the next 5, and fast for the last 5. Exact in singleplayer.
- **Low durability warning:** when a hotbar tool gets down to its last few uses, you hear a short sound, see a line above the hotbar, and its slot gets a pulsing red frame. Once per tool.
- **Charge and cooldown indicator:** vanilla's attack indicator also fills while you draw a bow, load a crossbow or ready a trident, and while an item in your hand cools down, like an ender pearl.

**Animations**

- **Chat slides in:** new chat lines slide up into place.
- **Hotbar glides:** the selection box glides between slots.
- **Screens ease in:** inventories and chests grow gently into place as they open. The world behind them stays still.
- **Items slide between slots:** shift-click, swap with a number key or let the recipe book fill the grid, and the items glide from where they were to where they went instead of jumping.

**Comfort**

- **Longer chat history:** chat keeps 1,000 lines instead of 100. Leaving a world no longer wipes it, and a gray "Left the world" line marks where you left.
- **Mouse tweaks:** hold Shift and the left button and drag across slots, and every stack you pass moves to the other side, as if you had shift-clicked each one. Scroll down over a stack to send one item to the other side; scroll up to pull one matching item back. Hold Ctrl while scrolling to move every matching stack at once. With an item on the cursor, press on a matching stack and drag to gather that item from every slot you pass. Hold the drop key and sweep across slots to drop one item from each (hold Ctrl too to drop whole stacks). In a villager's trade screen, Shift-click a trade to buy it again and again until you run out of payment, space or stock, or press Space after a trade to fill the payment slots for that trade again without moving the mouse. Works in any inventory except the creative one, on any server.

## How to use it

Most of Polish works by itself once it's installed. These are the controls worth knowing:

| Control | What it does |
| --- | --- |
| **Shift+scroll**, or **Page Up / Page Down** | Turns the pages of a long tooltip |
| **Shift+drag** across slots | Shift-clicks every stack you pass |
| **Scroll** over a stack | Moves one item across. **Ctrl+scroll** moves every matching stack |
| **Drag** with an item on the cursor, starting on a matching stack | Gathers that item from every slot you pass |
| **Hold the drop key** and sweep across slots | Drops one item from each. Add **Ctrl** for whole stacks |
| **Shift-click** a villager trade | Buys it again and again |
| **Space** after a villager trade | Refills the payment without moving the mouse |

## Settings

Open the settings from Mod Menu on Fabric, or the Config button in the mods list on NeoForge. Each feature is Auto, On or Off, and changes apply right away. Auto turns a feature off by itself when another installed mod already does the same job, so the two never fight. Settings are saved in `config/polish.properties`.

## Good to know

- On a server, the despawn blink is timed from when you first saw the item, so it can be a little off. In singleplayer it's exact.
- Mouse tweaks work in every inventory except the creative one.
- If another mod does the same job as a Polish feature and Auto doesn't notice, please set that feature to Off.

Everything Polish does on 26.x it also does on 1.21.1, and `config/polish.properties` is the same file on both. Two small things follow the game: 1.21.1's bundles don't use the mouse wheel, so Polish just leaves bundles alone when you scroll over them, and NeoForge for 1.21.1 already wraps long tooltip lines by itself, so there Polish only adds the pages.

## Building

### Jars

| Jar | Runs on |
| --- | --- |
| `polish-fabric-1.21.1-1.0.0.jar` | Minecraft 1.21.1 with Fabric |
| `polish-neoforge-1.21.1-1.0.0.jar` | Minecraft 1.21.1 with NeoForge 21.1.60 or later |

### Building them

Java 21 is needed.

```
./gradlew build
```

The jars are in `fabric/build/libs` and `neoforge/build/libs`. The version's settings are in `versions/1.21.1.properties`. To keep the feature classes the same as on `main`, `compat/GuiGraphicsExtractor` offers the drawing calls 26.x has on top of 1.21.1's; the mixins are where the two branches differ.

### Testing

`./gradlew :core:test` runs the unit tests. `scripts/run-client-xvfb.sh fabric` (or `neoforge`) starts a real client with no screen (under Xvfb) and runs the in-game checks in `common/src/clienttest`, saving screenshots to `<loader>/runs/clienttest/screenshots`. Fabric has no client game test API for 1.21.1, so that folder brings a small one of its own that works on both loaders.

What changed in each version is in [CHANGELOG.md](CHANGELOG.md), and releasing is described in [RELEASING.md](RELEASING.md). The design notes are in [docs/DESIGN.md](docs/DESIGN.md).

## Credits

Made by WBMJunior, with Claude as co-author.

## License

Copyright (C) 2026 Wesley Myers

Polish is licensed under the GNU Lesser General Public License, version 3 only (LGPL-3.0-only). You're welcome to use it in any modpack or server, and to fork it, as long as changes to the mod itself stay open source under the same license. The terms are in [LICENSE.md](LICENSE.md), and the GPL-3.0 text they build on is in [COPYING](COPYING).

---

Nothing in this world is permanent, but truths like math clearly are. I hope you see the order of our universe and realize its creator is intentional. He desires a relationship with you. Jesus loves you, died for you, and lives again that you can live again free from the chains of evil. He has transformed my life, I pray He transforms yours. God bless!
