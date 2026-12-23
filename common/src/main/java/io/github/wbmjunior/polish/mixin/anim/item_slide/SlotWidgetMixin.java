package io.github.wbmjunior.polish.mixin.anim.item_slide;

import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While all of a slot's item is still on its way in, the slot stays empty. The screen draws the slots on 1.21.1. */
@Mixin(AbstractContainerScreen.class)
abstract class SlotWidgetMixin {
    @Inject(method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V", at = @At("HEAD"), cancellable = true)
    private void polish$holdItem(GuiGraphics g, Slot slot, CallbackInfo ci) {
        if (!ItemSlide.drawsInPlace(slot)) ci.cancel();
    }
}
