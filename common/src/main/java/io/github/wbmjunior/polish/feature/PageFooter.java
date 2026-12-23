package io.github.wbmjunior.polish.feature;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

/**
 * The last line of a paged tooltip: "◀ Page 1 of 2 ▶", then the way to flip pages drawn as a
 * little Shift key cap, a plus, and a mouse with its wheel lit. Drawn with plain fills, so it
 * needs no texture and follows the GUI scale like the text around it.
 */
final class PageFooter implements ClientTooltipComponent {
    static final int HEIGHT = 12;
    private static final int GAP = 6;
    private static final int CAP_PAD = 3;
    private static final int CAP_H = 11;
    private static final int MOUSE_W = 7;
    private static final int MOUSE_H = 11;

    private static final int CAP_EDGE = 0xFF6E6E6E;
    private static final int CAP_FACE = 0xFF3B3B3B;
    private static final int CAP_SHINE = 0xFF545454;
    private static final int CAP_SHADOW = 0xFF1A1A1A;
    private static final int CAP_LABEL = 0xFFD8D8D8;
    private static final int PLUS = 0xFF808080;
    private static final int MOUSE_BODY = 0xFF9A9A9A;
    private static final int MOUSE_INSIDE = 0xFF2E2E2E;
    private static final int WHEEL = 0xFFFFDD55;

    private final FormattedCharSequence pageText;
    private final Component keyLabel;

    PageFooter(Component pageText, Component keyLabel) {
        this.pageText = pageText.getVisualOrderText();
        this.keyLabel = keyLabel;
    }

    private int capWidth(Font font) {
        return font.width(keyLabel) + CAP_PAD * 2;
    }

    private int plusWidth(Font font) {
        return font.width("+") + 4;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(pageText) + GAP + capWidth(font) + plusWidth(font) + MOUSE_W;
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffers) {
        font.drawInBatch(pageText, x, y + 2, -1, true, pose, buffers, Font.DisplayMode.NORMAL, 0, 15728880);
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        GuiGraphicsExtractor g = new GuiGraphicsExtractor(graphics);
        int cx = x + font.width(pageText) + GAP;
        int top = y;
        int capW = capWidth(font);
        drawCap(g, cx, top, capW);
        g.text(font, keyLabel, cx + CAP_PAD, top + 2, CAP_LABEL, false);

        int px = cx + capW + 2;
        g.text(font, "+", px, top + 2, PLUS, false);

        drawMouse(g, px + plusWidth(font) - 2, top);
    }

    /** A key cap: light rim, dark face with a lighter top edge, and a shadow along the bottom. */
    private static void drawCap(GuiGraphicsExtractor g, int x, int y, int w) {
        g.fill(x + 1, y, x + w - 1, y + CAP_H, CAP_EDGE);
        g.fill(x, y + 1, x + w, y + CAP_H - 1, CAP_EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + CAP_H - 2, CAP_FACE);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, CAP_SHINE);
        g.fill(x + 1, y + CAP_H - 2, x + w - 1, y + CAP_H - 1, CAP_SHADOW);
    }

    /** A mouse seen from above, buttons split down the middle, with the scroll wheel lit. */
    private static void drawMouse(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x + 1, y, x + MOUSE_W - 1, y + MOUSE_H, MOUSE_BODY);
        g.fill(x, y + 1, x + MOUSE_W, y + MOUSE_H - 1, MOUSE_BODY);
        g.fill(x + 1, y + 1, x + MOUSE_W - 1, y + MOUSE_H - 1, MOUSE_INSIDE);
        // The line between the two buttons, and the line under them.
        g.fill(x + 1, y + 4, x + MOUSE_W - 1, y + 5, MOUSE_BODY);
        g.fill(x + 3, y + 1, x + 4, y + 4, WHEEL);
    }

    /** For the client tests. */
    Component keyLabel() {
        return keyLabel;
    }
}
