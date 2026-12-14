package io.github.wbmjunior.polish.mixin.comfort.chat_history;

import io.github.wbmjunior.polish.feature.ChatHistory;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChatComponent.class)
abstract class ChatComponentMixin {
    /** The 100-line caps on shown lines, whole messages and typed history. */
    @ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue", "addRecentChat"},
            constant = @Constant(intValue = 100))
    private int polish$longer(int vanilla) {
        return ChatHistory.limit(vanilla);
    }
}
