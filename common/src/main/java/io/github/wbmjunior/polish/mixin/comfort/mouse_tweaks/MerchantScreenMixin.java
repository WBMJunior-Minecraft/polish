package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shift-clicking a trade makes it as many times as the items and the villager's stock allow. */
@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin {
    @Shadow protected abstract void selectTrade(int index);

    @Unique private boolean polish$shiftClick;
    @Unique private boolean polish$repeating;

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void polish$noteShift(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        polish$shiftClick = event.isLeftMouse() && event.hasShiftDown();
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void polish$forgetShift(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        polish$shiftClick = false;
    }

    @Inject(method = "selectTrade", at = @At("TAIL"))
    private void polish$repeat(int index, CallbackInfo ci) {
        if (!polish$shiftClick || polish$repeating) return;
        polish$repeating = true;
        try {
            MouseTweaks.repeatTrade((MerchantMenu) ((MerchantScreen) (Object) this).getMenu(), () -> selectTrade(index));
        } finally {
            polish$repeating = false;
            polish$shiftClick = false;
        }
    }
}
