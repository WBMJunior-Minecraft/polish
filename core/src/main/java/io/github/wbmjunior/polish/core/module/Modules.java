package io.github.wbmjunior.polish.core.module;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Every module Polish ships, in settings-screen order. */
public final class Modules {
    private Modules() {}

    public static final List<PolishModule> ALL = List.of(
            new PolishModule("fixes.item_gaps", true, Set.of("modelfix", "nogapsinyoitems"),
                    "Closes the see-through seams along the edges of flat item models, like tools and swords."),
            new PolishModule("fixes.trim_one_line", true,
                    Set.of("better-trim-tooltips", "bettertrimtooltips", "bettertrimtooltips263"),
                    "Armor trims take one tooltip line instead of three: the pattern and its material together."),
            new PolishModule("fixes.tooltip_fit", true, Set.of("tooltipfix", "itamio_tooltipfix", "tooltipscroll", "smart_tooltip_scroll"),
                    "Keeps tooltips on the screen: long lines wrap, and a tooltip taller than the screen splits into pages that turn by themselves, or flip with Shift+scroll or Page Up/Down."),
            new PolishModule("info.despawn_blink", true,
                    Set.of("cleardespawn", "itamio_cleardespawn", "clear-despawn-reworked"),
                    "Dropped items blink in their last 20 seconds: slowly, then faster, then fast, so you can tell how close they are to vanishing."),
            new PolishModule("info.durability_warning", true,
                    Set.of("tooldurabilitywarning", "durability-warning", "low-durability-warning", "lowdurabilitywarning",
                            "durabilitywarning"),
                    "Warns you once, with a sound and a line above the hotbar, when the tool in your hand is about to break."),
            new PolishModule("info.charge_indicator", true,
                    Set.of("enhanced_attack_indicator", "enhanced_attack_indicator_reborn"),
                    "The attack indicator also fills while you draw a bow, load a crossbow or ready a trident, and while an item in your hand cools down."),
            new PolishModule("anim.chat_slide", true, Set.of("chatanimation", "chatimpressiveanimation"),
                    "New chat lines slide up into place instead of appearing all at once."),
            new PolishModule("anim.hotbar_slide", true, Set.of(),
                    "The hotbar's selection box glides between slots."),
            new PolishModule("anim.screen_open", true, Set.of("smoothgui", "flow"),
                    "Inventories and chests ease in as they open instead of appearing all at once."),
            new PolishModule("anim.item_slide", true, Set.of("smoothswapping"),
                    "Items slide from slot to slot when you shift-click, swap with a number key, or let the recipe book fill the grid."),
            new PolishModule("comfort.chat_history", true,
                    Set.of("morechathistory", "longerchathistory", "infchathistory", "chathistoryplus", "dcch", "chatpatches"),
                    "Chat keeps 1,000 lines instead of 100, and keeps your messages and typed history when you leave a world."),
            new PolishModule("comfort.mouse_tweaks", true, Set.of("mousetweaks", "itemscroller", "mousewheelie"),
                    "Shift-drag moves every stack you pass, the wheel moves one item (Ctrl+wheel every matching stack), dragging with an item collects matches, holding the drop key drops as you sweep, Shift-clicking a villager trade repeats it, and Space refills the trade you picked."),
            new PolishModule("fixes.title_scroll", true, Set.of(),
                    "Titles, subtitles and action bar messages too wide for the screen scroll back and forth so you can read all of them.")
    );

    public static Optional<PolishModule> byId(String id) {
        return ALL.stream().filter(m -> m.id().equals(id)).findFirst();
    }
}
