package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.Ease;
import net.minecraft.client.Minecraft;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;

/**
 * anim.chat_slide: when new lines arrive, the chat starts that many lines lower and slides up into
 * place over about a fifth of a second. Lines below the chat's usual bottom edge are clipped so
 * nothing slides over the hotbar.
 */
public final class ChatSlide {
    public static final String ID = "anim.chat_slide";
    static final float HALF_LIFE = 0.045F;
    static final float MAX_LINES = 6F;

    private static float offsetLines;
    private static long lastNanos;
    private static boolean rebuilding;
    private static boolean clipping;

    private ChatSlide() {}

    public static void rebuilding(boolean on) {
        rebuilding = on;
    }

    /** New lines were added at the bottom of the chat. */
    public static void linesAdded(int count, boolean scrolledUp) {
        if (rebuilding || scrolledUp || count <= 0 || !Polish.on(ID)) return;
        offsetLines = Math.min(MAX_LINES, offsetLines + count);
    }

    /** Runs right after the chat pushes its matrix. */
    public static void beforeDraw(GuiGraphicsExtractor g, double chatScale) {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0 : (now - lastNanos) / 1e9f;
        lastNanos = now;
        if (!Polish.on(ID)) {
            offsetLines = 0;
            return;
        }
        offsetLines = Ease.approach(offsetLines, 0F, Math.min(dt, 0.1F), HALF_LIFE, 0.01F);
        if (offsetLines <= 0F) return;
        double spacing = Minecraft.getInstance().options.chatLineSpacing().get();
        int entryHeight = (int) (9 * (spacing + 1.0));
        float pixels = (float) (offsetLines * entryHeight * chatScale);
        int bottom = g.guiHeight() - 40;
        g.enableScissor(0, 0, g.guiWidth(), bottom);
        clipping = true;
        g.pose().translate(0F, pixels);
    }

    /** Runs right before the chat pops its matrix. */
    public static void afterDraw(GuiGraphicsExtractor g) {
        if (clipping) {
            g.disableScissor();
            clipping = false;
        }
    }

    /** For the client tests. */
    public static float offsetLines() {
        return offsetLines;
    }
}
