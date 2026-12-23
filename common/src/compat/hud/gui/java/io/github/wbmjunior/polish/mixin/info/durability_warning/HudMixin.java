package io.github.wbmjunior.polish.mixin.info.durability_warning;

import io.github.wbmjunior.polish.feature.DurabilityWarning;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.player.Player;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Named loosely: before 26.4 both methods also take the frame's DeltaTracker. */
@Mixin(Gui.class)
abstract class HudMixin {
    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;extractSlot",
            ordinal = 0))
    private void polish$lowSlots(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Player player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) DurabilityWarning.drawSlots(graphics, player);
    }
}
