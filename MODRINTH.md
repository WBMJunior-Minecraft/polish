<!--
Modrinth page for Polish. Paste everything below this comment into the project's Description.
This copy already lists Minecraft 1.21.1. Use it once the 1.21.1 version is released, and copy it to the main branch then.

Name: Polish
Slug: polish
Summary: Small fixes, gentle animations and the information the game already knows, for any server you play on. Every feature is a switch you control.
Categories: Utility, Decoration
Environment: Client only
License: LGPL-3.0-only
Source: https://github.com/WBMJunior-Minecraft/polish
Issues: https://github.com/WBMJunior-Minecraft/polish/issues
-->

Polish fixes the small things vanilla gets visibly wrong, adds gentle animations where the game jumps, and shows information the game already knows but keeps to itself. Every feature is its own switch, so you can keep only the ones you like.

## At a glance

- **Minecraft:** 1.21.1, and 26.1 to 26.4.1, with the same features on every version
- **Loaders:** Fabric and NeoForge
- **Install on:** your own game only. It works on any server, and the server never needs it
- **Optional:** Mod Menu on Fabric, for the settings screen

## What it does

**Fixes**

- **Item model seams:** closes the see-through cracks along the edges of flat item models, like tools and swords.
- **Tooltips that fit the screen:** long lines wrap to the room that's left, and a tooltip taller than the screen splits into pages. The item's name stays on top, and pages turn by themselves every 3 seconds.
- **Long titles scroll:** a title, subtitle or action bar message too wide for the screen scrolls back and forth, and stays up until you've been able to read all of it.
- **Armor trims on one line:** "Coast Armor Trim (Gold Material)" instead of three lines.

**Information**

- **Despawning items blink** in their last 20 seconds: slow, then medium, then fast.
- **Low durability warning:** a short sound, a line above the hotbar and a pulsing red frame when a hotbar tool is down to its last few uses. It warns you once per tool.
- **Charge and cooldown indicator:** the attack indicator also fills while you draw a bow, load a crossbow or ready a trident, and while an item in your hand cools down.

**Animations**

- **Chat slides in:** new lines slide up into place.
- **The hotbar glides:** the selection box glides between slots.
- **Screens ease in:** inventories and chests grow gently into place, while the world behind stays still.
- **Items slide between slots:** shift-clicks, number-key swaps and recipe-book fills glide instead of jumping.

**Comfort**

- **Longer chat history:** 1,000 lines instead of 100, kept when you leave a world, with a "Left the world" marker.
- **Mouse tweaks:** move, gather, drop and trade whole rows of items with a drag or a scroll.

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

Open the settings from Mod Menu on Fabric, or the Config button in the mods list on NeoForge. Changes apply right away and are saved in `config/polish.properties`.

Each feature is **Auto**, **On** or **Off**. Auto turns a feature off by itself when it finds another installed mod that already does the same job, so the two don't fight.

## Good to know

- On NeoForge, 1.21.1 needs 21.1.60 or newer.
- On a server, the despawn blink is timed from when you first saw the item, so it can be a little off. In singleplayer it's exact.
- Mouse tweaks work in every inventory except the creative one.
- If another mod does the same job as a Polish feature and Auto doesn't notice, please set that feature to Off.

## Thank you

Thank you for giving Polish a try. If something isn't working or you have an idea, please feel free to tell me on [GitHub](https://github.com/WBMJunior-Minecraft/polish/issues).

Made by WBMJunior, with Claude as co-author. Licensed under LGPL-3.0: you're welcome to use it in any modpack, and to fork it, as long as changes to the mod itself stay open source under the same license.

---

Nothing in this world is permanent, but truths like math clearly are. I hope you see the order of our universe and realize its creator is intentional. He desires a relationship with you. Jesus loves you, died for you, and lives again that you can live again free from the chains of evil. He has transformed my life, I pray He transforms yours. God bless!
