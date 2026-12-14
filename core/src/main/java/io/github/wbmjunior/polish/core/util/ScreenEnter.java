package io.github.wbmjunior.polish.core.util;

/**
 * How an inventory or chest screen comes in: it starts a little smaller and a few pixels low and
 * eases into place over about a seventh of a second.
 */
public final class ScreenEnter {
    public static final float SECONDS = 0.14F;
    public static final float START_SCALE = 0.94F;
    public static final float START_DROP = 4F;

    private ScreenEnter() {}

    /** 0 when the screen has just opened, 1 when it is in place. */
    public static float progress(float elapsed) {
        if (!(elapsed > 0F)) return 0F;
        return Ease.outCubic(elapsed / SECONDS);
    }

    public static float scale(float progress) {
        return START_SCALE + (1F - START_SCALE) * progress;
    }

    /** Pixels below its place. */
    public static float drop(float progress) {
        return START_DROP * (1F - progress);
    }

    public static boolean done(float elapsed) {
        return elapsed >= SECONDS;
    }
}
