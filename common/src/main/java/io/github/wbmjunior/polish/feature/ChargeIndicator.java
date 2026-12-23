package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.ChargeMeter;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;

/**
 * info.charge_indicator: the attack indicator (crosshair or hotbar, whichever the player picked in
 * vanilla's options) also shows a bow's draw, a crossbow's loading, a trident's wind-up, and the
 * cooldown of an item in either hand, like an ender pearl or a shield knocked out by an axe.
 */
public final class ChargeIndicator {
    public static final String ID = "info.charge_indicator";

    private ChargeIndicator() {}

    /** Vanilla asks for the attack strength to draw the indicator; this is what it gets instead. */
    public static float shown(LocalPlayer player, float vanilla) {
        if (player == null || !Polish.on(ID)) return vanilla;
        float charge = charge(player);
        if (!Float.isNaN(charge)) return ChargeMeter.shown(charge);
        float cooldown = ChargeMeter.lower(cooldown(player, player.getMainHandItem()), cooldown(player, player.getOffhandItem()));
        return Float.isNaN(cooldown) ? vanilla : ChargeMeter.lower(vanilla, cooldown);
    }

    /** How far along a draw is, 0..1, or NaN when nothing is being drawn. */
    public static float charge(LocalPlayer player) {
        if (!player.isUsingItem()) return Float.NaN;
        ItemStack using = player.getUseItem();
        Item item = using.getItem();
        int ticks = player.getTicksUsingItem();
        if (item instanceof BowItem) return BowItem.getPowerForTime(ticks);
        if (item instanceof CrossbowItem) {
            if (CrossbowItem.isCharged(using)) return Float.NaN;
            return (float) ticks / Math.max(1, CrossbowItem.getChargeDuration(using, player));
        }
        if (item instanceof TridentItem) return (float) ticks / TridentItem.THROW_THRESHOLD_TIME;
        return Float.NaN;
    }

    private static float cooldown(LocalPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return Float.NaN;
        ItemCooldowns cooldowns = player.getCooldowns();
        if (!cooldowns.isOnCooldown(stack.getItem())) return Float.NaN;
        return ChargeMeter.cooldown(cooldowns.getCooldownPercent(stack.getItem(), 0F));
    }
}
