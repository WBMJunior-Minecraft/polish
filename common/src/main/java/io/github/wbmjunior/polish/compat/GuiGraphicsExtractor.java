package io.github.wbmjunior.polish.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The drawing calls Polish uses, under the names 26.x gives them. On 1.21.1 they draw straight onto
 * the game's GuiGraphics, so the feature classes stay the same as on the main branch.
 */
public final class GuiGraphicsExtractor {
    private final GuiGraphics g;
    private final Pose pose = new Pose();

    public GuiGraphicsExtractor(GuiGraphics g) {
        this.g = g;
    }

    public int guiWidth() {
        return g.guiWidth();
    }

    public int guiHeight() {
        return g.guiHeight();
    }

    public Pose pose() {
        return pose;
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
    }

    public void text(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void text(Font font, String text, int x, int y, int color, boolean shadow) {
        g.drawString(font, text, x, y, color, shadow);
    }

    public void item(ItemStack stack, int x, int y, int seed) {
        g.renderItem(stack, x, y, seed);
    }

    public void itemDecorations(Font font, ItemStack stack, int x, int y) {
        g.renderItemDecorations(font, stack, x, y);
    }

    /** 26.x moves a clip box along with the drawing position and scale; 1.21.1 takes it in screen coordinates. */
    public void enableScissor(int x1, int y1, int x2, int y2) {
        Matrix4f m = g.pose().last().pose();
        Vector3f a = m.transformPosition(new Vector3f(x1, y1, 0));
        Vector3f b = m.transformPosition(new Vector3f(x2, y2, 0));
        g.enableScissor((int) Math.floor(a.x), (int) Math.floor(a.y), (int) Math.ceil(b.x), (int) Math.ceil(b.y));
    }

    public void disableScissor() {
        g.disableScissor();
    }

    /** 26.x's flat drawing position, on top of 1.21.1's three-dimensional one. Depth is left as it is. */
    public final class Pose {
        private PoseStack stack() {
            return g.pose();
        }

        public Pose pushMatrix() {
            stack().pushPose();
            return this;
        }

        public Pose popMatrix() {
            stack().popPose();
            return this;
        }

        public Pose translate(float x, float y) {
            stack().translate(x, y, 0F);
            return this;
        }

        public Pose scale(float x, float y) {
            stack().scale(x, y, 1F);
            return this;
        }

        /** Back to the screen's own coordinates, at the same depth. */
        public Pose identity() {
            Matrix4f m = stack().last().pose();
            float depth = m.m32();
            m.identity().m32(depth);
            stack().last().normal().identity();
            return this;
        }

        /** The horizontal scale. */
        public float m00() {
            return stack().last().pose().m00();
        }
    }
}
