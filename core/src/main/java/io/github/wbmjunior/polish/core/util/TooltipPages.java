package io.github.wbmjunior.polish.core.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a tooltip too tall for the screen into pages. Every page repeats the tooltip's first
 * lines (the item's name) and ends with a line saying which page it is, so the lines in between
 * are what changes from page to page.
 */
public final class TooltipPages {
    private TooltipPages() {}

    /**
     * Where each page's body starts, as indexes into {@code heights}. The body is everything after
     * the first {@code header} lines; {@code bodyRoom} is the height a page's body may fill. A line
     * taller than the room still gets a page of its own.
     */
    public static List<Integer> starts(int[] heights, int header, int bodyRoom) {
        List<Integer> starts = new ArrayList<>();
        int used = 0;
        for (int i = Math.max(0, header); i < heights.length; i++) {
            if (starts.isEmpty() || used + heights[i] > bodyRoom && used > 0) {
                starts.add(i);
                used = 0;
            }
            used += heights[i];
        }
        if (starts.isEmpty()) starts.add(Math.min(Math.max(0, header), heights.length));
        return starts;
    }

    /** Seconds each page shows before the tooltip turns to the next one by itself. */
    public static final double AUTO_SECONDS = 3.0;

    /** The page a tooltip turns to by itself: the next one, and the first again after the last. */
    public static int next(int page, int pages) {
        if (pages <= 0) return 0;
        return Math.floorMod(page + 1, pages);
    }

    /** The page to show after a step of {@code step} pages, kept within the tooltip. */
    public static int step(int page, int step, int pages) {
        if (pages <= 0) return 0;
        return Math.clamp((long) page + step, 0, pages - 1);
    }
}
