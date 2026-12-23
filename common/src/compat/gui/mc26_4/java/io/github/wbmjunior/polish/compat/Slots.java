package io.github.wbmjunior.polish.compat;

import net.minecraft.world.inventory.Slot;

/** 26.4 marks each slot with the part of the menu it belongs to. */
public final class Slots {
    private Slots() {}

    /** A slot that shows what the menu makes or finishes. */
    public static boolean isResult(Slot slot) {
        return slot.getSection() == Slot.Section.RESULT;
    }
}
