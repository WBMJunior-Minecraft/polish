package io.github.wbmjunior.polish.mixin.info.sleep_blockers;

import io.github.wbmjunior.polish.feature.SleepBlockers;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
    @Inject(method = "setOverlayMessage", at = @At("HEAD"))
    private void polish$bedMessage(Component message, boolean animate, CallbackInfo ci) {
        SleepBlockers.onOverlayMessage(message);
    }
}
