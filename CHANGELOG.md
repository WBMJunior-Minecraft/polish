# Changelog

## 1.0.0

First release, for Minecraft 26.1, 26.2, 26.3 and 26.4 on Fabric and NeoForge, with the same features on each. Client only. There is one jar per version and loader: the 26.1 jar runs on 26.1 to 26.1.2, and the 26.4 jar on 26.4 and 26.4.1.

- **Fixes:** item model seams closed; tooltips wrap and split into pages that turn by themselves (flip with Shift+scroll or Page Up/Page Down); long titles and action bar lines scroll; armor trims on one tooltip line.
- **Information:** despawning items blink at three steady speeds; low durability warning; the attack indicator also shows bow, crossbow and trident charge and item cooldowns.
- **Animations:** chat lines slide in; the hotbar selection glides; inventories and chests ease in; items slide between slots.
- **Comfort:** 1,000 lines of chat history that survive leaving a world; mouse tweaks (Shift-drag, scroll to move one item, Ctrl+scroll, collect drag, drop-key drag, Shift-click to repeat a villager trade, Space to refill the trade you picked).
- Mouse tweaks never take from a crafting, trading or anvil result while sweeping or scrolling (that would use up the ingredients), and leave the wheel to vanilla over a bundle with items in it.
- Shift-click on a villager's trade makes only that trade, and stops when you can't pay for it any more.
- The wheel puts things in a furnace where Shift-click would: what can be smelted on top, fuel below.
- A touchpad or a free-spinning wheel moves one item per notch, like a normal wheel.
- Works beside mods that blur or skip the background of screens, and beside more chat mods.
- A damaged settings file no longer stops the game from starting: Polish uses the defaults and keeps the old file as `polish.properties.bad`.
- Every text reads properly on Fabric without Fabric API too, where the game doesn't load a mod's language file.
- Every feature is Auto, On or Off. Auto steps aside when another installed mod already does the same job. Settings in Mod Menu (Fabric) or the mods list (NeoForge), saved in `config/polish.properties`.
