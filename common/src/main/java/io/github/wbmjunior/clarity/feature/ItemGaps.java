package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** fixes.item_gaps: see ItemModelGeneratorMixin. Applies when item models are built. */
public final class ItemGaps {
    public static final String ID = "fixes.item_gaps";
    /** How far each edge strip is lengthened at both ends, in model units (16 = one block). */
    public static final float GROW = 0.008F;

    private static int grown;

    private ItemGaps() {}

    /** For the client tests: edge strips lengthened since the game started. */
    public static int grownSoFar() { return grown; }

    public static boolean active() {
        return Clarity.on(ID);
    }

    /**
     * A side strip is flat in x (left/right edges, running along y) or flat in y (top/bottom
     * edges, running along x). Lengthen it along the direction it runs.
     */
    public static Vector3fc[] lengthen(Vector3fc from, Vector3fc to) {
        if (grown++ == 0) Clarity.LOG.info("Item gap fix is closing the seams in flat item models");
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
