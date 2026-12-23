<!-- Modrinth listing for Polish. Paste everything below the line into the
     project's Description; the other fields are listed here for reference.
     Name: Polish
     Slug: polish (free on Dec 21)
     Summary: Vanilla, polished. Small fixes, gentle animations and the information the game already knows, each one a switch you control.
     Categories: Utility, Decoration
     Environment: Client only (server: unsupported, not needed)
     Loaders: Fabric, NeoForge. Game versions: 1.21.1, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1
     (the release workflow tags each jar with every release of its line)
     Dependencies: none (Mod Menu optional on Fabric, for the settings screen)
     License: LGPL-3.0-only
     Source: https://github.com/WBMJunior-Minecraft/polish
     Issues: https://github.com/WBMJunior-Minecraft/polish/issues
-->
---

Polish fixes the small things vanilla gets visibly wrong, adds gentle animations where the game jumps, and shows information the game already knows but keeps to itself. Every feature is its own switch.

Minecraft 1.21.1 and 26.1 to 26.4, on Fabric and NeoForge, with the same features on every version. Client only: it works on any server, and the server never needs it. No other mods required.

## Fixes

- **Item model seams.** Closes the see-through cracks along the edges of flat item models, like tools and swords.
- **Tooltips fit the screen.** Long lines wrap to the room that's left, and a tooltip taller than the screen splits into pages. The item's name stays on top, pages turn by themselves every 3 seconds, and **Shift+scroll** (or **Page Up / Page Down**) flips them yourself.
- **Long titles scroll.** A title, subtitle or action bar message too wide for the screen scrolls back and forth so you can read all of it, and stays up until you have.
- **Armor trims on one line.** "Coast Armor Trim (Gold Material)" instead of three lines.

## Information

- **Despawning items blink** in their last 20 seconds, slow, then medium, then fast.
- **Low durability warning.** A short sound, a line above the hotbar and a pulsing red frame when a hotbar tool is down to its last few uses. Once per tool.
- **Charge and cooldown indicator.** The attack indicator also fills while you draw a bow, load a crossbow or ready a trident, and while an item in your hand cools down.

## Animations

- **Chat slides in.** New lines slide up into place.
- **Hotbar glides.** The selection box glides between slots.
- **Screens ease in.** Inventories and chests grow gently into place; the world behind stays still.
- **Items slide between slots.** Shift-clicks, number-key swaps and recipe-book fills glide instead of jumping.

## Comfort

- **Longer chat history.** 1,000 lines instead of 100, kept when you leave a world, with a "Left the world" marker.
- **Mouse tweaks.**
  - Hold Shift and drag across slots to shift-click every stack you pass.
  - Scroll over a stack to move one item across; Ctrl+scroll moves every matching stack.
  - With an item on the cursor, drag to gather that item from every slot you pass.
  - Hold the drop key and sweep across slots to drop one from each (Ctrl for whole stacks).
  - Shift-click a villager trade to buy it again and again, or press **Space** after a trade to refill its payment without moving the mouse.

## Settings

Open them from Mod Menu on Fabric, or the Config button in the mods list on NeoForge. Each feature is **Auto**, **On** or **Off**, and changes apply right away. **Auto** turns a feature off by itself when another installed mod already does the same job, so the two never fight. Saved in `config/polish.properties`.

## License

LGPL-3.0-only. Use it in any modpack, and fork it, as long as changes to Polish itself stay open source under the same license. By WBMJunior and Claude.

---

**Nothing in this world is permanent, but truths like math clearly are. I hope you see the order of our universe and realize its creator is intentional. He desires a relationship with you. Jesus loves you, died for you, and lives again that you can live again free from the chains of evil. He has transformed my life, I pray He transforms yours. God bless!**
