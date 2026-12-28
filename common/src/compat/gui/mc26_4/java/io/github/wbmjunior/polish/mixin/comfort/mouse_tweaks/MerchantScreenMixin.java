package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import io.github.wbmjunior.polish.feature.MouseTweaks;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.Polish;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shift-clicking a trade makes it as many times as the items and the villager's stock allow, and
 * Space fills the payment slots for the selected trade again, so the mouse can stay on the result.
 */
@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin {
    @Shadow protected abstract void selectTrade(int index);
    @Shadow private boolean tryRepeatTrade() { throw new AssertionError(); }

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
            MouseTweaks.repeatTrade((MerchantMenu) ((MerchantScreen) (Object) this).getMenu(), index, () -> selectTrade(index));
        } finally {
            polish$repeating = false;
            polish$shiftClick = false;
        }
    }

    /**
     * Space refills the selected trade, the same as vanilla's Repeat Recipe or Trade key (R).
     * It runs before the screen hands Space to a focused button or slot, and its release is held
     * back too (a release on a focused slot would take the result), so Space always means "again"
     * here. Enter still presses a focused button. With no trade chosen yet, Space does what it
     * did before.
     */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void polish$spaceRefills(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.key() != InputConstants.KEY_SPACE || !Polish.on(MouseTweaks.ID)) return;
        if (((MerchantScreen) (Object) this).isInputCaptured()) return;
        if (tryRepeatTrade()) {
            MouseTweaks.spaceRefilled(event.key());
            cir.setReturnValue(true);
        }
    }
}
