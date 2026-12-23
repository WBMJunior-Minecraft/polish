package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.SlotMoves;
import net.minecraft.client.gui.Font;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * anim.item_slide: when items move from one slot to another in an open inventory (shift-click,
 * number-key swaps, the recipe book filling the grid, taking a crafted stack), they slide from
 * where they were to where they went. Items placed with the cursor or picked up from the world
 * just appear, as in vanilla. The creative inventory is left alone, since scrolling it would
 * set every slot sliding.
 */
public final class ItemSlide {
    public static final String ID = "anim.item_slide";

    /** One item on its way into a slot. dx, dy: where it came from, relative to the slot. */
    record Slide(float dx, float dy, boolean stacked, long startNanos) {}

    private static WeakReference<AbstractContainerScreen<?>> screen = new WeakReference<>(null);
    private static long openedNanos;
    private static Object[] items = new Object[0];
    private static int[] counts = new int[0];
    private static final Map<Slot, Slide> SLIDES = new IdentityHashMap<>();
    private static int slidesSoFar;

    private ItemSlide() {}

    /** Once a frame, before the screen draws its slots. */
    public static void frame(AbstractContainerScreen<?> current, AbstractContainerMenu menu) {
        if (!Polish.on(ID) || current instanceof CreativeModeInventoryScreen) {
            SLIDES.clear();
            screen = new WeakReference<>(null);
            return;
        }
        long now = System.nanoTime();
        List<Slot> slots = menu.slots;
        int n = slots.size();
        Object[] nowItems = new Object[n];
        int[] nowCounts = new int[n];
        for (int i = 0; i < n; i++) {
            ItemStack stack = slots.get(i).getItem();
            nowItems[i] = stack.isEmpty() ? null : stack.getItem();
            nowCounts[i] = stack.isEmpty() ? 0 : stack.getCount();
        }
        if (screen.get() != current) {
            screen = new WeakReference<>(current);
            openedNanos = now;
            SLIDES.clear();
        } else if ((now - openedNanos) / 1e9 >= SlotMoves.SETTLE_SECONDS) {
            for (SlotMoves.Move m : SlotMoves.find(items, counts, nowItems, nowCounts)) {
                Slot to = slots.get(m.to()), from = slots.get(m.from());
                SLIDES.put(to, new Slide(from.x - to.x, from.y - to.y, m.stacked(), now));
                slidesSoFar++;
            }
        }
        items = nowItems;
        counts = nowCounts;
        SLIDES.values().removeIf(s -> (now - s.startNanos()) / 1e9 >= SlotMoves.SECONDS);
    }

    private static Slide active(Slot slot) {
        if (SLIDES.isEmpty() || !Polish.on(ID)) return null;
        return SLIDES.get(slot);
    }

    /** Whether the slot draws its own item this frame: not while all of it is still on its way in. */
    public static boolean drawsInPlace(Slot slot) {
        Slide s = active(slot);
        return s == null || s.stacked();
    }

    /**
     * After every slot has drawn, the moving items are drawn on top, so nothing slides underneath
     * the slots it passes. left, top: where the screen's slots are measured from.
     */
    public static void drawMoving(GuiGraphicsExtractor g, Font font, int left, int top) {
        if (SLIDES.isEmpty() || !Polish.on(ID)) return;
        long now = System.nanoTime();
        for (Map.Entry<Slot, Slide> e : SLIDES.entrySet()) {
            Slot slot = e.getKey();
            Slide s = e.getValue();
            ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !slot.isActive()) continue;
            float rest = 1F - SlotMoves.progress((now - s.startNanos()) / 1e9F);
            int x = left + slot.x, y = top + slot.y;
            g.pose().pushMatrix();
            try {
                g.pose().translate(s.dx() * rest, s.dy() * rest);
                g.item(stack, x, y, slot.x + slot.y * 1000);
                // A stack that already had some keeps showing its count in place; the newcomer travels without one.
                if (!s.stacked()) g.itemDecorations(font, stack, x, y);
            } finally {
                g.pose().popMatrix();
            }
        }
    }

    /** For the client tests. */
    public static int slidingNow() {
        return SLIDES.size();
    }

    /** For the client tests. */
    public static int slidesSoFar() {
        return slidesSoFar;
    }
}
