package io.github.wbmjunior.polish.mixin.fixes.tooltip_fit;

import io.github.wbmjunior.polish.feature.TooltipFitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** 26.3: the tooltip only knows whether to leave a gap after its first line. */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
    @Inject(method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void polish$fitTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                    @Nullable Identifier style, boolean extraSpaceAfterFirstLine, CallbackInfo ci) {
        GuiGraphicsExtractor g = (GuiGraphicsExtractor) (Object) this;
        if (TooltipFitter.fit(g, font, lines, xo, extraSpaceAfterFirstLine ? 1 : 0,
                (shown, extra) -> g.tooltip(font, shown, xo, yo, positioner, style, extra > 0))) {
            ci.cancel();
        }
    }
}
