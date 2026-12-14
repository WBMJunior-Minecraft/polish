package io.github.wbmjunior.clarity.mixin.info.sleep_blockers;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.feature.SleepBlockers;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void clarity$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && SleepBlockers.glows(entity)) cir.setReturnValue(true);
    }
}
