package io.github.wbmjunior.polish.mixin.fixes.trim_one_line;

import io.github.wbmjunior.polish.feature.TrimOneLine;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/** On 1.21.1 the trim itself knows whether it is hidden from the tooltip. */
@Mixin(ArmorTrim.class)
abstract class ArmorTrimMixin {
    @Shadow @Final private Holder<TrimMaterial> material;
    @Shadow @Final private Holder<TrimPattern> pattern;
    @Shadow @Final private boolean showInTooltip;

    @Inject(method = "addToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
            at = @At("HEAD"), cancellable = true)
    private void polish$oneLine(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, CallbackInfo ci) {
        if (showInTooltip && TrimOneLine.write(material, pattern, consumer)) ci.cancel();
    }
}
