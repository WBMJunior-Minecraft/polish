package io.github.wbmjunior.clarity.mixin.fixes.tooltip_fit;

import io.github.wbmjunior.clarity.feature.TooltipFitter;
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

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
    @Inject(method = "tooltip", at = @At("HEAD"), cancellable = true)
    private void clarity$fitTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                    @Nullable Identifier style, int linesBeforeExtraSpace, CallbackInfo ci) {
        if (TooltipFitter.fit((GuiGraphicsExtractor) (Object) this, font, lines, xo, yo, positioner, style, linesBeforeExtraSpace)) {
            ci.cancel();
        }
    }
}
