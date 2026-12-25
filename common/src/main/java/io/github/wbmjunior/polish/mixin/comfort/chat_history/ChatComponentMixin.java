package io.github.wbmjunior.polish.mixin.comfort.chat_history;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.wbmjunior.polish.feature.ChatHistory;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
    /** The 100-line caps on shown lines, whole messages and typed history. Leaves room for other chat mods that change them too. */
    @ModifyExpressionValue(method = {"addMessageToDisplayQueue(Lnet/minecraft/client/GuiMessage;)V",
            "addMessageToQueue(Lnet/minecraft/client/GuiMessage;)V", "addRecentChat(Ljava/lang/String;)V"},
            at = @At(value = "CONSTANT", args = "intValue=100"))
    private int polish$longer(int vanilla) {
        return ChatHistory.limit(vanilla);
    }
}
