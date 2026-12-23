package io.github.wbmjunior.polish.mixin.anim.screen_open;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.ScreenOpen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
    @WrapOperation(method = "extractRenderStateWithTooltipAndSubtitles", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")})
    private void polish$easeIn(Screen screen, GuiGraphicsExtractor g, int mouseX, int mouseY, float a, Operation<Void> original) {
        boolean moved = ScreenOpen.before(screen, g);
        try {
            original.call(screen, g, mouseX, mouseY, a);
        } finally {
            if (moved) ScreenOpen.after(g);
        }
    }

    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void polish$holdDim(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ScreenOpen.backgroundStart(g);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void polish$releaseDim(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ScreenOpen.backgroundEnd(g);
    }
}
