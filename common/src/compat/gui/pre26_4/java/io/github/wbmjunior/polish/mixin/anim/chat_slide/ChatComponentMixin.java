package io.github.wbmjunior.polish.mixin.anim.chat_slide;

import io.github.wbmjunior.polish.feature.ChatSlide;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
    @Shadow @Final private List<GuiMessage.Line> trimmedMessages;
    @Shadow private int chatScrollbarPos;
    @Shadow protected abstract double getScale();

    @Inject(method = "addMessageToDisplayQueue", at = @At("TAIL"))
    private void polish$countAfter(GuiMessage message, CallbackInfo ci) {
        // The list is trimmed to 100 lines, so count the new lines at the front by identity.
        int added = 0;
        for (GuiMessage.Line line : trimmedMessages) {
            if (line.parent() != message) break;
            added++;
        }
        ChatSlide.linesAdded(added, chatScrollbarPos > 0);
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void polish$rebuildStart(CallbackInfo ci) {
        ChatSlide.rebuilding(true);
    }

    @Inject(method = "refreshTrimmedMessages", at = @At("TAIL"))
    private void polish$rebuildEnd(CallbackInfo ci) {
        ChatSlide.rebuilding(false);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;", shift = At.Shift.AFTER))
    private void polish$slide(GuiGraphicsExtractor graphics, Font font, int ticks, int mouseX, int mouseY, ChatComponent.DisplayMode mode,
                               boolean changeCursor, CallbackInfo ci) {
        ChatSlide.beforeDraw(graphics, getScale());
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V",
            at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;popMatrix()Lorg/joml/Matrix3x2fStack;"))
    private void polish$slideEnd(GuiGraphicsExtractor graphics, Font font, int ticks, int mouseX, int mouseY, ChatComponent.DisplayMode mode,
                                  boolean changeCursor, CallbackInfo ci) {
        ChatSlide.afterDraw(graphics);
    }
}
