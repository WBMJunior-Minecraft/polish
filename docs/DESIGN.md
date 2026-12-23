# Polish: design and feature list

Working draft, Dec 14, 2026. Minecraft 26.4, Fabric and NeoForge. Authors: WBMJunior and Claude. LGPL-3.0.

## What Polish is

One client mod that makes vanilla feel finished: small visual fixes, gentle animations, and
information the game already knows but doesn't show. It adds no items, blocks or mechanics,
and it never changes what the server sees. Every feature is its own module with its own switch.

Polish is the quality half of a pair with Optimize. Optimize owns speed; Polish owns how the
game looks, reads and feels. Nothing in Polish exists to make the game faster, and nothing in
Optimize changes how the game looks.

## Rules every module follows

1. **One job, one switch.** Each module does one thing and has its own Auto / On / Off setting.
2. **Changes apply live.** Polish's mixins are always present; each one checks its module's
   switch at run time. Flipping a switch in the settings screen takes effect at once, no restart.
3. **Steps aside on its own.** Each module lists the mods that already do its job (by mod id).
   When one of them is installed, the module's Auto setting means off, and its mixins are not
   applied at all, so the two never fight. Choosing On overrides that, with a warning.
4. **Client only, safe on any server.** Nothing needs Polish on the server. Where the server
   knows something the client doesn't (an item's real age), Polish uses the exact value in
   singleplayer and LAN-host play, and a careful estimate elsewhere. A small optional server
   half can make it exact on servers later.
5. **Vanilla look.** Animations are short (about 150 to 250 ms), ease out, and never delay input.
   Every colour, sprite and sound is vanilla's own.
6. **Original code.** Written from scratch against Minecraft's own code; nothing copied from the
   mods listed below. They are named only so Polish can step aside for them.
7. **Testable in the cloud.** Each module has a check in the Fabric client GameTests (a real
   client run headless under Xvfb), and a screenshot where the result is visual.

## Settings

- One screen, opened from Mod Menu (Fabric) or the mods list Config button (NeoForge).
- Grouped by area. Each row shows the choice and what it means right now, for example
  "Auto (off: Chat Animation is installed)". Hovering explains what the module does.
- Saved to `config/polish.properties` (plain text, one line per module).

## Feature list

Status: **1** = first batch (building now), **2** = next, **3** = later.

### Fixes (things vanilla gets visibly wrong)

| Module | What it does | Steps aside for | Status |
|---|---|---|---|
| fixes.item_gaps | Closes the see-through seams along the edges of flat item models (tools, swords, sticks) in hand and on the ground. Checked first that 26.4 still shows the gaps. | modelfix, nogapsinyoitems | 1 |
| fixes.tooltip_fit | Tooltips never run off the screen: long lines wrap to the room that's left, and a tooltip taller than the screen splits into pages, turning every 3 s by themselves and flipped with Shift+scroll or Page Up/Page Down (0.4.1; the arrow keys clashed with slot control), the name repeated on top and "◀ Page 2 of 3 ▶" at the bottom. Pages replaced shrinking in 0.3 at Wesley's word. | tooltipfix, itamio_tooltipfix | 1 |
| fixes.title_scroll | Titles, subtitles and action bar lines wider than the screen scroll back and forth inside it: rest 0.8 s, slide, rest, slide back. Fast enough to show the whole line once before the title fades, never slower than 40 screen pixels a second. From Wesley's /announce note (Dec 15). | none found | 0.3, extended 0.4, built |
| fixes.trim_one_line | Armor trim shows as one line ("Coast Armor Trim (Gold Material)") instead of three. | better-trim-tooltips, bettertrimtooltips, bettertrimtooltips263 | 2, built |

### Information (what the game knows but doesn't show)

| Module | What it does | Steps aside for | Status |
|---|---|---|---|
| info.despawn_blink | Dropped items blink in their last 20 seconds at three steady speeds (once a second, twice a second, five times a second for the last 5 s), each speed starting on a fresh blink. Exact in singleplayer; elsewhere timed from when you first saw the item. | cleardespawn, itamio_cleardespawn, clear-despawn-reworked | 1 |
| info.durability_warning | When the tool in your hand gets down to its last few uses, a short sound, a line above the hotbar and a pulsing red frame around the slot. Once per tool, re-armed after a repair. | tooldurabilitywarning, durability-warning, low-durability-warning | 1 |
| info.charge_indicator | The attack indicator (crosshair or hotbar, as set in vanilla options) also fills for bow draw, crossbow loading, trident wind-up and the cooldown of an item in either hand. A full charge holds the bar full until you let go. | enhanced_attack_indicator, enhanced_attack_indicator_reborn | 2, built |
| info.armor_detail | The armor bar shows enchantment glint and trim colour on each armor point. | detail armor bar ids | 3 |

### Animations (gentle motion where vanilla jumps)

| Module | What it does | Steps aside for | Status |
|---|---|---|---|
| anim.chat_slide | New chat lines slide up into place instead of appearing at once. | chatanimation, chatimpressiveanimation | 1 |
| anim.hotbar_slide | The hotbar's selection box glides between slots. | (resource-pack mods only; none to detect) | 1 |
| anim.screen_open | Inventory and container screens grow from 94% and rise 4 pixels into place over 0.14 s. The dim behind them stays still. 26.4 draws screens with no shared transparency, so it is a scale-in, not a fade. | none found | 2, built |
| anim.item_slide | Items that move from one slot to another in an open inventory (shift-click, number-key swap, recipe book, taking a crafted stack) glide from the old slot to the new one in 0.16 s, eased out, drawn above the other slots. Each frame the screen's slots are compared with the last frame; an item that turns up where the same item just left another slot slides from there. Items put down or picked up with the cursor just appear, as in vanilla. Not in the creative inventory, and not in a screen's first 0.3 s. Replaced the 0.2.0 pop after Wesley tried it (Dec 14). | none found | 2, built |
| anim.cursor_stack | The stack on your cursor eases toward the pointer and tilts slightly as it moves. | (to research) | 3 |

### Comfort (small conveniences)

| Module | What it does | Status |
|---|---|---|
| comfort.chat_history | Chat keeps 1,000 lines and 1,000 typed entries instead of 100, and leaving a world keeps them, with a gray "Left the world" marker. Steps aside for morechathistory, longerchathistory, infchathistory, chathistoryplus, dcch, chatpatches. | 2, built |
| comfort.mouse_tweaks | Shift + left drag across slots moves each stack passed (as shift-click would); the wheel moves one item: down sends one to the other side, up pulls one matching item back; Ctrl+wheel moves every matching stack on that side; left-drag starting on a matching stack with an item on the cursor collects that item from each slot passed (starting on an empty slot still spreads as in vanilla); holding the drop key while moving drops one item from each slot passed (Ctrl: whole stacks); Shift-clicking a villager trade repeats it up to 64 times. Ordinary clicks only, so any server works. Not in the creative inventory. Features picked from what Mouse Tweaks and Item Scroller offer; no code looked at or copied. Steps aside for mousetweaks, itemscroller. | 0.3, extended 0.4, built |

## What stays out

- Anything for speed (that is Optimize), anything a server must agree to, new content,
  keybind managers, minimaps and HUD info panels (well covered on 26.x).

## First batch (0.1 test build)

Framework (module list, step-aside rules, live switches, settings screen, Mod Menu and NeoForge
config button) plus seven modules: item_gaps, tooltip_fit, despawn_blink, sleep_blockers,
durability_warning, chat_slide, hotbar_slide. Wesley gets Fabric and NeoForge jars for 26.4 to
try before anything is published.

## Status (Dec 14, 22:40 CT)

- All seven first-batch modules are built. Source: `mods/clarity/src/`. Test jars:
  `mods/clarity/26.4-test/`. Screenshots: `mods/clarity/screenshots/`.
- Fabric: 11 unit tests and 10 in-game checks pass in a real headless client.
- NeoForge: a real client starts, joins a new world, and the settings screen opens from the
  mods list; checked by hand under Xvfb because NeoForge has no client test runner.
- Item seams are still in 26.4: with the fix off, 20 sky pixels show through a pickaxe in the
  test picture; with it on, none. NeoForge changes the method the fix hooks, so it has its own
  small hook there (`polish.neoforge.mixins.json`).
- Tooltips never shrink below a readable size (half size at most, none at GUI scale 1). A
  tooltip too tall even at that size still runs off the bottom; scrolling it is comfort.tooltip_scroll.
- The low-durability slot marker is a frame, not a fill: in 26.4 a fill lands on top of the item.

## Second batch (Dec 14, 23:00 CT)

Wesley said "Excellent, please proceed" on the feature list. Built: trim_one_line,
charge_indicator, screen_open, item_slide, chat_history (12 modules in all; sleep_blockers removed in 0.2.2, so 11 now). Fabric: 15 unit tests
and 15 in-game checks pass. NeoForge: checked by hand under Xvfb (trim tooltip, bow charge bar,
inventory opening, chat kept across leaving and rejoining a world), no mixin errors. On branch
`next-batch` of WBMJunior-Minecraft/polish.

## Name

Wesley picked **Polish** on Dec 14, after the first name, Clarity, turned out to be taken (the mod
id `clarity` belongs to a potion-effect HUD, and there is a Clarity shader and texture pack). The
Modrinth slug `polish` was free on Dec 14, and no mod on GitHub declares the id `polish`.
Mod id: `polish`. Package: `io.github.wbmjunior.polish`. Repo: WBMJunior-Minecraft/polish.

## 0.2.2 (Dec 14, 18:00 CT)

Wesley tried 0.2.0: everything worked. Monsters blocking sleep moved out of Polish at his word ("You can remove the feature from polish and leave it in Ask Why"), so Polish has 11 modules. Items slide between slots in place of the pop (0.2.1).

## 0.3.0 (Dec 15)

Wesley's Dec 15 test notes: tall tooltips become pages flipped with the arrow keys (he disliked
the shrinking); despawn blink in three steady speeds (it felt glitchy because the speed changed
continuously); new mouse tweaks; new long-title scrolling. 13 modules. Fabric: unit tests and 18
in-game checks pass. NeoForge: checked by hand under Xvfb (13 of 13 modules, scroll moved one
arrow, Shift-drag moved three stacks, a long action bar line scrolled), no mixin errors.

26.4 note: key codes are SDL scancodes now (left arrow is 80, right is 79, as in
`InputConstants`), not GLFW's 263 and 262.

## 0.4.0 (Dec 15)

Wesley said yes to all four extra mouse tweaks ("Yes, I love them all"): collect drag, Ctrl+scroll,
drop-key drag and repeated villager trades, all inside comfort.mouse_tweaks. Other mods were used as
feature examples only; no code looked at or copied. Fabric: unit tests and 22 in-game checks pass.

From his round 2 notes: big title text scrolled too fast to read (it was sped up to fit the
server's display time). Scrolling is now capped at about six letters and 120 screen pixels a
second, and a long title or action bar line stays up (up to 20 s more) until its end has shown
once. Credits now read WBMJunior (his word, Dec 15); the LICENSE copyright keeps his legal name.

## 0.4.1 (Dec 15)

Wesley's round 2 note: the arrow keys also move between slots, so tooltip pages needed another
input. His picks (all three): Shift+scroll flips pages (plain and Ctrl scroll stay mouse tweaks;
sideways scroll counts too, for systems that turn Shift+wheel sideways), pages turn by themselves
every 3 s while hovered (a manual flip restarts the 3 s), and Page Up/Page Down as a backup for
people who have trouble scrolling. Fixed along the way: on NeoForge, item tooltips go through
NeoForge's own tooltip method (which also takes the item), so they were never wrapped or paged
there; a NeoForge-only mixin now hooks it. Fabric: 22 in-game checks pass; NeoForge checked by hand.

## 0.4.2 (Dec 16)

Wesley's round 3 notes: tooltip pages work; he asked for key icons instead of the "Shift+scroll"
text (other mods used as examples only, own code). The page line now draws a small Shift key cap,
a plus and a mouse with its wheel lit, all from plain fills so there's no texture and it follows
the GUI scale. His item 3 (arrow keys no longer flip pages) couldn't be seen because the arrow
moves the selection to the next slot, which is vanilla; the in-game checks now press the right
arrow on a paged tooltip and check the page stays put.

A 2.1 s stall Optimize's freeze watcher logged at world creation had Polish's screen ease-in on
the stack, but the fills were vanilla's loading-screen chunk map: the ease-in returns at once for
any screen that isn't an inventory or chest. Polish draws nothing on that screen.

## 1.0.0 release kit (Dec 21)

Round 4: both Polish checks passed (pages, and the arrow key no longer moves the page). Release
prep: version 1.0.0, jars named polish-<loader>-26.4-1.0.0.jar, project links in both mod files,
CHANGELOG.md and MODRINTH.md (slug polish was free on Dec 21), LICENSE copyright in his legal name,
Wesley Myers. Fabric 22/22 checks pass; NeoForge by hand: 13/13 modules, Shift-click trade repeat
bought 3 trades from 64 wheat. Publishing, the Modrinth project and making the repo public are his.

## Space refills a trade (Dec 22, joins 1.0.0)

Wesley's ask: after a trade, Space fills the payment slots for the same trade again, so the mouse
stays on the result. Vanilla 26.4 already does this on its Repeat Recipe or Trade key (R by
default); Polish adds Space in the trade screen only, inside comfort.mouse_tweaks. Space is taken
before the screen hands it to a focused button or slot, and its release is held back too: in 26.4
letting go of Space over a focused slot clicks it, and after clicking the result that slot has
focus, so without this a refill also took one more trade (seen on NeoForge, caught by the new
in-game check). Enter still presses a focused button. Informed Villagers' haggle buttons are drawn,
not focusable, and work as before. 1.0.0 was not tagged yet, so this goes in 1.0.0.

## Bug hunt before 1.0.0 (Dec 22)

Each reproduced by a test that failed before the fix:
- A broken unicode escape in polish.properties made java.util.Properties throw IllegalArgumentException
  while mixins loaded, so the game would not start. Now reported as unreadable: defaults are used and
  the file is kept as polish.properties.bad (core test). Saving falls back to a plain move where the
  file system can't move atomically.
- Ctrl+scroll up over a stack in the inventory crafted from the 2x2 result slot when it showed the same
  item, using up the log (in-game check). Shift drags and drop-key sweeps had the same opening (quick-move
  or throw on a result slot), so all three now skip result slots that are made from other slots
  (Slot.Section.RESULT that can't take items back; furnace output and brewing bottles stay in play).
- The wheel over a bundle with items is vanilla's way to pick which item comes out; Polish took it and
  moved the bundle instead (in-game check).
Also: a Space press still held when the trade screen closed no longer eats a later Space release.

## Every 26.x version (Dec 23)

1.0.0 ships for 26.1.2 (also 26.1, 26.1.1), 26.2, 26.3 and 26.4 (also 26.4.1), Fabric and
NeoForge, with every feature on every version. `-Pmc=<version>` picks `versions/<mc>.properties`.
Code that differs lives in `common/src/compat/<area>/<variant>` with the same class names, so the
mixin lists don't change:
- gui (26.4 vs 26.1 to 26.3): 26.4 made slots focusable SlotWidgets and dropped the mouse position
  from screen drawing. Before it, the item slide skips an in-flight slot at the start of
  `extractSlot` (NeoForge moves item drawing into its own method there), the mouse tweaks find the
  slot under the mouse with `getHoveredSlot(x, y)` and add a key-release handler, and Space refill
  calls `postButtonClick()` again for the picked trade. Result slots are recognized by kind there,
  since `Slot.Section` is 26.4 only. The 26.4-only Space release swallow is harmless before it.
- hud (26.2 on vs 26.1): 26.1 has no Hud class; Gui is the HUD, and its chat listener is on Minecraft.
  The hotbar and durability hooks name their target calls loosely, since the render pipeline class
  and a DeltaTracker argument changed between versions.
- tooltip (26.4, 26.3, 26.1 to 26.2): the tooltip method took no gap flag, then a boolean, then a
  line count. NeoForge's item overload changed the same way (`neoforge/src/compat`).
Key codes need no special handling: everything uses InputConstants or KeyMapping matching.
Checked: Fabric in-game checks 25/25 on all four; NeoForge on all four by hand (start, long title,
low durability frame, trade + Space refill, item tooltip).
