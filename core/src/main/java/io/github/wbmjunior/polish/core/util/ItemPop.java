package io.github.wbmjunior.polish.core.util;

/**
 * The squeeze an item gets when more of it lands in a slot, the same shape the hotbar uses when
 * you pick something up: wide-then-tall for a quarter of a second, settling back to normal.
 */
public final class ItemPop {
    /** The hotbar's pop lasts 5 ticks. */
    public static final float SECONDS = 0.25F;
    /** Changes in a slot's first moments are the screen filling in, not items arriving. */
    public static final float SETTLE_SECONDS = 0.3F;

    private ItemPop() {}

    /** Squeeze for a pop {@code elapsed} seconds old: 2 at the start, 1 when over. */
    public static float squeeze(float elapsed) {
        if (!(elapsed >= 0F) || elapsed >= SECONDS) return 1F;
        return 1F + (1F - elapsed / SECONDS);
    }

    public static float scaleX(float squeeze) {
        return 1F / squeeze;
    }

    public static float scaleY(float squeeze) {
        return (squeeze + 1F) / 2F;
    }

    /** Remembers what one slot held and says when a pop should start. Not thread safe; one per slot. */
    public static final class Tracker {
        private Object item;
        private int count;
        private long firstSeenNanos = Long.MIN_VALUE;
        private long popStartNanos = Long.MIN_VALUE;

        /**
         * Call every frame with what the slot shows ({@code item} null when empty). Returns true
         * when a pop starts now: more of the same item, or an item in a slot that was empty.
         */
        public boolean update(Object item, int count, long nowNanos) {
            boolean first = firstSeenNanos == Long.MIN_VALUE;
            if (first) firstSeenNanos = nowNanos;
            boolean settling = (nowNanos - firstSeenNanos) / 1e9 < SETTLE_SECONDS;
            boolean grew = item != null && (this.item == null || (this.item == item && count > this.count));
            this.item = item;
            this.count = item == null ? 0 : count;
            if (first || settling || !grew) return false;
            popStartNanos = nowNanos;
            return true;
        }

        /** Seconds since the last pop started, or NaN if none has. */
        public float popAge(long nowNanos) {
            return popStartNanos == Long.MIN_VALUE ? Float.NaN : (float) ((nowNanos - popStartNanos) / 1e9);
        }
    }
}
