package io.github.wbmjunior.polish.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;

/** The HUD on 26.1, where {@code Gui} itself draws it. */
public final class HudAccess {
    private HudAccess() {}

    public static void overlayMessage(Minecraft mc, Component text, boolean animate) {
        mc.gui.setOverlayMessage(text, animate);
    }

    /** 26.1 keeps the chat listener on Minecraft itself. */
    public static ChatListener chatListener() {
        return Minecraft.getInstance().getChatListener();
    }
}
