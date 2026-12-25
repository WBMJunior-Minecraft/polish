package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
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
 *   pull one matching item from the other inventory into it. With Ctrl held, the wheel moves
 *   every matching stack at once.</li>
 *   <li>With an item on the cursor, press on a matching stack and drag: each matching stack you
 *   pass joins the cursor, while it has room. Starting on an empty slot still splits the
 *   stack as in vanilla.</li>
 *   <li>Hold the drop key and move across slots: each slot you pass drops one item, or its
 *   whole stack with Ctrl, just as pressing the key over it would.</li>
 *   <li>Shift-click a villager's trade to make it as many times as your items and the
 *   villager's stock allow.</li>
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

    /**
     * A result slot whose item is made from other slots, like a crafting, trading or anvil
     * result: taking it uses up the ingredients, so sweeps and the wheel pass over it. A
     * furnace's output and a brewing stand's bottles are finished items and stay in play.
     */
    static boolean makesFromInputs(Slot slot) {
        if (!io.github.wbmjunior.polish.compat.Slots.isResult(slot) || slot instanceof net.minecraft.world.inventory.FurnaceResultSlot) return false;
        return !slot.hasItem() || !slot.mayPlace(slot.getItem());
    }

    /** A stack whose wheel vanilla already uses: a bundle with items picks which one comes out. */
    static boolean wheelBelongsToItem(ItemStack stack) {
        return stack.is(net.minecraft.tags.ItemTags.BUNDLES)
                && net.minecraft.world.item.BundleItem.getNumberOfItemsToShow(stack) > 0;
    }

    private static boolean active(AbstractContainerScreen<?> screen) {
        return Polish.on(ID) && !(screen instanceof CreativeModeInventoryScreen);
    }

    /** The slot a collect drag started on, while the cursor's item matched it. */
    private static @Nullable Slot collectFrom;
    private static boolean collecting;

    /** A new press of a mouse button starts a fresh drag. */
    public static void onPress(AbstractContainerScreen<?> screen, AbstractContainerMenu menu, @Nullable Slot pressed,
                               boolean left, boolean shift) {
        dragged.clear();
        collecting = false;
        collectFrom = null;
        if (pressed == null) return;
        dragged.add(pressed);
        ItemStack carried = menu.getCarried();
        if (active(screen) && left && !shift && !carried.isEmpty() && pressed.hasItem()
                && ItemStack.isSameItemSameComponents(pressed.getItem(), carried)) {
            collectFrom = pressed;
        }
    }

    /**
     * Called as the mouse moves with the left button held and an item on the cursor. Once the
     * mouse leaves the matching stack it was pressed on, the drag collects instead of splitting.
     * Returns true when the drag is a collect drag, so vanilla's split stays out of it.
     */
    public static boolean onCollectDrag(AbstractContainerMenu menu, @Nullable Slot hovered) {
        if (collectFrom == null) return false;
        if (!collecting) {
            if (hovered == null || hovered == collectFrom) return false;
            collecting = true;
            gather(menu, collectFrom);
        }
        if (hovered != null && hovered.isActive() && dragged.add(hovered)) gather(menu, hovered);
        return true;
    }

    /** True while a collect drag runs; the release that ends it must not drop the cursor's stack. */
    public static boolean endCollect() {
        boolean was = collecting;
        collecting = false;
        collectFrom = null;
        return was;
    }

    /** Takes {@code slot}'s stack onto the cursor when it matches and the whole of it fits. */
    private static void gather(AbstractContainerMenu menu, Slot slot) {
        ItemStack carried = menu.getCarried();
        ItemStack there = slot.getItem();
        if (carried.isEmpty() || there.isEmpty() || !ItemStack.isSameItemSameComponents(there, carried)) return;
        if (!slot.mayPickup(Minecraft.getInstance().player) || !slot.mayPlace(carried)) return;
        if (carried.getCount() + there.getCount() > carried.getMaxStackSize()
                || carried.getCount() + there.getCount() > slot.getMaxStackSize(carried)) return;
        click(menu, slot, 0, ContainerInput.PICKUP); // the cursor's items join the stack
        if (!menu.getCarried().isEmpty()) return;
        click(menu, slot, 0, ContainerInput.PICKUP); // and the whole stack comes up
        moves++;
    }

    // ---- Drop key drag --------------------------------------------------------------------

    private static boolean dropHeld;
    private static int dropButton;
    private static boolean dropSwept;

    /**
     * The drop key went down (or repeated) or came up over a slot; vanilla drops from that slot itself.
     * Returns true when vanilla's drop should be skipped: once the mouse has swept to another slot,
     * held-key repeats would empty each slot passed, so each slot drops once.
     */
    public static boolean onDropKey(@Nullable Slot hovered, boolean down, boolean ctrl) {
        if (down && dropHeld) return dropSwept && Polish.on(ID); // a repeat of the held key
        dropHeld = down;
        dropButton = ctrl ? 1 : 0;
        dropSwept = false;
        dragged.clear();
        if (down && hovered != null) dragged.add(hovered);
        return false;
    }

    /** The mouse moved inside a container screen. */
    public static void onMove(AbstractContainerScreen<?> screen) {
        if (!dropHeld || !active(screen)) return;
        Slot hovered = ((Hovered) screen).polish$hoveredSlot();
        AbstractContainerMenu menu = screen.getMenu();
        if (hovered == null || !hovered.isActive() || !hovered.hasItem() || !menu.getCarried().isEmpty()) return;
        if (makesFromInputs(hovered)) return;
        if (!dragged.add(hovered)) return;
        click(menu, hovered, dropButton, ContainerInput.THROW);
        dropSwept = true;
        moves++;
    }

    // ---- Villager trades ------------------------------------------------------------------

    private static int spaceHandledKey = -1;

    /** Space refilled a trade: its release must not reach the screen. */
    public static void spaceRefilled(int key) {
        spaceHandledKey = key;
    }

    /** True once, for the release of a key whose press refilled a trade. */
    public static boolean takeSpaceRelease(int key) {
        if (key != spaceHandledKey) return false;
        spaceHandledKey = -1;
        return true;
    }

    /**
     * Makes the picked trade again and again. For the first trade in the list the game treats the pick as "none",
     * and offers whatever other trade the payment is enough for once this one can't be paid, so check each time.
     */
    public static int repeatTrade(net.minecraft.world.inventory.MerchantMenu menu, int picked, Runnable refill) {
        if (!Polish.on(ID)) return 0;
        int bought = 0;
        for (int i = 0; i < 64; i++) {
            Slot result = menu.slots.get(2);
            if (!result.hasItem() || picked < 0 || picked >= menu.getOffers().size()) break;
            MerchantOffer offer = menu.getOffers().get(picked);
            ItemStack first = menu.slots.get(0).getItem(), second = menu.slots.get(1).getItem();
            // The game takes the payment in either order.
            if (offer.isOutOfStock() || !offer.satisfiedBy(first, second) && !offer.satisfiedBy(second, first)) break;
            if (!ItemStack.isSameItemSameComponents(offer.getResult(), result.getItem())) break;
            ItemStack before = result.getItem().copy();
            click(menu, result, 0, ContainerInput.QUICK_MOVE);
            if (ItemStack.matches(before, result.getItem())) break; // nothing taken: no room left
            bought++;
            refill.run();
        }
        moves += bought;
        return bought;
    }

    /** Called as the mouse moves with a button held. Returns true when it moved the slot under the mouse. */
    public static boolean onDrag(AbstractContainerScreen<?> screen, AbstractContainerMenu menu, @Nullable Slot hovered,
                                 boolean left, boolean shift) {
        if (!active(screen) || !left || !shift || hovered == null || !hovered.isActive()) return false;
        if (!menu.getCarried().isEmpty() || !hovered.hasItem() || makesFromInputs(hovered) || !dragged.add(hovered)) return false;
        click(menu, hovered, 0, ContainerInput.QUICK_MOVE);
        moves++;
        return true;
    }

    /** Added to AbstractContainerScreen by a mixin: the slot under the mouse. */
    public interface Hovered {
        @Nullable Slot polish$hoveredSlot();
    }

    /** Part of a notch from a touchpad or a free-spinning wheel, which send many small steps. */
    private static double partOfNotch;
    /** The slot those small steps were over. */
    private static @Nullable Slot partOver;

    /**
     * Called for each step of the wheel, as the mouse sent it. Small steps add up to a notch, as they do over
     * the hotbar. Returns true when it used the scroll.
     */
    public static boolean onWheel(AbstractContainerScreen<?> screen, double step) {
        Slot hovered = active(screen) && !Minecraft.getInstance().hasShiftDown() ? ((Hovered) screen).polish$hoveredSlot() : null;
        if (hovered != partOver || Math.signum(step) != Math.signum(partOfNotch)) partOfNotch = 0;
        partOver = hovered;
        partOfNotch += step;
        if (Math.abs(partOfNotch) >= 1) {
            partOfNotch %= 1;
            return onScroll(screen, step, Minecraft.getInstance().hasControlDown());
        }
        // On the way to a notch that will move something, the screen must not scroll as well.
        return hovered != null && usesWheel(screen, hovered);
    }

    private static boolean usesWheel(AbstractContainerScreen<?> screen, Slot hovered) {
        return hovered.isActive() && screen.getMenu().getCarried().isEmpty() && hovered.hasItem()
                && !wheelBelongsToItem(hovered.getItem()) && !makesFromInputs(hovered);
    }

    /** Called for each notch of the wheel, with Ctrl's state. Returns true when it used the scroll. */
    public static boolean onScroll(AbstractContainerScreen<?> screen, double amount, boolean ctrl) {
        if (Minecraft.getInstance().hasShiftDown()) return false; // Shift+scroll flips tooltip pages
        if (!active(screen) || amount == 0) return false;
        Slot hovered = ((Hovered) screen).polish$hoveredSlot();
        AbstractContainerMenu menu = screen.getMenu();
        if (hovered == null || !usesWheel(screen, hovered)) return false;
        boolean moved = ctrl ? moveAll(menu, hovered, amount < 0)
                : amount < 0 ? push(menu, hovered) : pull(menu, hovered);
        if (moved) moves++;
        return moved;
    }

    /**
     * Every stack matching {@code hovered}: from its side to the other ({@code away}), or from the
     * other side to its side. Each moves as a shift-click would move it.
     */
    private static boolean moveAll(AbstractContainerMenu menu, Slot hovered, boolean away) {
        ItemStack like = hovered.getItem().copy();
        boolean any = false;
        for (Slot s : List.copyOf(menu.slots)) {
            if (!s.isActive() || !s.hasItem() || !ItemStack.isSameItemSameComponents(s.getItem(), like)) continue;
            if (!s.mayPickup(Minecraft.getInstance().player) || makesFromInputs(s)) continue;
            boolean mySide = s == hovered || sameSide(menu, s, hovered);
            if (away ? !mySide : !pairs(menu, s, hovered)) continue;
            click(menu, s, 0, ContainerInput.QUICK_MOVE);
            any = true;
        }
        return any;
    }

    /** Whether two slots are on the same side, the side the wheel moves items away from. */
    static boolean sameSide(AbstractContainerMenu menu, Slot a, Slot b) {
        Kind ka = kind(a), kb = kind(b);
        if (ka == Kind.OTHER || kb == Kind.OTHER) return false;
        boolean storage = hasStorage(menu);
        java.util.function.Function<Kind, Integer> side = k -> switch (k) {
            case HOTBAR -> storage ? 0 : 1;
            case MAIN -> 0;
            default -> 2;
        };
        return side.apply(ka).equals(side.apply(kb));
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
            if (s == from || !s.isActive() || !pairs(menu, from, s) || !s.mayPlace(stack) || !furnaceTakes(menu, s, stack)) continue;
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
     * A furnace's top slot lets a player put anything in it by hand, but Shift-click puts only what can be
     * smelted there, and fuel below. The wheel goes by the same rule.
     */
    private static boolean furnaceTakes(AbstractContainerMenu menu, Slot to, ItemStack stack) {
        if (!(menu instanceof FurnaceRules furnace) || kind(to) != Kind.STORAGE) return true;
        return furnace.polish$canSmelt(stack) ? to.index == 0 : to.index == 1 && furnace.polish$isFuel(stack);
    }

    /** Added to AbstractFurnaceMenu by a mixin. */
    public interface FurnaceRules {
        boolean polish$canSmelt(ItemStack stack);

        boolean polish$isFuel(ItemStack stack);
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
