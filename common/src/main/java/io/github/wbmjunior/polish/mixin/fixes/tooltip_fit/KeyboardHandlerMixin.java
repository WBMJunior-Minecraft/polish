package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Page Up and Page Down flip a paged tooltip before the screen sees them. */
@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"), cancellable = true)
    private void polish$flipTooltip(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (action != 0 && minecraft.screen != null && window == minecraft.getWindow().getWindow() && TooltipFitter.onKey(key)) {
            ci.cancel();
        }
    }
}
