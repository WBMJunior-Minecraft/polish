package io.github.wbmjunior.clarity.core.util;

/**
 * When a dropped item blinks. Items despawn after 6000 ticks (5 minutes); in the last 400 ticks
 * (20 seconds) the item blinks, slowly at first (once a second) and quickly at the end (five times
 * a second).
 */
public final class DespawnBlink {
    public static final int LIFETIME = 6000;
    public static final int WARN_TICKS = 400;
    private static final float SLOW_PERIOD = 20f;
    private static final float FAST_PERIOD = 4f;
    private static final float SHOWN_FRACTION = 0.6f;

    private DespawnBlink() {}

    /** Ticks left before the item despawns, or -1 when it never will (vanilla marks those with age -32768). */
    public static int remaining(int age) {
        if (age == -32768) return -1;
        return Math.max(0, LIFETIME - age);
    }

    /** Ticks per blink at this point: 20 with 20 seconds left, down to 4 at the end. */
    public static float period(int remainingTicks) {
        float t = Math.clamp(remainingTicks / (float) WARN_TICKS, 0f, 1f);
        return FAST_PERIOD + (SLOW_PERIOD - FAST_PERIOD) * t;
    }

    /**
     * @param remainingTicks from {@link #remaining}
     * @param time           any steadily increasing tick count with partial ticks (the item's age works)
     */
    public static boolean visible(int remainingTicks, float time) {
        if (remainingTicks < 0 || remainingTicks > WARN_TICKS) return true;
        float p = period(remainingTicks);
        float phase = (time % p) / p;
        return phase < SHOWN_FRACTION;
    }
}
