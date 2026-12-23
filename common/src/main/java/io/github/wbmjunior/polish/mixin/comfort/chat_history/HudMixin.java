package io.github.wbmjunior.polish.mixin.comfort.chat_history;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.wbmjunior.polish.feature.ChatHistory;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
abstract class HudMixin {
    @WrapOperation(method = "onDisconnected()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V"))
    private void polish$keep(ChatComponent chat, boolean history, Operation<Void> original) {
        if (!ChatHistory.keepOnLeave(chat, ((ChatComponentAccessor) chat).polish$allMessages())) original.call(chat, history);
    }
}
