package io.github.wbmjunior.polish.fabric.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import org.jspecify.annotations.Nullable;

/** 26.2 and later: the HUD, screen and overlay hang off Minecraft.gui. */
final class TestHud {
    private TestHud() {}

    static Hud hud(Minecraft mc) {
        return mc.gui.hud;
    }

    static @Nullable Screen screen(Minecraft mc) {
        return mc.gui.screen();
    }

    static void setScreen(Minecraft mc, @Nullable Screen screen) {
        mc.gui.setScreen(screen);
    }

    static @Nullable Overlay overlay(Minecraft mc) {
        return mc.gui.overlay();
    }

    static EntityType<Villager> villager() {
        return EntityTypes.VILLAGER;
    }

    /** Hides or shows the HUD, as F1 does. */
    static void setHidden(Minecraft mc, boolean hidden) {
        if (mc.gui.hud.isHidden() != hidden) mc.gui.hud.toggle();
    }
}
