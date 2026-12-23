package io.github.wbmjunior.polish.compat;

import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.inventory.NonInteractiveResultSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;

/**
 * Before 26.4 slots carry no section, so a result slot is found by its kind: the crafting,
 * trading and furnace results, and the slots over a result container (anvil, smithing,
 * grindstone, stonecutter, cartography). The loom's output is a plain container its menu owns.
 */
public final class Slots {
    private Slots() {}

    /** A slot that shows what the menu makes or finishes. */
    public static boolean isResult(Slot slot) {
        return slot instanceof ResultSlot || slot instanceof MerchantResultSlot || slot instanceof FurnaceResultSlot
                || slot instanceof NonInteractiveResultSlot || slot.container instanceof ResultContainer
                || slot.getClass().getEnclosingClass() == LoomMenu.class && slot.index == 3;
    }
}
