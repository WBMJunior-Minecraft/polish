package io.github.wbmjunior.polish.mixin.anim.screen_open;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.ScreenOpen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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

    /** Wrapped whole, so it comes out even when another mod skips the background (blur mods do). */
    @WrapMethod(method = "extractBackground")
    private void polish$holdDim(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, Operation<Void> original) {
        boolean held = ScreenOpen.backgroundStart(g);
        try {
            original.call(g, mouseX, mouseY, a);
        } finally {
            if (held) ScreenOpen.backgroundEnd(g);
        }
    }
}
