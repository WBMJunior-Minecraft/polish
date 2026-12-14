package io.github.wbmjunior.clarity.mixin.anim.hotbar_slide;

import io.github.wbmjunior.clarity.feature.HotbarSlide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Hud.class)
abstract class HudMixin {
    /** The second sprite the hotbar draws is the selection box. */
    @ModifyArg(method = "extractItemHotbar", index = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
            ordinal = 1))
    private int clarity$glide(int x) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return x;
        return HotbarSlide.x(x, mc.player.getInventory().getSelectedSlot());
    }
}
