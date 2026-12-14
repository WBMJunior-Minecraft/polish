package io.github.wbmjunior.clarity.core.util;

/** When a tool counts as about to break. */
public final class DurabilityAlarm {
    /** Never warn later than this many uses left. */
    public static final int MIN_USES = 5;
    /** Warn at 3% of the tool's full durability... */
    public static final double FRACTION = 0.03;
    /** ...but never earlier than this many uses left, so big tools don't warn for ages. */
    public static final int MAX_USES = 60;

    private DurabilityAlarm() {}

    public static int threshold(int maxDamage) {
        int byFraction = (int) Math.round(maxDamage * FRACTION);
        return Math.min(MAX_USES, Math.max(MIN_USES, byFraction));
    }

    /** Uses left before the next one breaks the item. */
    public static int usesLeft(int damage, int maxDamage) {
        return Math.max(0, maxDamage - damage);
    }

    public static boolean isLow(int damage, int maxDamage) {
        if (maxDamage <= 0) return false;
        return usesLeft(damage, maxDamage) <= threshold(maxDamage);
    }
}
