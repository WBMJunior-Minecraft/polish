package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.ItemPop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

/**
 * anim.slot_pop: when more of an item lands in a slot of an open inventory, or an item lands in an
 * empty one, the item squeezes and settles the way the hotbar does when you pick something up.
 * The creative inventory is left alone: switching its tabs refills every slot at once.
 */
public final class SlotPop {
    public static final String ID = "anim.slot_pop";

    private static int popsSoFar;

    private SlotPop() {}

    /** Every frame, before the slot draws, with what it shows. */
    public static void track(ItemPop.Tracker tracker, ItemStack shown) {
        boolean empty = shown == null || shown.isEmpty();
        if (tracker.update(empty ? null : shown.getItem(), empty ? 0 : shown.getCount(), System.nanoTime())
                && Polish.on(ID) && !(Minecraft.getInstance().gui.screen() instanceof CreativeModeInventoryScreen)) {
            popsSoFar++;
        }
    }

    /** Wraps drawing the item at x, y. Returns true if it pushed a squeeze, so {@link #after} must run. */
    public static boolean before(ItemPop.Tracker tracker, GuiGraphicsExtractor g, int x, int y) {
        if (!Polish.on(ID) || Minecraft.getInstance().gui.screen() instanceof CreativeModeInventoryScreen) return false;
        float squeeze = ItemPop.squeeze(tracker.popAge(System.nanoTime()));
        if (squeeze <= 1F) return false;
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(x + 8F, y + 12F);
        pose.scale(ItemPop.scaleX(squeeze), ItemPop.scaleY(squeeze));
        pose.translate(-(x + 8F), -(y + 12F));
        return true;
    }

    public static void after(GuiGraphicsExtractor g) {
        g.pose().popMatrix();
    }

    /** For the client tests. */
    public static int popsSoFar() {
        return popsSoFar;
    }
}
