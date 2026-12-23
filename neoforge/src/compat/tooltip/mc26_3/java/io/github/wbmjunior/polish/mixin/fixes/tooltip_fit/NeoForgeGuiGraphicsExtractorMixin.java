package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * NeoForge draws item tooltips through its own tooltip method that also takes the item, not
 * the vanilla one, so wrapping and pages are hooked there too, keeping the item for its events.
 */
@Mixin(GuiGraphicsExtractor.class)
abstract class NeoForgeGuiGraphicsExtractorMixin {
    @Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZLnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private void polish$fitItemTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                       @Nullable Identifier style, boolean extraSpaceAfterFirstLine, ItemStack stack, CallbackInfo ci) {
        GuiGraphicsExtractor g = (GuiGraphicsExtractor) (Object) this;
        if (TooltipFitter.fit(g, font, lines, xo, extraSpaceAfterFirstLine ? 1 : 0,
                (shown, extra) -> g.tooltip(font, shown, xo, yo, positioner, style, extra > 0, stack))) {
            ci.cancel();
        }
    }
}
