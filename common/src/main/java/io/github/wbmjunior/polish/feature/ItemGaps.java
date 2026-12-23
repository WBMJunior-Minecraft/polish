package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.platform.Services;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;

/** fixes.item_gaps: see ItemModelGeneratorMixin. Applies when item models are built. */
public final class ItemGaps {
    public static final String ID = "fixes.item_gaps";
    /** How far each edge strip is lengthened at both ends, in model units (16 = one block). */
    public static final float GROW = 0.008F;

    /** Newer NeoForge 21.1 builds move the strips themselves; doing it twice would open new cracks. */
    private static final boolean LOADER_ALIGNS = Services.PLATFORM.alignsItemEdges();

    private static int grown;

    private ItemGaps() {}

    /** For the client tests: edge strips lengthened since the game started. */
    public static int grownSoFar() { return grown; }

    public static boolean active() {
        return Polish.on(ID);
    }

    /**
     * Lines the edge strips of one picture up with its front and back.
     *
     * <p>The game pulls a face's texture in toward the middle of the face by {@code shrink}, so a
     * neighbouring texture never bleeds in. The front is a whole picture wide and a strip only as long
     * as its edge, so they shrink around different middles: a pixel's edge at {@code t} is drawn at
     * {@code 8 + (t - 8) / (1 - shrink)} on the front, but the strip still sits at {@code t}. Each strip
     * moves to that place, and its texture is set so the game's shrinking lands on the same pixels.
     * Where the loader already does this, there is nothing left to do.
     */
    public static void close(List<BlockElement> elements, float shrink) {
        if (LOADER_ALIGNS) return;
        for (BlockElement e : elements) {
            boolean upright = e.from.x == e.to.x; // runs along y
            if (!upright && e.from.y != e.to.y) continue; // the front and back
            Vector3f from = e.from, to = e.to;
            from.set(drawnAt(from.x, shrink), drawnAt(from.y, shrink), from.z);
            to.set(drawnAt(to.x, shrink), drawnAt(to.y, shrink), to.z);
            for (BlockElementFace face : e.faces.values()) {
                float[] uv = face.uv().uvs;
                int i = upright ? 1 : 0;
                float a = pixelAt(drawnAt(uv[i], shrink), shrink), b = pixelAt(drawnAt(uv[i + 2], shrink), shrink);
                float middle = (a + b) / 2;
                uv[i] = middle + (a - middle) / (1 - shrink);
                uv[i + 2] = middle + (b - middle) / (1 - shrink);
            }
            Vector3fc[] grown = lengthen(from, to);
            from.set(grown[0]);
            to.set(grown[1]);
        }
    }

    /** Where the front face draws the picture's {@code t} (0 to 16), kept on the face. */
    private static float drawnAt(float t, float shrink) {
        return Math.clamp(8 + (t - 8) / (1 - shrink), 0F, 16F);
    }

    /** The part of the picture the front face draws at {@code position}. */
    private static float pixelAt(float position, float shrink) {
        return 8 + (position - 8) * (1 - shrink);
    }

    /**
     * A side strip is flat in x (left/right edges, running along y) or flat in y (top/bottom
     * edges, running along x). Lengthen it along the direction it runs.
     */
    public static Vector3fc[] lengthen(Vector3fc from, Vector3fc to) {
        if (grown++ == 0) Polish.LOG.info("Item gap fix is closing the seams in flat item models");
        Vector3f a = new Vector3f(from);
        Vector3f b = new Vector3f(to);
        if (a.x == b.x) {
            if (a.y <= b.y) { a.y -= GROW; b.y += GROW; } else { a.y += GROW; b.y -= GROW; }
        } else if (a.y == b.y) {
            if (a.x <= b.x) { a.x -= GROW; b.x += GROW; } else { a.x += GROW; b.x -= GROW; }
        }
        return new Vector3fc[] {a, b};
    }
}
