package io.github.wbmjunior.polish.fabric.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import org.jspecify.annotations.Nullable;

/** 26.1: Gui is the HUD, and the screen and overlay live on Minecraft itself. */
final class TestHud {
    private TestHud() {}

    static Gui hud(Minecraft mc) {
        return mc.gui;
    }

    static @Nullable Screen screen(Minecraft mc) {
        return mc.screen;
    }

    static void setScreen(Minecraft mc, @Nullable Screen screen) {
        mc.setScreen(screen);
    }

    static @Nullable Overlay overlay(Minecraft mc) {
        return mc.getOverlay();
    }

    static EntityType<Villager> villager() {
        return EntityType.VILLAGER;
    }

    /** Hides or shows the HUD, as F1 does. */
    static void setHidden(Minecraft mc, boolean hidden) {
        mc.options.hideGui = hidden;
    }
}
