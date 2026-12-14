package io.github.wbmjunior.polish.core.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out which items moved from one slot to another between two looks at a container, so
 * they can be drawn sliding from where they were to where they went. Items are compared by
 * identity (one object per item type), so two slots holding the same kind of item match.
 */
public final class SlotMoves {
    /** Seconds a slide takes. */
    public static final float SECONDS = 0.16F;
    /** Changes in a screen's first moments are the screen filling in, not the player moving things. */
    public static final float SETTLE_SECONDS = 0.3F;

    /**
     * An item arrived in slot {@code to} from slot {@code from}. {@code stacked} means slot
     * {@code to} already held some of it, so only the new part should look like it moves.
     */
    public record Move(int to, int from, boolean stacked) {}

    private SlotMoves() {}

    /**
     * Slots are matched by index; {@code null} means empty. Returns nothing when the two looks
     * have different numbers of slots.
     */
    public static List<Move> find(Object[] beforeItems, int[] beforeCounts, Object[] afterItems, int[] afterCounts) {
        List<Move> moves = new ArrayList<>();
        int n = beforeItems.length;
        if (afterItems.length != n || beforeCounts.length != n || afterCounts.length != n) return moves;
        List<Integer> departures = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            Object was = beforeItems[j];
            if (was != null && (afterItems[j] != was || afterCounts[j] < beforeCounts[j])) departures.add(j);
        }
        if (departures.isEmpty()) return moves;
        boolean[] used = new boolean[n];
        for (int i = 0; i < n; i++) {
            Object now = afterItems[i];
            if (now == null) continue;
            boolean stacked = beforeItems[i] == now;
            if (stacked && afterCounts[i] <= beforeCounts[i]) continue;
            int from = -1;
            for (int j : departures) {
                if (j == i || beforeItems[j] != now) continue;
                if (!used[j]) { from = j; break; }
                if (from < 0) from = j;
            }
            if (from < 0) continue;
            used[from] = true;
            moves.add(new Move(i, from, stacked));
        }
        return moves;
    }

    /** 0 when a slide starts, 1 when it has landed. */
    public static float progress(float elapsed) {
        if (!(elapsed > 0F)) return 0F;
        return Ease.outCubic(elapsed / SECONDS);
    }
}
