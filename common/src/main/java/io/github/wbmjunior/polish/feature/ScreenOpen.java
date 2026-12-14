package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.ScreenEnter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.joml.Matrix3x2fStack;

import java.lang.ref.WeakReference;

/**
 * anim.screen_open: an inventory or chest screen eases in when it opens, growing from a little
 * smaller and rising a few pixels into place. The dimmed world behind it does not move.
 */
public final class ScreenOpen {
    public static final String ID = "anim.screen_open";

    private static WeakReference<Screen> current = new WeakReference<>(null);
    private static long openedNanos;
    private static int moving;
    private static int held;
    private static float lastProgress = 1F;

    private ScreenOpen() {}

    /** Before the screen draws a layer. Returns true if it moved the layer, so {@link #after} must run. */
    public static boolean before(Screen screen, GuiGraphicsExtractor g) {
        if (!(screen instanceof AbstractContainerScreen<?>) || !Polish.on(ID)) return false;
        long now = System.nanoTime();
        if (current.get() != screen) {
            current = new WeakReference<>(screen);
            openedNanos = now;
        }
        float elapsed = (now - openedNanos) / 1e9F;
        if (ScreenEnter.done(elapsed)) {
            lastProgress = 1F;
            return false;
        }
        float p = ScreenEnter.progress(elapsed);
        lastProgress = p;
        float scale = ScreenEnter.scale(p);
        float cx = g.guiWidth() / 2F, cy = g.guiHeight() / 2F;
        Matrix3x2fStack pose = g.pose();
        pose.pushMatrix();
        pose.translate(cx, cy + ScreenEnter.drop(p));
        pose.scale(scale, scale);
        pose.translate(-cx, -cy);
        moving++;
        return true;
    }

    public static void after(GuiGraphicsExtractor g) {
        g.pose().popMatrix();
        moving--;
    }

    /** The dim behind a screen is drawn without the movement, so the world does not shift. */
    public static void backgroundStart(GuiGraphicsExtractor g) {
        if (moving <= 0) return;
        g.pose().pushMatrix();
        g.pose().identity();
        held++;
    }

    public static void backgroundEnd(GuiGraphicsExtractor g) {
        if (held <= 0) return;
        g.pose().popMatrix();
        held--;
    }

    /** For the client tests: 0 just opened, 1 in place. */
    public static float lastProgress() {
        return lastProgress;
    }
}
