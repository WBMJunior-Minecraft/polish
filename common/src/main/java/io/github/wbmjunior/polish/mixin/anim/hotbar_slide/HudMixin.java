package io.github.wbmjunior.polish.mixin.anim.hotbar_slide;

import io.github.wbmjunior.polish.feature.HotbarSlide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
abstract class HudMixin {
    /** The second sprite the hotbar draws is the selection box. */
    @ModifyArg(method = "renderItemHotbar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V",
            ordinal = 1))
    private int polish$glide(int x) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return x;
        return HotbarSlide.x(x, mc.player.getInventory().selected);
    }
}
