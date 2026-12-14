package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.core.util.DurabilityAlarm;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * info.durability_warning: when a tool in the hotbar or off hand drops to its last few uses, play
 * a short sound, say so above the hotbar, and pulse its slot red. It warns once on the way down;
 * a repair lifts it back over the line and re-arms it.
 */
public final class DurabilityWarning {
    public static final String ID = "info.durability_warning";
    private static final int SLOTS = 10; // 9 hotbar slots and the off hand
    private static final Item[] lastItem = new Item[SLOTS];
    private static final int[] lastUses = new int[SLOTS];
    private static final boolean[] low = new boolean[SLOTS];
    private static int warnings;

    private DurabilityWarning() {}

    static void tick(Minecraft mc) {
        Player player = mc.player;
        if (player == null || !Clarity.on(ID)) {
            java.util.Arrays.fill(lastItem, null);
            java.util.Arrays.fill(low, false);
            return;
        }
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = i < 9 ? player.getInventory().getItem(i) : player.getOffhandItem();
            if (stack.isEmpty() || !stack.isDamageableItem()) {
                lastItem[i] = null;
                low[i] = false;
                continue;
            }
            int uses = DurabilityAlarm.usesLeft(stack.getDamageValue(), stack.getMaxDamage());
            boolean isLow = DurabilityAlarm.isLow(stack.getDamageValue(), stack.getMaxDamage());
            boolean sameTool = lastItem[i] == stack.getItem();
            if (isLow && sameTool && !low[i] && uses < lastUses[i]) warn(mc, stack, uses);
            lastItem[i] = stack.getItem();
            lastUses[i] = uses;
            low[i] = isLow;
        }
    }

    private static void warn(Minecraft mc, ItemStack stack, int uses) {
        warnings++;
        Component name = stack.getHoverName();
        Component text = Component.translatableWithFallback("clarity.durability.low", "%s has %s uses left", name, uses)
                .withStyle(ChatFormatting.RED);
        mc.gui.hud.setOverlayMessage(text, false);
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK, 1.6F, 0.35F));
    }

    /** Draws the red pulse behind low tools; called just before the hotbar items are drawn. */
    public static void drawSlots(GuiGraphicsExtractor g, Player player) {
        if (!Clarity.on(ID)) return;
        int center = g.guiWidth() / 2;
        int y = g.guiHeight() - 16 - 3;
        float t = (System.nanoTime() % 1_000_000_000L) / 1_000_000_000f;
        int alpha = (int) (110 + 120 * (0.5f + 0.5f * (float) Math.sin(t * Math.PI * 2)));
        int color = (alpha << 24) | 0xE02020;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (isLow(stack)) {
                int x = center - 90 + i * 20 + 2;
                frame(g, x, y, color);
            }
        }
        ItemStack off = player.getOffhandItem();
        if (isLow(off)) {
            int x = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? center - 91 - 26 : center + 91 + 10;
            frame(g, x, y, color);
        }
    }

    /**
     * A pulsing frame just outside the 16x16 icon. A fill would sit on top of the item, because
     * the hotbar's items are drawn in a later pass than plain fills, and would hide the tool.
     */
    private static void frame(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x - 1, y - 1, x + 17, y, color);
        g.fill(x - 1, y + 16, x + 17, y + 17, color);
        g.fill(x - 1, y, x, y + 16, color);
        g.fill(x + 16, y, x + 17, y + 16, color);
    }

    private static boolean isLow(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && DurabilityAlarm.isLow(stack.getDamageValue(), stack.getMaxDamage());
    }

    /** For the client tests. */
    public static int warningsSoFar() {
        return warnings;
    }
}
