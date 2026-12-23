package io.github.wbmjunior.polish.mixin.anim.item_slide;

import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A slot whose item is still on its way in stays empty; the screen draws the item in flight.
 * Before 26.4 the screen draws each slot itself (26.4 gave slots their own widget), so the
 * class keeps the widget's name to keep the mixin list the same on every version. The whole
 * slot is skipped: NeoForge moves the item drawing into a method of its own, and a slot with an
 * item arriving has nothing else to show.
 */
@Mixin(AbstractContainerScreen.class)
abstract class SlotWidgetMixin {
    @Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
    private void polish$holdItem(GuiGraphicsExtractor g, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ItemSlide.drawsInPlace(slot)) ci.cancel();
    }
}
