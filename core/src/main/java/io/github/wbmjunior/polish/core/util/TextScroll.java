package io.github.wbmjunior.polish.core.util;

/**
 * Where a line of text too wide for its room sits as it scrolls: it waits at the start,
 * slides until its end shows, waits, and slides back, over and over.
 */
public final class TextScroll {
    /** Seconds the text rests at each end. */
    public static final double PAUSE = 0.8;
    /** The slowest scroll, in screen pixels a second, so short overflows don't crawl. */
    public static final double MIN_SPEED = 24;
    /** The fastest scroll on screen, in screen pixels a second: big title letters blur past this. */
    public static final double MAX_SCREEN_SPEED = 120;
    /** The fastest scroll in the text's own units a second, about six letters, so it can be read. */
    public static final double MAX_TEXT_SPEED = 36;

    private TextScroll() {}

    /** How far the text is moved left, in its own units, {@code seconds} after it appeared. */
    public static double offset(int textWidth, int room, double seconds, double speed) {
        int travel = textWidth - room;
        if (travel <= 0 || speed <= 0 || seconds <= 0) return 0;
        double move = travel / speed;
        double cycle = 2 * (PAUSE + move);
        double t = seconds % cycle;
        if (t < PAUSE) return 0;
        t -= PAUSE;
        if (t < move) return t * speed;
        t -= move;
        if (t < PAUSE) return travel;
        t -= PAUSE;
        return travel - t * speed;
    }

    /**
     * A speed, in the text's own units a second, that shows the whole line once within
     * {@code windowSeconds} when that can be done at a readable pace. Never faster than
     * {@link #MAX_TEXT_SPEED} or {@link #MAX_SCREEN_SPEED} (the line is kept up longer
     * instead), and never slower than {@link #MIN_SPEED} screen pixels a second.
     */
    public static double speed(int textWidth, int room, float scale, double windowSeconds) {
        int travel = Math.max(0, textWidth - room);
        float s = Math.max(0.01f, scale);
        double slowest = MIN_SPEED / s;
        double fastest = Math.min(MAX_TEXT_SPEED, MAX_SCREEN_SPEED / s);
        double time = Math.max(0.5, windowSeconds - 2 * PAUSE);
        return Math.min(fastest, Math.max(slowest, travel / time));
    }

    /** Seconds from a line's first showing until its end has shown and rested once. */
    public static double readSeconds(int textWidth, int room, double speed) {
        int travel = textWidth - room;
        if (travel <= 0 || speed <= 0) return 0;
        return 2 * PAUSE + travel / speed;
    }

    /** The width, in the text's own units, that fits on a screen {@code guiWidth} wide at {@code scale}. */
    public static int room(int guiWidth, float scale) {
        return (int) Math.floor((guiWidth - 2 * 8) / Math.max(0.01f, scale));
    }
}
