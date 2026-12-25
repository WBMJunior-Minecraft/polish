package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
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
 * Space fills the payment slots for the picked trade again, so the mouse can stay on the result.
 * 26.1 to 26.3: picking a trade runs postButtonClick, and the screen has no key handler of its own.
 */
@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
    @Shadow private int shopItem;

    @Shadow private void postButtonClick() {}

    @Unique private boolean polish$shiftClick;
    @Unique private boolean polish$repeating;
    @Unique private boolean polish$picked;

    private MerchantScreenMixin(MerchantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void polish$noteShift(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        polish$shiftClick = (event.button() == InputConstants.MOUSE_BUTTON_LEFT) && event.hasShiftDown();
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void polish$forgetShift(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        polish$shiftClick = false;
    }

    @Inject(method = "postButtonClick", at = @At("TAIL"))
    private void polish$repeat(CallbackInfo ci) {
        polish$picked = true;
        if (!polish$shiftClick || polish$repeating) return;
        polish$repeating = true;
        try {
            MouseTweaks.repeatTrade(menu, shopItem, this::postButtonClick);
        } finally {
            polish$repeating = false;
            polish$shiftClick = false;
        }
    }

    /** Space refills the picked trade; with no trade picked yet, Space does what it did before. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_SPACE && polish$picked && Polish.on(MouseTweaks.ID)) {
            AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
            postButtonClick();
            MouseTweaks.spaceRefilled(event.key());
            return true;
        }
        return super.keyPressed(event);
    }
}
