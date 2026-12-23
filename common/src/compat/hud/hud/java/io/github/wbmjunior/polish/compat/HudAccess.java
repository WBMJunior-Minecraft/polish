package io.github.wbmjunior.polish.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;

/** The HUD on 26.2 and later, which keeps it in {@code gui.hud}. */
public final class HudAccess {
    private HudAccess() {}

    public static void overlayMessage(Minecraft mc, Component text, boolean animate) {
        mc.gui.hud.setOverlayMessage(text, animate);
    }

    /** 26.2 and later keep the chat listener on the Gui. */
    public static ChatListener chatListener() {
        return Minecraft.getInstance().gui.chatListener();
    }
}
