package io.github.wbmjunior.polish.mixin.anim.screen_open;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import io.github.wbmjunior.polish.feature.ScreenOpen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On 1.21.1 a screen draws its own background, so the whole screen moves and the dim is held still. */
@Mixin(Screen.class)
abstract class ScreenMixin {
    @WrapOperation(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void polish$easeIn(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float a, Operation<Void> original) {
        GuiGraphicsExtractor g = new GuiGraphicsExtractor(graphics);
        boolean moved = ScreenOpen.before(screen, g);
        try {
            original.call(screen, graphics, mouseX, mouseY, a);
        } finally {
            if (moved) ScreenOpen.after(g);
        }
    }

    @Inject(method = "renderTransparentBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"))
    private void polish$holdDim(GuiGraphics graphics, CallbackInfo ci) {
        ScreenOpen.backgroundStart(new GuiGraphicsExtractor(graphics));
    }

    @Inject(method = "renderTransparentBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("TAIL"))
    private void polish$releaseDim(GuiGraphics graphics, CallbackInfo ci) {
        ScreenOpen.backgroundEnd(new GuiGraphicsExtractor(graphics));
    }
}
