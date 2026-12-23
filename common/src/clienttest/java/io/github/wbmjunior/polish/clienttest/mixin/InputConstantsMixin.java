package io.github.wbmjunior.polish.clienttest.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.clienttest.ClientTestMain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shift and Ctrl are read straight from the window, so keys the test holds are answered here. */
@Mixin(InputConstants.class)
abstract class InputConstantsMixin {
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void test$held(long window, int key, CallbackInfoReturnable<Boolean> cir) {
        if (ClientTestMain.held(key)) cir.setReturnValue(true);
    }
}
