package io.github.wbmjunior.polish.core.util;

/**
 * When a dropped item blinks. Items despawn after 6000 ticks (5 minutes); in the last 400 ticks
 * (20 seconds) the item blinks in three clear speeds, so the speed says how close the end is:
 * once a second for the first 10 seconds, twice a second for the next 5, and five times a second
 * for the last 5.
 *
 * <p>The blink is timed from the moment the warning starts, by the ticks left, so each speed
 * starts on a fresh blink and none of them stutters as the time runs down.
 */
public final class DespawnBlink {
    public static final int LIFETIME = 6000;
    public static final int WARN_TICKS = 400;
    /** Ticks left when the blink turns medium, then fast. */
    public static final int MEDIUM_FROM = 200;
    public static final int FAST_FROM = 100;
    public static final int SLOW_PERIOD = 20;
    public static final int MEDIUM_PERIOD = 10;
    public static final int FAST_PERIOD = 4;
    /** Part of each blink the item is shown for. */
    private static final float SHOWN_FRACTION = 0.6f;

    private DespawnBlink() {}

    /** Ticks left before the item despawns, or -1 when it never will (vanilla marks those with age -32768). */
    public static int remaining(int age) {
        if (age == -32768) return -1;
        return Math.max(0, LIFETIME - age);
    }

    /** Ticks per blink with this many ticks left. */
    public static int period(float remainingTicks) {
        if (remainingTicks > MEDIUM_FROM) return SLOW_PERIOD;
        if (remainingTicks > FAST_FROM) return MEDIUM_PERIOD;
        return FAST_PERIOD;
    }

    /**
     * @param remainingTicks ticks left, with the partial tick taken off for smooth timing; below 0
     *                       means the item never despawns
     */
    public static boolean visible(float remainingTicks) {
        if (remainingTicks < 0 || remainingTicks > WARN_TICKS) return true;
        int p = period(remainingTicks);
        float sinceWarning = WARN_TICKS - remainingTicks;
        float phase = (sinceWarning % p) / p;
        return phase < SHOWN_FRACTION;
    }
}
