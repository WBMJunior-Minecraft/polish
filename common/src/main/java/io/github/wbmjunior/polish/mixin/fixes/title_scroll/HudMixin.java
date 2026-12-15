package io.github.wbmjunior.polish.mixin.fixes.title_scroll;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.TitleScroller;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Long titles, subtitles and action bar lines scroll instead of running off the screen. */
@Mixin(Hud.class)
abstract class HudMixin {
    @Shadow private int titleFadeInTime;
    @Shadow private int titleStayTime;

    @WrapOperation(method = "extractTitle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void polish$scrollTitle(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color,
                                    Operation<Void> original) {
        double window = (this.titleFadeInTime + this.titleStayTime) / 20.0;
        TitleScroller.draw(g, font, text, x, y, width, color, window,
                (f, t, xx, yy, w, c) -> original.call(g, f, t, xx, yy, w, c));
    }

    @WrapOperation(method = "extractOverlayMessage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void polish$scrollActionBar(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color,
                                        Operation<Void> original) {
        TitleScroller.draw(g, font, text, x, y, width, color, 3.0,
                (f, t, xx, yy, w, c) -> original.call(g, f, t, xx, yy, w, c));
    }
}
