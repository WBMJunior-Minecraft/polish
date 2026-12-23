package io.github.wbmjunior.polish.mixin.info.durability_warning;

import io.github.wbmjunior.polish.feature.DurabilityWarning;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class HudMixin {
    @Inject(method = "renderItemHotbar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSlot(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            ordinal = 0))
    private void polish$lowSlots(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        Player player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) DurabilityWarning.drawSlots(new GuiGraphicsExtractor(graphics), player);
    }
}
