package io.github.wbmjunior.polish.mixin.anim.chat_slide;

import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import io.github.wbmjunior.polish.feature.ChatSlide;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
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
    @Shadow public abstract double getScale();

    @Inject(method = "addMessageToDisplayQueue(Lnet/minecraft/client/GuiMessage;)V", at = @At("TAIL"))
    private void polish$countAfter(GuiMessage message, CallbackInfo ci) {
        // Newest first, and each message's last line is marked, so the next mark starts an older message.
        int added = 0;
        for (GuiMessage.Line line : trimmedMessages) {
            if (added > 0 && line.endOfEntry()) break;
            added++;
        }
        ChatSlide.linesAdded(added, chatScrollbarPos > 0);
    }

    @Inject(method = "refreshTrimmedMessages()V", at = @At("HEAD"))
    private void polish$rebuildStart(CallbackInfo ci) {
        ChatSlide.rebuilding(true);
    }

    @Inject(method = "refreshTrimmedMessages()V", at = @At("TAIL"))
    private void polish$rebuildEnd(CallbackInfo ci) {
        ChatSlide.rebuilding(false);
    }

    /** The chat pushes its position once, then again for each line; the first is the whole chat's. */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void polish$slide(GuiGraphics graphics, int ticks, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        ChatSlide.beforeDraw(new GuiGraphicsExtractor(graphics), getScale());
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("RETURN"))
    private void polish$slideEnd(GuiGraphics graphics, int ticks, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        ChatSlide.afterDraw(new GuiGraphicsExtractor(graphics));
    }
}
