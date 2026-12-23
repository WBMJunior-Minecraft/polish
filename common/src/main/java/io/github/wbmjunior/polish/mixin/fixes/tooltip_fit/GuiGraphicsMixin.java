package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Every tooltip on 1.21.1 ends up in this one method, on both loaders. NeoForge remembers the item
 * beside it, so drawing again from here keeps the item for its tooltip events.
 */
@Mixin(GuiGraphics.class)
abstract class GuiGraphicsMixin {
    @Shadow
    private void renderTooltipInternal(Font font, List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner) {}

    @Inject(method = "renderTooltipInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;)V",
            at = @At("HEAD"), cancellable = true)
    private void polish$fitTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                   CallbackInfo ci) {
        GuiGraphicsExtractor g = new GuiGraphicsExtractor((GuiGraphics) (Object) this);
        if (TooltipFitter.fit(g, font, lines, xo, 1, (shown, extra) -> renderTooltipInternal(font, shown, xo, yo, positioner))) {
            ci.cancel();
        }
    }
}
