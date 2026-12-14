package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.core.util.TooltipFit;
import io.github.wbmjunior.clarity.mixin.fixes.tooltip_fit.ClientTextTooltipAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2i;
import org.joml.Vector2ic;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * fixes.tooltip_fit: a tooltip too wide for the screen is wrapped onto more lines, and one too
 * tall is drawn smaller, so every line can be read.
 */
public final class TooltipFitter {
    public static final String ID = "fixes.tooltip_fit";
    private static boolean drawing;
    private static int lastLines = -1;
    private static float lastScale = 1f;

    private TooltipFitter() {}

    /** Returns true when it drew the tooltip itself, so vanilla's drawing should be skipped. */
    public static boolean fit(GuiGraphicsExtractor g, Font font, List<ClientTooltipComponent> lines, int xo, int yo,
                              ClientTooltipPositioner positioner, @Nullable Identifier style, int linesBeforeExtraSpace) {
        if (drawing || !Clarity.on(ID) || lines.isEmpty()) return false;
        int screenW = g.guiWidth();
        int screenH = g.guiHeight();

        int widest = 0;
        for (ClientTooltipComponent line : lines) widest = Math.max(widest, line.getWidth(font));
        boolean wrap = TooltipFit.needsWrap(widest, screenW, xo);
        List<ClientTooltipComponent> out = lines;
        int extra = linesBeforeExtraSpace;
        if (wrap) {
            int width = TooltipFit.availableWidth(screenW, xo);
            out = new ArrayList<>(lines.size() + 4);
            for (int i = 0; i < lines.size(); i++) {
                ClientTooltipComponent line = lines.get(i);
                if (line instanceof ClientTextTooltip text && line.getWidth(font) > width) {
                    List<FormattedCharSequence> split = font.split(toText(((ClientTextTooltipAccessor) text).clarity$text()), width);
                    for (FormattedCharSequence part : split) out.add(ClientTooltipComponent.create(part));
                } else {
                    out.add(line);
                }
                if (i == linesBeforeExtraSpace - 1) extra = out.size();
            }
        }

        int height = linesBeforeExtraSpace > 0 && linesBeforeExtraSpace < lines.size() ? 0 : -2;
        for (ClientTooltipComponent line : out) height += line.getHeight(font);
        float scale = TooltipFit.scaleToFit(height + 2, screenH,
                TooltipFit.minScale(net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale()));
        if (!wrap && scale == 1f) return false;

        lastLines = out.size();
        lastScale = scale;
        drawing = true;
        try {
            if (scale == 1f) {
                g.tooltip(font, out, xo, yo, positioner, style, extra);
            } else {
                g.pose().pushMatrix();
                g.pose().scale(scale, scale);
                g.tooltip(font, out, xo, yo, scaled(positioner, scale), style, extra);
                g.pose().popMatrix();
            }
        } finally {
            drawing = false;
        }
        return true;
    }

    /** For the client tests: lines and scale of the last tooltip Clarity changed. */
    public static int lastLines() { return lastLines; }

    public static float lastScale() { return lastScale; }

    /** Lets the positioner work in the shrunken coordinates the tooltip is drawn in. */
    private static ClientTooltipPositioner scaled(ClientTooltipPositioner inner, float s) {
        return (screenW, screenH, x, y, w, h) -> {
            Vector2ic p = inner.positionTooltip((int) (screenW / s), (int) (screenH / s), Math.round(x / s), Math.round(y / s), w, h);
            return new Vector2i(p.x(), Math.max(TooltipFit.MARGIN, p.y()));
        };
    }

    /** Turns already-laid-out text back into styled text so it can be wrapped again. */
    static FormattedText toText(FormattedCharSequence seq) {
        List<FormattedText> parts = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        Style[] current = {null};
        seq.accept((index, style, codePoint) -> {
            if (current[0] != null && !style.equals(current[0])) {
                parts.add(FormattedText.of(run.toString(), current[0]));
                run.setLength(0);
            }
            current[0] = style;
            run.appendCodePoint(codePoint);
            return true;
        });
        if (current[0] != null) parts.add(FormattedText.of(run.toString(), current[0]));
        return FormattedText.composite(parts);
    }
}
