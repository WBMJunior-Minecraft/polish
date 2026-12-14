package io.github.wbmjunior.clarity.core.util;

/**
 * Layout math for keeping a tooltip on screen. Vanilla puts a tooltip 12 pixels right of the
 * mouse, or flips it to the left when it doesn't fit; a tooltip wider than either side still runs
 * off the edge, and one taller than the screen runs off the top.
 */
public final class TooltipFit {
    /** Room left between the tooltip's background and the screen edge. */
    public static final int MARGIN = 4;
    /** Vanilla's gap between the mouse and the tooltip. */
    public static final int MOUSE_GAP = 12;
    /** Never wrap narrower than this, so a tooltip near an edge doesn't become a column of words. */
    public static final int MIN_WIDTH = 80;

    private TooltipFit() {}

    /** The widest a tooltip can be and still fit on one side of the mouse. */
    public static int availableWidth(int screenWidth, int mouseX) {
        int right = screenWidth - (mouseX + MOUSE_GAP) - MARGIN;
        int left = mouseX - MOUSE_GAP - MARGIN;
        int best = Math.max(right, left);
        int whole = screenWidth - 2 * MARGIN;
        return Math.max(Math.min(best, whole), Math.min(MIN_WIDTH, whole));
    }

    /** True when some line is wider than the room there is. */
    public static boolean needsWrap(int widestLine, int screenWidth, int mouseX) {
        return widestLine > availableWidth(screenWidth, mouseX);
    }

    /**
     * 1 when the tooltip fits the screen's height; otherwise the scale that makes it fit, but never
     * below {@code minScale}, because text drawn smaller than that can't be read.
     */
    public static float scaleToFit(int tooltipHeight, int screenHeight, float minScale) {
        int room = screenHeight - 2 * MARGIN - 3;
        if (tooltipHeight <= room || tooltipHeight <= 0) return 1f;
        return Math.max(minScale, room / (float) tooltipHeight);
    }

    /** The smallest readable scale: half size, and never under one real pixel per font pixel. */
    public static float minScale(double guiScale) {
        return (float) Math.max(0.5, 1.0 / Math.max(1.0, guiScale));
    }
}
