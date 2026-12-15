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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;

/** Long titles, subtitles and action bar lines scroll instead of running off the screen. */
@Mixin(Hud.class)
abstract class HudMixin {
    @Shadow private int titleFadeInTime;
    @Shadow private int titleStayTime;
    @Shadow private int titleFadeOutTime;
    @Shadow private int titleTime;
    @Shadow private int overlayMessageTime;
    @Shadow private Component title;
    @Unique private int polish$titleHeld, polish$barHeld;

    /** A long line scrolls at a readable pace, so keep it up until its end has shown once (at most 20 s more). */
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void polish$holdWhileReading(CallbackInfo ci) {
        if (this.title != null && this.titleTime > 0 && this.titleTime <= this.titleFadeOutTime
                && polish$titleHeld < 400 && TitleScroller.stillReading(true)) {
            this.titleTime = this.titleFadeOutTime + 1;
            polish$titleHeld++;
        }
        if (this.overlayMessageTime > 0 && this.overlayMessageTime <= 20
                && polish$barHeld < 400 && TitleScroller.stillReading(false)) {
            this.overlayMessageTime = 21;
            polish$barHeld++;
        }
    }

    @Inject(method = "setTitle", at = @At("HEAD"))
    private void polish$newTitle(Component text, CallbackInfo ci) {
        TitleScroller.newLine(true);
        polish$titleHeld = 0;
    }

    @Inject(method = "setOverlayMessage", at = @At("HEAD"))
    private void polish$newBar(Component text, boolean animate, CallbackInfo ci) {
        TitleScroller.newLine(false);
        polish$barHeld = 0;
    }

    @WrapOperation(method = "extractTitle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void polish$scrollTitle(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color,
                                    Operation<Void> original) {
        double window = (this.titleFadeInTime + this.titleStayTime) / 20.0;
        TitleScroller.draw(g, font, text, x, y, width, color, window, true,
                (f, t, xx, yy, w, c) -> original.call(g, f, t, xx, yy, w, c));
    }

    @WrapOperation(method = "extractOverlayMessage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void polish$scrollActionBar(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color,
                                        Operation<Void> original) {
        TitleScroller.draw(g, font, text, x, y, width, color, 3.0, false,
                (f, t, xx, yy, w, c) -> original.call(g, f, t, xx, yy, w, c));
    }
}
