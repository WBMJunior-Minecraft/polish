package io.github.wbmjunior.polish.clienttest.mixin;

import io.github.wbmjunior.polish.clienttest.ClientTestMain;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void test$tick(CallbackInfo ci) {
        ClientTestMain.tick((Minecraft) (Object) this);
    }

    /**
     * One tick a frame at most while testing. A slow machine otherwise runs up to 10 ticks between two
     * frames, and a check that waits 2 ticks for the screen to draw would act on one that hasn't.
     */
    @ModifyConstant(method = "runTick(Z)V", constant = @Constant(intValue = 10))
    private int test$oneTickPerFrame(int most) {
        return ClientTestMain.ON ? 1 : most;
    }
}
