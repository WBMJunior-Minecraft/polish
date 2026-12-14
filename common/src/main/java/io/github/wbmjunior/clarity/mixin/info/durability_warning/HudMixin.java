package io.github.wbmjunior.clarity.mixin.info.durability_warning;

import io.github.wbmjunior.clarity.feature.DurabilityWarning;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            ordinal = 0))
    private void clarity$lowSlots(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Player player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) DurabilityWarning.drawSlots(graphics, player);
    }
}
