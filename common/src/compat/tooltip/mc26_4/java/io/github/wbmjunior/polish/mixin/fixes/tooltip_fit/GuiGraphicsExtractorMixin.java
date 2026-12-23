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

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
    @Inject(method = "tooltip", at = @At("HEAD"), cancellable = true)
    private void polish$fitTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo, ClientTooltipPositioner positioner,
                                    @Nullable Identifier style, int linesBeforeExtraSpace, CallbackInfo ci) {
        GuiGraphicsExtractor g = (GuiGraphicsExtractor) (Object) this;
        if (TooltipFitter.fit(g, font, lines, xo, linesBeforeExtraSpace,
                (shown, extra) -> g.tooltip(font, shown, xo, yo, positioner, style, extra))) {
            ci.cancel();
        }
    }
}
