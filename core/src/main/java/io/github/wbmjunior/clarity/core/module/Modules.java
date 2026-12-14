package io.github.wbmjunior.clarity.core.module;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Every module Clarity ships, in settings-screen order. */
public final class Modules {
    private Modules() {}

    public static final List<ClarityModule> ALL = List.of(
            new ClarityModule("fixes.item_gaps", true, Set.of("modelfix", "nogapsinyoitems"),
                    "Closes the see-through seams along the edges of flat item models, like tools and swords."),
            new ClarityModule("fixes.tooltip_fit", true, Set.of("tooltipfix", "itamio_tooltipfix"),
                    "Keeps tooltips on the screen: long lines wrap, and a tooltip taller than the screen shrinks to fit."),
            new ClarityModule("info.despawn_blink", true,
                    Set.of("cleardespawn", "itamio_cleardespawn", "clear-despawn-reworked"),
                    "Dropped items blink in their last 20 seconds, faster as the end nears."),
            new ClarityModule("info.sleep_blockers", true,
                    Set.of("monsters_in_the_closet", "monsters_in_the_closet_reborn"),
                    "When a bed says you may not rest now, the monsters stopping you glow for 10 seconds."),
            new ClarityModule("info.durability_warning", true,
                    Set.of("tooldurabilitywarning", "durability-warning", "low-durability-warning", "lowdurabilitywarning"),
                    "Warns you once, with a sound and a line above the hotbar, when the tool in your hand is about to break."),
            new ClarityModule("anim.chat_slide", true, Set.of("chatanimation", "chatimpressiveanimation"),
                    "New chat lines slide up into place instead of appearing all at once."),
            new ClarityModule("anim.hotbar_slide", true, Set.of(),
                    "The hotbar's selection box glides between slots.")
    );

    public static Optional<ClarityModule> byId(String id) {
        return ALL.stream().filter(m -> m.id().equals(id)).findFirst();
    }
}
