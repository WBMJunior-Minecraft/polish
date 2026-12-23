package io.github.wbmjunior.polish.mixin.anim.item_slide;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A slot whose item is still on its way in stays empty; the screen draws the item in flight.
 * Before 26.4 the screen draws each slot itself (26.4 gave slots their own widget), so the
 * class keeps the widget's name to keep the mixin list the same on every version.
 */
@Mixin(AbstractContainerScreen.class)
abstract class SlotWidgetMixin {
    @WrapOperation(method = "extractSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void polish$holdItem(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int seed, Operation<Void> original,
                                 @Local(argsOnly = true) Slot slot) {
        if (ItemSlide.drawsInPlace(slot)) original.call(g, stack, x, y, seed);
    }

    @WrapOperation(method = "extractSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void polish$holdCount(GuiGraphicsExtractor g, Font font, ItemStack stack, int x, int y, String count, Operation<Void> original,
                                  @Local(argsOnly = true) Slot slot) {
        if (ItemSlide.drawsInPlace(slot)) original.call(g, font, stack, x, y, count);
    }
}
