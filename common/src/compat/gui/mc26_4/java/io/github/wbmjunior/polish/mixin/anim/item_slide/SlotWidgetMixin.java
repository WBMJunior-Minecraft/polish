package io.github.wbmjunior.polish.mixin.anim.item_slide;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** A slot whose item is still on its way in stays empty; the screen draws the item in flight. */
@Mixin(SlotWidget.class)
abstract class SlotWidgetMixin {
    @Shadow @Final private Slot slot;

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void polish$holdItem(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int seed, Operation<Void> original) {
        if (ItemSlide.drawsInPlace(slot)) original.call(g, stack, x, y, seed);
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void polish$holdCount(GuiGraphicsExtractor g, Font font, ItemStack stack, int x, int y, String count, Operation<Void> original) {
        if (ItemSlide.drawsInPlace(slot)) original.call(g, font, stack, x, y, count);
    }
}
