package io.github.wbmjunior.polish.fabric.gametest;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** 26.1 to 26.3: screens draw with the mouse position, and a repeat is just another press. */
final class TestGui {
    private TestGui() {}

    static KeyEvent repeatedKey(int key) {
        return new KeyEvent(key, 0, 0);
    }

    /**
     * Slots only became focusable widgets in 26.4; before that a focused slot cannot be clicked
     * by a key release, so there is nothing to set up and the case holds by itself.
     */
    static boolean focusSlot(Screen screen, int index) {
        return true;
    }

    abstract static class DrawScreen extends Screen {
        DrawScreen(Component title) {
            super(title);
        }

        abstract void draw(GuiGraphicsExtractor g);

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
            super.extractRenderState(g, mouseX, mouseY, a);
            draw(g);
        }
    }
}
