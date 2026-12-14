package io.github.wbmjunior.polish.mixin.shared;

import io.github.wbmjunior.polish.feature.ClientTicks;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One client tick hook for every module; each module checks its own switch. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void polish$tick(CallbackInfo ci) {
        ClientTicks.tick((Minecraft) (Object) this);
    }
}
