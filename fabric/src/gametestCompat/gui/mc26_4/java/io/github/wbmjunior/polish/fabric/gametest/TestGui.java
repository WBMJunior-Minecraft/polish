package io.github.wbmjunior.polish.fabric.gametest;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** 26.4: screens draw without the mouse position, keys carry a repeat flag, slots are widgets. */
final class TestGui {
    private TestGui() {}

    static KeyEvent repeatedKey(int key) {
        return new KeyEvent(key, 0, 0, true);
    }

    /** Focuses the slot widget for menu slot {@code index}, as a click on it would. */
    static boolean focusSlot(Screen screen, int index) {
        for (var child : screen.children()) {
            if (!(child instanceof ContainerEventHandler group)) continue;
            for (var inner : group.children()) {
                if (inner instanceof SlotWidget w && w.slot().index == index) {
                    group.setFocused(w);
                    screen.setFocused(child);
                    return true;
                }
            }
        }
        return false;
    }

    abstract static class DrawScreen extends Screen {
        DrawScreen(Component title) {
            super(title);
        }

        abstract void draw(GuiGraphicsExtractor g);

        @Override
        public void extractRenderState(GuiGraphicsExtractor g) {
            super.extractRenderState(g);
            draw(g);
        }
    }
}
