package io.github.wbmjunior.polish.clienttest.mixin;

import io.github.wbmjunior.polish.clienttest.ClientTestMain;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void test$tick(CallbackInfo ci) {
        ClientTestMain.tick((Minecraft) (Object) this);
    }
}
