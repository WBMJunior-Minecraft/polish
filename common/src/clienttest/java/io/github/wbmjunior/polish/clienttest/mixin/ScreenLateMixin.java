package io.github.wbmjunior.polish.clienttest.mixin;

import io.github.wbmjunior.polish.clienttest.SkipDim;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Another mod that skips the dim, after Polish in line. */
@Mixin(value = Screen.class, priority = 1500)
abstract class ScreenLateMixin {
    @Inject(method = "renderTransparentBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"), cancellable = true)
    private void test$skipDim(GuiGraphics graphics, CallbackInfo ci) {
        if (SkipDim.turn == 2) ci.cancel();
    }
}
