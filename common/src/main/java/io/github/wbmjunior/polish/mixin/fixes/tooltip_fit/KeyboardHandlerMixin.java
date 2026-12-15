package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Page Up and Page Down flip a paged tooltip before the screen sees them. */
@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
    @WrapOperation(method = "keyPress", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"))
    private boolean polish$flipTooltip(Screen screen, KeyEvent event, Operation<Boolean> original) {
        if (TooltipFitter.onKey(event.key())) return true;
        return original.call(screen, event);
    }
}
