package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shift+scroll flips a paged tooltip before the screen sees the scroll. */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
    private boolean polish$flipTooltip(Screen screen, double x, double y, double sx, double sy, Operation<Boolean> original) {
        if (TooltipFitter.onScroll(sx, sy, Minecraft.getInstance().hasShiftDown())) return true;
        return original.call(screen, x, y, sx, sy);
    }
}
