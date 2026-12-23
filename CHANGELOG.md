# Changelog

## 1.0.0

First release for Minecraft 1.21.1, on Fabric and NeoForge, with the same features as Polish for 26.x. Client only.

- **Fixes:** item model seams closed; tooltips wrap and split into pages that turn by themselves (flip with Shift+scroll or Page Up/Page Down); long titles and action bar lines scroll; armor trims on one tooltip line.
- **Information:** despawning items blink at three steady speeds; low durability warning; the attack indicator also shows bow, crossbow and trident charge and item cooldowns.
- **Animations:** chat lines slide in; the hotbar selection glides; inventories and chests ease in; items slide between slots.
- **Comfort:** 1,000 lines of chat history that survive leaving a world; mouse tweaks (Shift-drag, scroll to move one item, Ctrl+scroll, collect drag, drop-key drag, Shift-click to repeat a villager trade, Space to refill the trade you picked).
- Mouse tweaks never take from a crafting, trading or anvil result while sweeping or scrolling (that would use up the ingredients), and leave bundles alone.
- A damaged settings file no longer stops the game from starting: Polish uses the defaults and keeps the old file as `polish.properties.bad`.
- Every feature is Auto, On or Off. Auto steps aside when another installed mod already does the same job. Settings in Mod Menu (Fabric) or the mods list (NeoForge), saved in `config/polish.properties`.
