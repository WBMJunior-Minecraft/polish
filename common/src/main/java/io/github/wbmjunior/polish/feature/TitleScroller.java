package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.TextScroll;
import net.minecraft.client.gui.Font;
import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Titles, subtitles and action bar lines wider than the screen scroll back and forth
 * inside a box the width of the screen, so none of the words fall off the edges.
 */
public final class TitleScroller {
    public static final String MODULE = "fixes.title_scroll";

    /** When each line was first drawn, so a new title starts at its beginning. */
    private static final Map<String, long[]> SEEN = new HashMap<>();
    private static int lastShift;
    /** System.nanoTime() until which the title, and the action bar line, should stay up. */
    private static long titleReadBy, barReadBy;

    private TitleScroller() {}

    public interface Draw {
        void call(Font font, Component text, int x, int y, int width, int color);
    }

    /**
     * Draws {@code text} centred on x = 0 the way vanilla would, or, when it is too wide,
     * clipped to the screen and moved along by its scroll.
     */
    public static void draw(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color,
                            double windowSeconds, boolean title, Draw original) {
        float scale = Math.abs(g.pose().m00());
        int room = TextScroll.room(g.guiWidth(), scale);
        if (!Polish.on(MODULE) || width <= room) {
            original.call(font, text, x, y, width, color);
            return;
        }
        long now = System.nanoTime();
        String key = text.getString();
        long[] seen = SEEN.computeIfAbsent(key, k -> new long[]{now, now});
        if (now - seen[1] > 500_000_000L) seen[0] = now; // gone a while: start over
        seen[1] = now;
        forgetOld(now);

        double seconds = (now - seen[0]) / 1e9;
        double speed = TextScroll.speed(width, room, scale, windowSeconds);
        long readBy = seen[0] + (long) (TextScroll.readSeconds(width, room, speed) * 1e9);
        if (title) titleReadBy = Math.max(titleReadBy, readBy);
        else barReadBy = Math.max(barReadBy, readBy);
        int shift = (int) Math.round(TextScroll.offset(width, room, seconds, speed));
        lastShift = shift;
        int left = -room / 2;
        g.enableScissor(left - 2, y - 2, left + room + 2, y + 9 + 2);
        original.call(font, text, left - shift, y, width, color);
        g.disableScissor();
    }

    private static void forgetOld(long now) {
        if (SEEN.size() < 16) return;
        for (Iterator<long[]> it = SEEN.values().iterator(); it.hasNext(); ) {
            if (now - it.next()[1] > 5_000_000_000L) it.remove();
        }
    }

    /**
     * Whether a scrolling title (or action bar line) has yet to show its end once.
     * The scroll is kept to a readable pace, so a long line can need longer than the
     * server asked it to stay; the Hud mixin holds it up until it has been read, up to 20 s.
     */
    public static boolean stillReading(boolean title) {
        if (!Polish.on(MODULE)) return false;
        return System.nanoTime() < (title ? titleReadBy : barReadBy);
    }

    /** A new title or action bar line arrived: earlier lines no longer need holding up. */
    public static void newLine(boolean title) {
        if (title) titleReadBy = 0;
        else barReadBy = 0;
    }

    /** For tests: how far the last scrolled line was moved. */
    public static int lastShift() {
        return lastShift;
    }
}
