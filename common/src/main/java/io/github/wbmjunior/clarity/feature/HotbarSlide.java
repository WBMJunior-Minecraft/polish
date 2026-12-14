package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.core.util.Ease;

/** anim.hotbar_slide: the hotbar's selection box glides to the new slot instead of jumping. */
public final class HotbarSlide {
    public static final String ID = "anim.hotbar_slide";
    static final float HALF_LIFE = 0.03F;

    private static float shownSlot = Float.NaN;
    private static long lastNanos;

    private HotbarSlide() {}

    /** Vanilla's x for the box is {@code left + slot * 20}; returns where to draw it this frame. */
    public static int x(int vanillaX, int selected) {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0 : (now - lastNanos) / 1e9f;
        lastNanos = now;
        if (!Clarity.on(ID)) {
            shownSlot = selected;
            return vanillaX;
        }
        shownSlot = Ease.approach(shownSlot, selected, Math.min(dt, 0.1F), HALF_LIFE, 0.02F);
        return Math.round(vanillaX + (shownSlot - selected) * 20F);
    }

    /** For the client tests. */
    public static float shownSlot() {
        return shownSlot;
    }
}
