package io.github.wbmjunior.polish.mixin.fixes.trim_one_line;

import io.github.wbmjunior.polish.feature.TrimOneLine;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ArmorTrim.class)
abstract class ArmorTrimMixin {
    @Shadow @Final private Holder<TrimMaterial> material;
    @Shadow @Final private Holder<TrimPattern> pattern;

    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private void polish$oneLine(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag,
                                DataComponentGetter components, CallbackInfo ci) {
        if (TrimOneLine.write(material, pattern, consumer)) ci.cancel();
    }
}
