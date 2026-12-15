package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * comfort.mouse_tweaks: quicker ways to move items with the mouse in any inventory.
 * <ul>
 *   <li>Hold Shift and the left button and drag across slots: every stack you pass moves to the
 *   other inventory, as if you had shift-clicked each one.</li>
 *   <li>Scroll down over a stack to move one item from it to the other inventory; scroll up to
 *   pull one matching item from the other inventory into it.</li>
 * </ul>
 * Everything is done with ordinary clicks, so it works on any server. The creative inventory is
 * left alone, since its clicks work differently.
 */
public final class MouseTweaks {
    public static final String ID = "comfort.mouse_tweaks";
    /** Slots already moved during the current Shift drag. */
    private static final Set<Slot> dragged = Collections.newSetFromMap(new WeakHashMap<>());
    private static int moves;

    private MouseTweaks() {}

    private static boolean active(AbstractContainerScreen<?> screen) {
        return Polish.on(ID) && !(screen instanceof CreativeModeInventoryScreen);
    }

    /** A new press of a mouse button starts a fresh drag. */
    public static void onPress(@Nullable Slot pressed) {
        dragged.clear();
        if (pressed != null) dragged.add(pressed);
    }

    /** Called as the mouse moves with a button held. Returns true when it moved the slot under the mouse. */
    public static boolean onDrag(AbstractContainerScreen<?> screen, AbstractContainerMenu menu, @Nullable Slot hovered,
                                 boolean left, boolean shift) {
        if (!active(screen) || !left || !shift || hovered == null || !hovered.isActive()) return false;
        if (!menu.getCarried().isEmpty() || !hovered.hasItem() || !dragged.add(hovered)) return false;
        click(menu, hovered, 0, ContainerInput.QUICK_MOVE);
        moves++;
        return true;
    }

    /** Added to AbstractContainerScreen by a mixin: the slot under the mouse. */
    public interface Hovered {
        @Nullable SlotWidget polish$hoveredSlot();
    }

    /** Called for each notch of the wheel. Returns true when it used the scroll. */
    public static boolean onScroll(AbstractContainerScreen<?> screen, double amount) {
        if (!active(screen) || amount == 0) return false;
        SlotWidget widget = ((Hovered) screen).polish$hoveredSlot();
        Slot hovered = widget == null ? null : widget.slot();
        AbstractContainerMenu menu = screen.getMenu();
        if (hovered == null || !hovered.isActive()) return false;
        if (!menu.getCarried().isEmpty() || !hovered.hasItem()) return false;
        boolean moved = amount < 0 ? push(menu, hovered) : pull(menu, hovered);
        if (moved) moves++;
        return moved;
    }

    /** One item from {@code from} into the other inventory: pick up, drop one, put the rest back. */
    private static boolean push(AbstractContainerMenu menu, Slot from) {
        ItemStack stack = from.getItem();
        if (!from.mayPickup(Minecraft.getInstance().player) || !from.mayPlace(stack)) return false;
        Slot to = target(menu, from, stack);
        if (to == null) return false;
        click(menu, from, 0, ContainerInput.PICKUP);
        click(menu, to, 1, ContainerInput.PICKUP);
        if (!menu.getCarried().isEmpty()) click(menu, from, 0, ContainerInput.PICKUP);
        return true;
    }

    /** One matching item from the other inventory into {@code into}. */
    private static boolean pull(AbstractContainerMenu menu, Slot into) {
        ItemStack stack = into.getItem();
        if (stack.getCount() >= into.getMaxStackSize(stack) || !into.mayPlace(stack)) return false;
        Slot from = null;
        List<Slot> slots = menu.slots;
        for (int i = slots.size() - 1; i >= 0; i--) {
            Slot s = slots.get(i);
            if (s != into && s.isActive() && pairs(menu, s, into) && s.hasItem()
                    && ItemStack.isSameItemSameComponents(s.getItem(), stack) && s.mayPlace(s.getItem())
                    && s.mayPickup(Minecraft.getInstance().player)) {
                from = s;
                break;
            }
        }
        if (from == null) return false;
        click(menu, from, 0, ContainerInput.PICKUP);
        click(menu, into, 1, ContainerInput.PICKUP);
        if (!menu.getCarried().isEmpty()) click(menu, from, 0, ContainerInput.PICKUP);
        return true;
    }

    /** Where one item of {@code stack} should go: a matching stack with room first, then an empty slot. */
    private static @Nullable Slot target(AbstractContainerMenu menu, Slot from, ItemStack stack) {
        Slot empty = null;
        for (Slot s : menu.slots) {
            if (s == from || !s.isActive() || !pairs(menu, from, s) || !s.mayPlace(stack)) continue;
            ItemStack there = s.getItem();
            if (there.isEmpty()) {
                if (empty == null) empty = s;
            } else if (ItemStack.isSameItemSameComponents(there, stack) && there.getCount() < s.getMaxStackSize(there)) {
                return s;
            }
        }
        return empty;
    }

    /**
     * Whether items from {@code from} may go to {@code to}, the way shift-click would send them:
     * from the block's slots to the player's inventory, and from the player's inventory to the
     * block's storage. Where the screen has no storage of its own (the player's inventory, a
     * crafting table), the hotbar and the rest of the inventory trade with each other instead.
     * Armor, the offhand and crafting grids are never filled this way.
     */
    static boolean pairs(AbstractContainerMenu menu, Slot from, Slot to) {
        Kind f = kind(from), t = kind(to);
        if (f == Kind.HOTBAR || f == Kind.MAIN) {
            if (hasStorage(menu)) return t == Kind.STORAGE;
            return (f == Kind.HOTBAR && t == Kind.MAIN) || (f == Kind.MAIN && t == Kind.HOTBAR);
        }
        if (f == Kind.STORAGE || f == Kind.GRID) return t == Kind.HOTBAR || t == Kind.MAIN;
        return false;
    }

    enum Kind { HOTBAR, MAIN, STORAGE, GRID, OTHER }

    private static Kind kind(Slot slot) {
        if (slot.container instanceof Inventory) {
            int i = slot.getContainerSlot();
            if (i < Inventory.getSelectionSize()) return Kind.HOTBAR;
            return i < Inventory.INVENTORY_SIZE ? Kind.MAIN : Kind.OTHER;
        }
        if (slot.container instanceof CraftingContainer || slot.container instanceof ResultContainer) return Kind.GRID;
        return Kind.STORAGE;
    }

    private static boolean hasStorage(AbstractContainerMenu menu) {
        for (Slot s : menu.slots) if (kind(s) == Kind.STORAGE) return true;
        return false;
    }

    private static void click(AbstractContainerMenu menu, Slot slot, int button, ContainerInput input) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.handleContainerInput(menu.containerId, slot.index, button, input, mc.player);
    }

    /** For the client tests. */
    public static int movesSoFar() {
        return moves;
    }
}
