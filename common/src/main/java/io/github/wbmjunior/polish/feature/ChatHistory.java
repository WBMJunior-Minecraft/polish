package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * comfort.chat_history: the chat keeps 1,000 lines instead of vanilla's 100, and leaving a world
 * no longer wipes it. A gray line marks where you left, so old and new chat are easy to tell apart.
 * Typed history (the up arrow) carries over too.
 */
public final class ChatHistory {
    public static final String ID = "comfort.chat_history";
    public static final int VANILLA = 100;
    public static final int KEPT = 1000;
    static final Component LEFT = Component.translatableWithFallback("polish.chat_history.left", "Left the world").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);

    private ChatHistory() {}

    public static int limit(int vanilla) {
        return vanilla == VANILLA && Polish.on(ID) ? KEPT : vanilla;
    }

    /**
     * Instead of wiping the chat on leaving a world. Returns false when the module is off and
     * vanilla should wipe it.
     */
    public static boolean keepOnLeave(ChatComponent chat, List<GuiMessage> all) {
        if (!Polish.on(ID)) return false;
        io.github.wbmjunior.polish.compat.HudAccess.chatListener().flushQueue();
        // Leaving can be reported twice; one marker is enough, and none on an empty chat.
        if (!all.isEmpty() && all.getFirst().content() != LEFT) chat.addClientSystemMessage(LEFT);
        return true;
    }
}
