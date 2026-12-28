package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The wheel over a stack moves items before the screen sees the scroll; moves carry drop-key drags. */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @WrapOperation(method = "onScroll(JDD)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
    private boolean polish$wheelMoves(Screen screen, double x, double y, double sx, double sy, Operation<Boolean> original,
                                      @Local(argsOnly = true, ordinal = 1) double step) {
        // The step before the sensitivity setting, so a slow setting doesn't take several notches to move one item.
        double notches = Minecraft.getInstance().options.discreteMouseScroll().get() ? Math.signum(step) : step;
        if (screen instanceof AbstractContainerScreen<?> container && MouseTweaks.onWheel(container, notches)) return true;
        return original.call(screen, x, y, sx, sy);
    }

    /** The screen's mouseMoved is called from inside a lambda on 1.21.1; this call right after it is not. */
    @WrapOperation(method = "handleAccumulatedMovement()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;afterMouseMove()V"))
    private void polish$moved(Screen screen, Operation<Void> original) {
        original.call(screen);
        if (screen instanceof AbstractContainerScreen<?> container) MouseTweaks.onMove(container);
    }
}
