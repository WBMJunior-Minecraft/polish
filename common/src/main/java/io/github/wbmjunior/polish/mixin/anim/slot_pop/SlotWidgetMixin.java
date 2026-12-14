package io.github.wbmjunior.polish.mixin.anim.slot_pop;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.core.util.ItemPop;
import io.github.wbmjunior.polish.feature.SlotPop;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
abstract class SlotWidgetMixin {
    @Shadow @Final private Slot slot;
    @Shadow private @Nullable ItemStack overrideItemStack;

    @Unique private final ItemPop.Tracker polish$pop = new ItemPop.Tracker();

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void polish$track(GuiGraphicsExtractor g, CallbackInfo ci) {
        SlotPop.track(polish$pop, slot.isActive() ? (overrideItemStack != null ? overrideItemStack : slot.getItem()) : null);
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void polish$squeeze(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int seed, Operation<Void> original) {
        boolean pushed = SlotPop.before(polish$pop, g, x, y);
        try {
            original.call(g, stack, x, y, seed);
        } finally {
            if (pushed) SlotPop.after(g);
        }
    }
}
