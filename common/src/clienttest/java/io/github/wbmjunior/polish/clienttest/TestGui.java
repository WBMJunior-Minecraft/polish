package io.github.wbmjunior.polish.clienttest;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** What the checks ask of a screen, on 1.21.1: mouse events come as plain numbers and Shift is read from the keyboard. */
final class TestGui {
    private TestGui() {}

    record MouseButtonInfo(int button, int modifiers) {}

    record MouseButtonEvent(double x, double y, MouseButtonInfo info) {}

    static boolean mouseClicked(Screen screen, MouseButtonEvent e) {
        return holding(e, () -> screen.mouseClicked(e.x(), e.y(), e.info().button()));
    }

    static boolean mouseDragged(Screen screen, MouseButtonEvent e, double dx, double dy) {
        return holding(e, () -> screen.mouseDragged(e.x(), e.y(), e.info().button(), dx, dy));
    }

    static boolean mouseReleased(Screen screen, MouseButtonEvent e) {
        return holding(e, () -> screen.mouseReleased(e.x(), e.y(), e.info().button()));
    }

    /** Runs with Shift held when the event says so. */
    private static boolean holding(MouseButtonEvent e, java.util.function.BooleanSupplier run) {
        boolean shift = (e.info().modifiers() & 1) != 0;
        if (shift) ClientGameTestContext.HELD.add(InputConstants.KEY_LSHIFT);
        try {
            return run.getAsBoolean();
        } finally {
            if (shift) ClientGameTestContext.HELD.remove(InputConstants.KEY_LSHIFT);
        }
    }

    /** Another key press while the key is still down, as the window sends for a held key. */
    static void repeatKey(Screen screen, int key) {
        screen.keyPressed(key, 0, 0);
    }

    abstract static class DrawScreen extends Screen {
        DrawScreen(Component title) {
            super(title);
        }

        abstract void draw(GuiGraphics g);

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
            super.render(g, mouseX, mouseY, a);
            draw(g);
        }
    }
}
