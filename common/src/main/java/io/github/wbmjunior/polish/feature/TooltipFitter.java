package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.TooltipFit;
import io.github.wbmjunior.polish.core.util.TooltipPages;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import io.github.wbmjunior.polish.mixin.fixes.tooltip_fit.ClientTextTooltipAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * fixes.tooltip_fit: a tooltip too wide for the screen is wrapped onto more lines, and one too
 * tall is split into pages. Each page repeats the item's name and ends with a "Page 1 of 3" line;
 * the pages turn by themselves every few seconds, and Shift+scroll (or Page Up and Page Down,
 * for anyone who has trouble scrolling) flips them by hand while the tooltip shows.
 */
public final class TooltipFitter {
    public static final String ID = "fixes.tooltip_fit";
    /** A key press counts for the tooltip only if it was drawn this recently. */
    private static final long SHOWN_NANOS = 250_000_000L;
    /** A paged tooltip unseen this long starts over on its first page when it shows again (long enough for slow frames). */
    private static final long RESET_NANOS = 1_000_000_000L;
    private static boolean drawing;
    private static int lastLines = -1;
    private static String pagedKey = "";
    private static int page;
    private static int pages;
    private static long pagedDrawnNanos;
    /** When the page now showing came up; the tooltip turns to the next page {@link TooltipPages#AUTO_SECONDS} later. */
    private static long pageSinceNanos;

    private TooltipFitter() {}

    /** Draws the lines Polish chose, through the loader's own tooltip method. */
    public interface Drawer {
        void draw(List<ClientTooltipComponent> lines, int linesBeforeExtraSpace);
    }

    /** Returns true when it drew the tooltip itself, so vanilla's drawing should be skipped. */
    public static boolean fit(GuiGraphicsExtractor g, Font font, List<ClientTooltipComponent> lines, int xo, int yo,
                              ClientTooltipPositioner positioner, @Nullable Identifier style, int linesBeforeExtraSpace) {
        return fit(g, font, lines, xo, linesBeforeExtraSpace,
                (shown, extra) -> g.tooltip(font, shown, xo, yo, positioner, style, extra));
    }

    /**
     * The same, drawing through {@code drawer}: NeoForge draws item tooltips through its own
     * method that also takes the item, so the item's tooltip events still see it.
     */
    public static boolean fit(GuiGraphicsExtractor g, Font font, List<ClientTooltipComponent> lines, int xo,
                              int linesBeforeExtraSpace, Drawer drawer) {
        if (drawing || !Polish.on(ID) || lines.isEmpty()) return false;
        int screenW = g.guiWidth();
        int screenH = g.guiHeight();

        int widest = 0;
        for (ClientTooltipComponent line : lines) widest = Math.max(widest, line.getWidth(font));
        boolean wrap = TooltipFit.needsWrap(widest, screenW, xo);
        List<ClientTooltipComponent> out = lines;
        int extra = linesBeforeExtraSpace;
        if (wrap) {
            int width = TooltipFit.availableWidth(screenW, xo);
            out = new ArrayList<>(lines.size() + 4);
            for (int i = 0; i < lines.size(); i++) {
                ClientTooltipComponent line = lines.get(i);
                if (line instanceof ClientTextTooltip text && line.getWidth(font) > width) {
                    List<FormattedCharSequence> split = font.split(toText(((ClientTextTooltipAccessor) text).polish$text()), width);
                    for (FormattedCharSequence part : split) out.add(ClientTooltipComponent.create(part));
                } else {
                    out.add(line);
                }
                if (i == linesBeforeExtraSpace - 1) extra = out.size();
            }
        }

        int[] heights = new int[out.size()];
        int height = 0;
        for (int i = 0; i < heights.length; i++) height += heights[i] = out.get(i).getHeight(font);
        int room = TooltipFit.room(screenH);
        boolean tall = height > room && out.size() > 1;
        if (!wrap && !tall) return false;

        List<ClientTooltipComponent> shown = out;
        int shownExtra = extra;
        if (tall) {
            // The name, and whatever vanilla sets apart with it, starts every page.
            int header = extra > 0 && extra <= 3 && extra < out.size() ? extra : 1;
            int headerHeight = 0;
            for (int i = 0; i < header; i++) headerHeight += heights[i];
            ClientTooltipComponent footer = footer(0, 2);
            int bodyRoom = room - headerHeight - 2 - footer.getHeight(font) - 2;
            List<Integer> starts = TooltipPages.starts(heights, header, Math.max(1, bodyRoom));

            String key = keyOf(out, header, starts.size());
            long now = System.nanoTime();
            // A new tooltip, or the same one hovered again after a gap, opens on its first page.
            if (!key.equals(pagedKey) || now - pagedDrawnNanos > RESET_NANOS) {
                pagedKey = key;
                page = 0;
                pageSinceNanos = now;
            }
            pages = starts.size();
            page = TooltipPages.step(page, 0, pages);
            if (now - pageSinceNanos >= (long) (TooltipPages.AUTO_SECONDS * 1e9)) {
                page = TooltipPages.next(page, pages);
                pageSinceNanos = now;
            }
            pagedDrawnNanos = now;

            int from = starts.get(page);
            int to = page + 1 < pages ? starts.get(page + 1) : out.size();
            shown = new ArrayList<>(header + (to - from) + 1);
            shown.addAll(out.subList(0, header));
            shown.addAll(out.subList(from, to));
            shown.add(footer(page, pages));
            shownExtra = header;
        }

        lastLines = shown.size();
        drawing = true;
        try {
            drawer.draw(shown, shownExtra);
        } finally {
            drawing = false;
        }
        return true;
    }

    /** Whether a paged tooltip is on screen now. */
    private static boolean pagedShowing() {
        return Polish.on(ID) && pages >= 2 && System.nanoTime() - pagedDrawnNanos <= SHOWN_NANOS;
    }

    /** Flips by hand, and gives the new page its full time before it turns by itself. */
    private static void flip(int step) {
        page = TooltipPages.step(page, step, pages);
        pageSinceNanos = System.nanoTime();
    }

    /**
     * Page Up and Page Down flip a paged tooltip while it shows (a backup for Shift+scroll).
     * Returns true when the key was used, so nothing else acts on it.
     */
    public static boolean onKey(int key) {
        if (!pagedShowing()) return false;
        if (key == KEY_PAGEUP) flip(-1);
        else if (key == KEY_PAGEDOWN) flip(1);
        else return false;
        return true;
    }

    /**
     * Shift+scroll flips a paged tooltip while it shows: up for the page before, down for the next.
     * Sideways scrolling counts too, since some systems turn Shift+wheel into it. Returns true when
     * the scroll was used.
     */
    public static boolean onScroll(double scrollX, double scrollY, boolean shift) {
        if (!shift || !pagedShowing()) return false;
        double amount = scrollY != 0 ? scrollY : scrollX;
        if (amount == 0) return false;
        flip(amount > 0 ? -1 : 1);
        return true;
    }

    private static final int KEY_PAGEUP = com.mojang.blaze3d.platform.InputConstants.KEY_PAGEUP;
    private static final int KEY_PAGEDOWN = com.mojang.blaze3d.platform.InputConstants.KEY_PAGEDOWN;

    /** "< Page 2 of 3 >", with an arrow lit only where there is a page to go to. */
    static Component pageLine(int page, int pages) {
        Style lit = Style.EMPTY.withColor(ChatFormatting.YELLOW);
        Style dim = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY);
        return Component.empty()
                .append(Component.literal("\u25C0 ").withStyle(page > 0 ? lit : dim))
                .append(Component.translatable("polish.tooltip.page", page + 1, pages).withStyle(ChatFormatting.GRAY))
                .append(Component.literal(" \u25B6").withStyle(page + 1 < pages ? lit : dim));
    }

    /** The page line with the Shift key and mouse wheel drawn as icons after it. */
    static ClientTooltipComponent footer(int page, int pages) {
        lastFooter = new PageFooter(pageLine(page, pages), Component.translatable("polish.key.shift"));
        return lastFooter;
    }

    private static PageFooter lastFooter;

    /** For the client tests: the key the last page line showed as an icon, or null. */
    public static String lastFooterKey() {
        return lastFooter == null ? null : lastFooter.keyLabel().getString();
    }

    /** Tells one tooltip from another, so a new one opens on its first page. */
    private static String keyOf(List<ClientTooltipComponent> lines, int header, int pageCount) {
        StringBuilder sb = new StringBuilder().append(lines.size()).append('|').append(pageCount);
        for (int i = 0; i < header; i++) {
            sb.append('|');
            if (lines.get(i) instanceof ClientTextTooltip text) {
                ((ClientTextTooltipAccessor) text).polish$text().accept((index, st, cp) -> {
                    sb.appendCodePoint(cp);
                    return true;
                });
            }
        }
        return sb.toString();
    }

    /** For the client tests. */
    public static int lastLines() { return lastLines; }

    public static int page() { return page; }

    public static int pages() { return pages; }

    /** Turns already-laid-out text back into styled text so it can be wrapped again. */
    static FormattedText toText(FormattedCharSequence seq) {
        List<FormattedText> parts = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        Style[] current = {null};
        seq.accept((index, style, codePoint) -> {
            if (current[0] != null && !style.equals(current[0])) {
                parts.add(FormattedText.of(run.toString(), current[0]));
                run.setLength(0);
            }
            current[0] = style;
            run.appendCodePoint(codePoint);
            return true;
        });
        if (current[0] != null) parts.add(FormattedText.of(run.toString(), current[0]));
        return FormattedText.composite(parts);
    }
}
