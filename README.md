# Polish

Vanilla, polished. Polish is a client-side mod for Minecraft 26.4 (Fabric and NeoForge) that fixes small things vanilla gets visibly wrong, adds gentle animations where the game jumps, and shows information the game already knows but keeps to itself. Every feature is its own switch.

## What it does

**Fixes**
- **Item model seams:** closes the see-through cracks along the edges of flat item models, like tools and swords. 26.4 still has them.
- **Tooltips fit the screen:** long tooltip lines wrap to the room that's left, and a tooltip taller than the screen shrinks to fit.
- **Armor trims on one line:** a trim takes one tooltip line, like "Coast Armor Trim (Gold Material)", instead of three.

**Information**
- **Despawning items blink:** dropped items blink in their last 20 seconds, faster near the end. Exact in singleplayer.
- **Monsters blocking sleep:** when the bed says "You may not rest now", the monsters stopping you glow for 10 seconds.
- **Low durability warning:** when a hotbar tool gets down to its last few uses, you hear a short sound, see a line above the hotbar, and its slot gets a pulsing red frame. Once per tool.
- **Charge and cooldown indicator:** vanilla's attack indicator also fills while you draw a bow, load a crossbow or ready a trident, and while an item in your hand cools down, like an ender pearl.

**Animations**
- **Chat slides in:** new chat lines slide up into place.
- **Hotbar glides:** the selection box glides between slots.
- **Screens ease in:** inventories and chests grow gently into place as they open. The world behind them stays still.
- **Items slide between slots:** shift-click, swap with a number key or let the recipe book fill the grid, and the items glide from where they were to where they went instead of jumping.

**Comfort**
- **Longer chat history:** chat keeps 1,000 lines instead of 100. Leaving a world no longer wipes it, and a gray "Left the world" line marks where you left.

## Settings

Open the settings from Mod Menu on Fabric, or the Config button in the mods list on NeoForge. Each feature is Auto, On or Off, and changes apply right away. Auto turns a feature off by itself when another installed mod already does the same job, so the two never fight. Settings are saved in `config/polish.properties`.

Polish is client only. It works on any server, and the server never needs it.

## Building

Java 25 is needed.

```
./gradlew build
```

The jars are in `fabric/build/libs` and `neoforge/build/libs`.

## Testing

`./gradlew :core:test` runs the unit tests. `scripts/run-client-xvfb.sh` starts a real Fabric client with no screen (under Xvfb) and runs the in-game checks in `fabric/src/gametest`, saving screenshots to `fabric/build/run/clientGameTest/screenshots`.

## Authors and license

Made by Wesley and Claude. Polish is licensed under the LGPL-3.0; see [LICENSE.md](LICENSE.md).

Nothing in this world is permanent, but truths like math clearly are. I hope you see the order of our universe and realize its creator is intentional. He desires a relationship with you. Jesus loves you, died for you, and lives again that you can live again free from the chains of evil. He has transformed my life, I pray He transforms yours. God bless!
