package io.github.wbmjunior.polish.core.util;

/**
 * What the attack indicator shows while a bow, crossbow or trident charges, or while an item cools
 * down. Vanilla draws the indicator only below 1, so a finished charge is held just under it and
 * the bar stays full until you let go.
 */
public final class ChargeMeter {
    public static final float FULL = 0.999F;

    private ChargeMeter() {}

    /** Progress 0..1 (more is allowed and means done) to the value handed to the indicator. */
    public static float shown(float progress) {
        if (Float.isNaN(progress)) return progress;
        return Math.clamp(progress, 0F, FULL);
    }

    /** A cooldown that is {@code percentLeft} of the way from full to over (1 just started, 0 over). */
    public static float cooldown(float percentLeft) {
        return shown(1F - percentLeft);
    }

    /** With two things to show, the one further from ready wins. NaN means nothing to show. */
    public static float lower(float a, float b) {
        if (Float.isNaN(a)) return b;
        if (Float.isNaN(b)) return a;
        return Math.min(a, b);
    }
}
