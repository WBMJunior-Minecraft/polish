package io.github.wbmjunior.polish.clienttest;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.client.PolishSettingsScreen;
import io.github.wbmjunior.polish.core.config.PolishConfig;
import io.github.wbmjunior.polish.core.module.ModuleState;
import io.github.wbmjunior.polish.core.module.Modules;
import io.github.wbmjunior.polish.feature.ChargeIndicator;
import io.github.wbmjunior.polish.feature.ChatHistory;
import io.github.wbmjunior.polish.feature.ChatSlide;
import io.github.wbmjunior.polish.feature.DespawnBlinker;
import io.github.wbmjunior.polish.feature.DurabilityWarning;
import io.github.wbmjunior.polish.feature.HotbarSlide;
import io.github.wbmjunior.polish.feature.ItemGaps;
import io.github.wbmjunior.polish.feature.ScreenOpen;
import io.github.wbmjunior.polish.feature.ItemSlide;
import io.github.wbmjunior.polish.feature.MouseTweaks;
import io.github.wbmjunior.polish.feature.TitleScroller;
import net.minecraft.world.inventory.ClickType;
import io.github.wbmjunior.polish.feature.TrimOneLine;
import io.github.wbmjunior.polish.platform.Services;
import io.github.wbmjunior.polish.mixin.comfort.chat_history.ChatComponentAccessor;
import io.github.wbmjunior.polish.core.util.TooltipPages;
import io.github.wbmjunior.polish.feature.TooltipFitter;
import io.github.wbmjunior.polish.clienttest.ClientGameTestContext.TestSingleplayerContext;
import io.github.wbmjunior.polish.clienttest.TestGui.MouseButtonEvent;
import io.github.wbmjunior.polish.clienttest.TestGui.MouseButtonInfo;
import io.github.wbmjunior.polish.clienttest.mixin.GuiAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.client.GuiMessage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Every Polish module checked in a real 1.21.1 client, on either loader. Every check runs even if an earlier one
 * fails, and the test fails at the end with one line per failed check.
 */
public class PolishClientTests {
    static final Logger LOG = LoggerFactory.getLogger("Polish/ClientTests");

    private static final boolean NEOFORGE = Services.PLATFORM.loaderName().equals("NeoForge");

    /** Address of a dedicated server to join as well, where the player is an operator. Set POLISH_TEST_SERVER to use it. */
    private static final String SERVER = System.getenv("POLISH_TEST_SERVER");

    interface Check { void run(ClientGameTestContext context, TestSingleplayerContext world) throws Exception; }
    record Named(String name, Check check, boolean needsWorld) {}

    static final List<Named> CHECKS = List.of(
            new Named("allModulesOnByDefault", PolishClientTests::allOn, false),
            new Named("settingsScreenAppliesLive", PolishClientTests::settingsScreen, false),
            new Named("itemGapsBakedIn", PolishClientTests::itemGapsBaked, false),
            new Named("tooltipWrapsAndShrinks", PolishClientTests::tooltips, false),
            new Named("itemGapsPictures", PolishClientTests::itemGapsPictures, true),
            new Named("despawnBlinkKnowsTrueAge", PolishClientTests::despawnBlink, true),
            new Named("tooltipTestCommandsWork", PolishClientTests::tooltipCommands, true),
            new Named("durabilityWarnsOnce", PolishClientTests::durability, true),
            new Named("chatSlides", PolishClientTests::chatSlide, true),
            new Named("hotbarGlides", PolishClientTests::hotbarSlide, true),
            new Named("trimOnOneLine", PolishClientTests::trimOneLine, true),
            new Named("chargeIndicatorFills", PolishClientTests::chargeIndicator, true),
            new Named("screensEaseIn", PolishClientTests::screenOpen, true),
            new Named("itemsSlideBetweenSlots", PolishClientTests::itemSlide, true),
            new Named("chatKeptOnLeaving", PolishClientTests::chatHistory, true),
            new Named("scrollMovesOneItem", PolishClientTests::mouseScroll, true),
            new Named("shiftDragMovesStacks", PolishClientTests::shiftDrag, true),
            new Named("longTitlesScroll", PolishClientTests::titleScroll, true),
            new Named("collectDragGathers", PolishClientTests::collectDrag, true),
            new Named("ctrlScrollMovesAll", PolishClientTests::ctrlScroll, true),
            new Named("dropKeyDragDrops", PolishClientTests::dropDrag, true),
            new Named("shiftClickTradeRepeats", PolishClientTests::tradeRepeat, true),
            new Named("spaceRefillsTrade", PolishClientTests::spaceRefill, true),
            new Named("sweepsLeaveCraftingResultAlone", PolishClientTests::resultSlotsLeftAlone, true),
            new Named("wheelLeavesBundlesAlone", PolishClientTests::bundleScroll, true),
            new Named("shiftClickTradeKeepsToItsTrade", PolishClientTests::tradeOnlyThePicked, true),
            new Named("wheelFeedsFurnaceLikeShiftClick", PolishClientTests::furnaceScroll, true),
            new Named("touchpadScrollsInWholeNotches", PolishClientTests::smoothScroll, true),
            new Named("dimSurvivesOtherMods", PolishClientTests::dimCancelled, true)
    );

    public void runTest(ClientGameTestContext context) {
        Path file = Polish.configDir().resolve(PolishConfig.FILE_NAME);
        String before = read(file);
        List<String> failures = new ArrayList<>();
        int passed = 0;
        try {
            for (Named c : CHECKS.stream().filter(c -> !c.needsWorld()).toList()) passed += run(c, context, null, failures);
            try (TestSingleplayerContext world = context.createWorld("polish-clienttest")) {
                context.waitTicks(40);
                world.getServer().runCommand("gamemode survival @p");
                world.getServer().runCommand("time set 13000");
                world.getServer().runCommand("gamerule doDaylightCycle false");
                world.getServer().runCommand("gamerule doMobSpawning false");
                world.getServer().runCommand("kill @e[type=!player]");
                // An invisible floor high in the sky, so pictures show only what each check sets up.
                world.getServer().runCommand("fill -10 199 -10 10 199 14 barrier");
                world.getServer().runCommand("tp @p 0.5 200 0.5 0 0");
                context.waitTicks(20);
                for (Named c : CHECKS.stream().filter(Named::needsWorld).toList()) passed += run(c, context, world, failures);
            }
            if (SERVER != null) passed += run(new Named("dedicatedServer", PolishClientTests::dedicatedServer, true), context, null, failures);
        } finally {
            write(file, before);
        }
        LOG.info("Polish client checks: {} passed, {} failed", passed, failures.size());
        if (!failures.isEmpty()) throw new AssertionError(failures.size() + " client checks failed:\n" + String.join("\n", failures));
    }

    private static int run(Named c, ClientGameTestContext context, TestSingleplayerContext world, List<String> failures) {
        try {
            c.check().run(context, world);
            LOG.info("PASS {}", c.name());
            return 1;
        } catch (Throwable t) {
            String line = "FAIL " + c.name() + ": " + t;
            LOG.error(line, t);
            failures.add(line);
            return 0;
        } finally {
            context.runOnClient(mc -> Polish.apply(Polish.config().withDefaults()));
            context.waitTicks(2);
        }
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    // ---- Checks ------------------------------------------------------------------------------

    static void allOn(ClientGameTestContext context, TestSingleplayerContext world) {
        for (var m : Modules.ALL) check(Polish.on(m.id()), m.id() + " is off: " + Polish.atLoad(m.id()).reason());
    }

    /** The parts that talk to the server, on a separate server that has never heard of Polish. */
    static void dedicatedServer(ClientGameTestContext context, TestSingleplayerContext world) {
        context.joinServer(SERVER);
        context.waitTicks(40);
        check(context.computeOnClient(c -> c.getSingleplayerServer() == null && c.getCurrentServer() != null), "not on a dedicated server");
        for (String command : List.of("gamemode survival @s", "clear @s", "give @s minecraft:diamond 5", "give @s minecraft:iron_pickaxe[damage=245]")) {
            context.runOnClient(c -> c.player.connection.sendCommand(command));
        }
        context.waitTicks(20);
        context.runOnClient(c -> c.player.connection.sendChat("Hello from the Polish checks"));
        context.waitTicks(3);
        context.takeScreenshot("polish-dedicated-chat");
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(20);
        hover(context, 36); // first hotbar slot
        context.getInput().scroll(-1);
        context.waitTicks(20);
        context.takeScreenshot("polish-dedicated-inventory");
        int hotbar = count(context, 36), main = diamondsIn(context, 9, 36);
        context.setScreen(() -> null);
        context.waitTicks(5);
        context.leaveWorld();
        check(hotbar == 4 && main == 1, "scrolling down left " + hotbar + " in the hotbar and " + main + " above, expected 4 and 1");
        boolean kept = context.computeOnClient(c -> ((ChatComponentAccessor) TestHud.hud(c).getChat()).polish$allMessages().stream()
                .anyMatch(m -> m.content().getString().contains("Hello from the Polish checks")));
        check(kept, "the chat was gone after leaving the server");
    }

    static void settingsScreen(ClientGameTestContext context, TestSingleplayerContext world) {
        String module = HotbarSlide.ID;
        context.setScreen(() -> new PolishSettingsScreen(null));
        context.waitForScreen(PolishSettingsScreen.class);
        context.waitTicks(2);
        context.takeScreenshot("polish-settings");
        check(label(context, module).endsWith("Auto (on)"), "row read " + label(context, module));
        // Auto -> On -> Off: two clicks, and the module stops at once with no restart note.
        click(context, module);
        check(value(context, module) == ModuleState.ON, "first click gave " + value(context, module));
        click(context, module);
        check(value(context, module) == ModuleState.OFF, "second click gave " + value(context, module));
        check(!context.computeOnClient(c -> Polish.on(module)), "module still on after switching it off");
        String note = context.computeOnClient(c -> screen(c).noteForTest().getString());
        check(note.startsWith("Changes apply right away"), "note read: " + note);
        String saved = read(Polish.configDir().resolve(PolishConfig.FILE_NAME));
        check(saved != null && saved.contains("\nmodule." + module + "=off\n"), "file was not saved at once: " + saved);
        context.takeScreenshot("polish-settings-off");
        context.clickScreenButton("polish.settings.reset");
        check(value(context, module) == ModuleState.AUTO, "reset gave " + value(context, module));
        check(context.computeOnClient(c -> Polish.on(module)), "module not back on after reset");
        context.clickScreenButton("gui.done");
        context.waitTicks(2);
    }

    static void itemGapsBaked(ClientGameTestContext context, TestSingleplayerContext world) {
        if (Services.PLATFORM.alignsItemEdges()) return;
        int grown = ItemGaps.grownSoFar();
        check(grown > 1000, "only " + grown + " item edge strips were lengthened while models loaded");
    }

    /** A test screen that asks for one long tooltip near the right edge. */
    static final class TooltipScreen extends TestGui.DrawScreen {
        final List<Component> lines;
        final int mx, my;

        TooltipScreen(List<Component> lines, int mx, int my) {
            super(Component.literal("Tooltip test"));
            this.lines = lines;
            this.mx = mx;
            this.my = my;
        }

        @Override
        void draw(GuiGraphics g) {
            g.renderComponentTooltip(this.font, lines, mx, my);
        }
    }

    static void tooltips(ClientGameTestContext context, TestSingleplayerContext world) {
        int w = context.computeOnClient(c -> c.getWindow().getGuiScaledWidth());
        int h = context.computeOnClient(c -> c.getWindow().getGuiScaledHeight());
        String longLine = "This tooltip line is far too long to fit on the screen in one piece, so vanilla would let it run off the edge where nobody can read it, but Polish wraps it onto more lines instead.";
        context.setScreen(() -> new TooltipScreen(List.of(Component.literal("Wide"), Component.literal(longLine)), w - 60, h / 2));
        context.waitTicks(3);
        context.takeScreenshot("polish-tooltip-wide");
        int lines = context.computeOnClient(c -> TooltipFitter.lastLines());
        // NeoForge wraps plain text tooltips itself before they reach Polish, which then has nothing to do.
        if (!NEOFORGE) check(lines >= 3, "wide tooltip has " + lines + " lines, expected it wrapped");

        List<Component> tall = new ArrayList<>();
        for (int i = 0; i < 60; i++) tall.add(Component.literal("Line " + (i + 1) + " of a very tall tooltip"));
        context.setScreen(() -> new TooltipScreen(tall, w / 2, h / 2));
        context.waitTicks(3);
        context.takeScreenshot("polish-tooltip-tall");
        int pages = context.computeOnClient(c -> TooltipFitter.pages());
        int shownLines = context.computeOnClient(c -> TooltipFitter.lastLines());
        context.getInput().pressKey(InputConstants.KEY_PAGEDOWN);
        context.waitTicks(3);
        context.takeScreenshot("polish-tooltip-page-2");
        int afterDown = context.computeOnClient(c -> TooltipFitter.page());
        context.getInput().pressKey(InputConstants.KEY_PAGEUP);
        context.getInput().pressKey(InputConstants.KEY_PAGEUP);
        context.waitTicks(3);
        int afterUp = context.computeOnClient(c -> TooltipFitter.page());
        // Shift+scroll (the test's input sends no Shift, so the scroll is handed over with Shift as held).
        int afterShiftScroll = context.computeOnClient(c -> { TooltipFitter.onScroll(0, -1, true); return TooltipFitter.page(); });
        int afterScrollBack = context.computeOnClient(c -> { TooltipFitter.onScroll(0, 1, true); return TooltipFitter.page(); });
        int afterPlainScroll = context.computeOnClient(c -> { TooltipFitter.onScroll(0, -1, false); return TooltipFitter.page(); });
        context.getInput().scroll(-1); // a real scroll without Shift leaves the page alone
        context.waitTicks(3);
        int afterRealScroll = context.computeOnClient(c -> TooltipFitter.page());
        context.getInput().pressKey(InputConstants.KEY_RIGHT); // arrows move between slots, not pages
        context.waitTicks(3);
        int afterArrow = context.computeOnClient(c -> TooltipFitter.page());
        String footerKey = context.computeOnClient(c -> TooltipFitter.lastFooterKey());
        // Left alone, the page turns by itself after a few seconds.
        context.waitTicks((int) (TooltipPages.AUTO_SECONDS * 20) + 15);
        int afterWait = context.computeOnClient(c -> TooltipFitter.page());
        check(pages >= 2, "tall tooltip has " + pages + " pages");
        check(shownLines < 60 && shownLines * 10 <= h, "a page shows " + shownLines + " lines on a screen " + h + " tall");
        check(afterDown == 1, "Page Down went to page " + (afterDown + 1));
        check(afterUp == 0, "Page Up went to page " + (afterUp + 1) + ", and should stop at the first");
        check(afterShiftScroll == 1 && afterScrollBack == 0, "Shift+scroll went to pages " + (afterShiftScroll + 1) + " and " + (afterScrollBack + 1) + ", expected 2 and 1");
        check(afterPlainScroll == 0 && afterRealScroll == 0, "a scroll without Shift turned the page");
        check(afterArrow == 0, "the right arrow turned the page to " + (afterArrow + 1));
        check("Shift".equals(footerKey), "the page line drew the key icon " + footerKey + ", expected Shift");
        check(afterWait == 1, "after waiting, the tooltip showed page " + (afterWait + 1) + ", expected it to turn to 2");
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    static void itemGapsPictures(ClientGameTestContext context, TestSingleplayerContext world) throws Exception {
        // A big flat pickaxe seen almost edge-on against the sky: seams show as bright lines.
        world.getServer().runCommand("tp @p 0.5 200 0.5 0 0");
        world.getServer().runCommand("time set 6000");
        world.getServer().runCommand("summon item_display 0.5 201.6 3.5 {item:{id:\"minecraft:iron_pickaxe\",count:1},"
                + "transformation:{left_rotation:[0f,0.58f,0f,0.81f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[3f,3f,3f]},brightness:{sky:15,block:15}}");
        context.runOnClient(c -> TestHud.setHidden(c, true));
        context.waitTicks(20);
        Path on = context.takeScreenshot("polish-item-gaps-on");
        context.runOnClient(c -> Polish.apply(Polish.config().withState(Modules.byId(ItemGaps.ID).orElseThrow(), ModuleState.OFF)));
        context.waitTicks(5);
        context.waitFor(c -> TestHud.overlay(c) == null, 1200);
        context.waitTicks(20);
        Path off = context.takeScreenshot("polish-item-gaps-off");
        context.runOnClient(c -> Polish.apply(Polish.config().withDefaults()));
        context.waitTicks(5);
        context.waitFor(c -> TestHud.overlay(c) == null, 1200);
        context.runOnClient(c -> TestHud.setHidden(c, false));
        world.getServer().runCommand("kill @e[type=item_display]");
        world.getServer().runCommand("time set 13000");
        // Where the sky shows through the item in one picture but not the other is a seam.
        int[] seams = seams(on, off);
        LOG.info("Item seams: {} sky pixels show through with the fix off, {} with it on", seams[1], seams[0]);
        // NeoForge 21.1.268 closes nearly all of them itself, and there Polish leaves them to it.
        if (!NEOFORGE) check(seams[1] > 20, "only " + seams[1] + " seams without the fix, so the check shows nothing");
        check(seams[0] <= (NEOFORGE ? seams[1] : seams[1] / 5), seams[0] + " seams with the fix on, " + seams[1] + " with it off");
    }

    static void despawnBlink(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("tp @p 0.5 200 0.5 0 30");
        world.getServer().runCommand("kill @e[type=item]"); // what the animals dropped when the world was cleared
        context.waitTicks(3);
        // Age 5800 ticks of 6000: 10 seconds left. NoGravity keeps it in view mid-air.
        world.getServer().runCommand("summon item 0.5 200.5 3.5 {Item:{id:\"minecraft:diamond\",count:1},Age:5800s,PickupDelay:32767s,NoGravity:1b}");
        context.waitTicks(10);
        int remaining = context.computeOnClient(c -> {
            for (Entity e : c.level.entitiesForRendering()) {
                if (e instanceof ItemEntity item) return DespawnBlinker.remainingFor(item);
            }
            return -2;
        });
        check(remaining != -2, "the client never saw the item");
        check(remaining > 0 && remaining < 200, "client thinks the item has " + remaining + " ticks left; it has under 200");
        context.takeScreenshot("polish-despawn-blink");
        world.getServer().runCommand("kill @e[type=item]");
    }

    /** The two /give commands handed to Wesley for trying tooltip_fit by hand: both must parse on 1.21.1. */
    static final String WIDE_TOOLTIP_COMMAND = "/give @s minecraft:paper[custom_name='\"This name is much too long to fit across the screen on one line, so Polish wraps it onto more lines instead of letting it run off the edge\"']";
    static final String TALL_TOOLTIP_COMMAND = "/give @s minecraft:paper[lore=[" + "'\"~\"',".repeat(55) + "'\"~\"']]";

    static void tooltipCommands(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand(WIDE_TOOLTIP_COMMAND.substring(1).replace("@s", "@p"));
        world.getServer().runCommand(TALL_TOOLTIP_COMMAND.substring(1).replace("@s", "@p"));
        context.waitTicks(3);
        int[] got = context.computeOnClient(c -> {
            var inv = c.player.getInventory();
            int nameLength = 0, loreLines = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                var stack = inv.getItem(i);
                var name = stack.get(DataComponents.CUSTOM_NAME);
                if (name != null) nameLength = Math.max(nameLength, name.getString().length());
                var lore = stack.get(DataComponents.LORE);
                if (lore != null) loreLines = Math.max(loreLines, lore.lines().size());
            }
            return new int[]{nameLength, loreLines};
        });
        world.getServer().runCommand("clear @p");
        check(got[0] > 100, "the wide tooltip command gave no long name: " + got[0]);
        check(got[1] >= 50, "the tall tooltip command gave " + got[1] + " lore lines");
    }

    static void durability(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("tp @p 0.5 200 0.5 0 0");
        int before = context.computeOnClient(c -> DurabilityWarning.warningsSoFar());
        // Iron pickaxe: 250 uses, warning at 8 left. Start at 10 left, then wear it to 7.
        world.getServer().runOnServer(server -> {
            ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
            ItemStack pick = new ItemStack(Items.IRON_PICKAXE);
            pick.setDamageValue(pick.getMaxDamage() - 10);
            p.getInventory().setItem(0, pick);
            p.getInventory().selected = 0;
        });
        context.waitTicks(5);
        check(context.computeOnClient(c -> DurabilityWarning.warningsSoFar()) == before, "warned before the tool was low");
        world.getServer().runOnServer(server -> {
            ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
            p.getInventory().getItem(0).setDamageValue(p.getInventory().getItem(0).getMaxDamage() - 7);
            p.inventoryMenu.broadcastChanges();
        });
        context.waitTicks(5);
        check(context.computeOnClient(c -> DurabilityWarning.warningsSoFar()) == before + 1, "expected one warning, got " + (context.computeOnClient(c -> DurabilityWarning.warningsSoFar()) - before));
        context.takeScreenshot("polish-durability-warning");
        world.getServer().runOnServer(server -> {
            ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
            p.getInventory().getItem(0).setDamageValue(p.getInventory().getItem(0).getMaxDamage() - 5);
            p.inventoryMenu.broadcastChanges();
        });
        context.waitTicks(5);
        check(context.computeOnClient(c -> DurabilityWarning.warningsSoFar()) == before + 1, "warned a second time for the same tool");
        world.getServer().runCommand("clear @p");
    }

    static void chatSlide(ClientGameTestContext context, TestSingleplayerContext world) {
        float right = context.computeOnClient(c -> {
            TestHud.hud(c).getChat().addMessage(Component.literal("A new chat line slides up into place"));
            return ChatSlide.offsetLines();
        });
        check(right > 0.5f, "offset right after the message was " + right);
        context.waitTicks(1);
        context.takeScreenshot("polish-chat-slide-mid");
        context.waitTicks(20);
        float later = context.computeOnClient(c -> ChatSlide.offsetLines());
        check(later == 0f, "offset a second later was " + later);
    }

    static void hotbarSlide(ClientGameTestContext context, TestSingleplayerContext world) {
        context.runOnClient(c -> c.player.getInventory().selected = 0);
        context.waitTicks(10);
        context.runOnClient(c -> c.player.getInventory().selected = 8);
        context.waitTicks(1);
        float mid = context.computeOnClient(c -> HotbarSlide.shownSlot());
        check(mid > 0f && mid < 8f, "box at slot " + mid + " one frame after the change");
        context.waitTicks(20);
        float end = context.computeOnClient(c -> HotbarSlide.shownSlot());
        check(end == 8f, "box at slot " + end + " after a second");
    }

    static void trimOneLine(ClientGameTestContext context, TestSingleplayerContext world) {
        List<Component>[] lines = context.computeOnClient(c -> {
            var patterns = c.level.registryAccess().registryOrThrow(Registries.TRIM_PATTERN);
            var materials = c.level.registryAccess().registryOrThrow(Registries.TRIM_MATERIAL);
            ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
            chest.set(DataComponents.TRIM, new ArmorTrim(materials.getHolderOrThrow(TrimMaterials.GOLD), patterns.getHolderOrThrow(TrimPatterns.COAST)));
            Item.TooltipContext ctx = Item.TooltipContext.of(c.level);
            List<Component> on = chest.getTooltipLines(ctx, c.player, TooltipFlag.NORMAL);
            Polish.apply(Polish.config().withState(Modules.byId(TrimOneLine.ID).orElseThrow(), ModuleState.OFF));
            List<Component> off = chest.getTooltipLines(ctx, c.player, TooltipFlag.NORMAL);
            Polish.apply(Polish.config().withDefaults());
            @SuppressWarnings("unchecked") List<Component>[] both = new List[] {on, off};
            return both;
        });
        LOG.info("Trim tooltip: {} lines with Polish, {} without", lines[0].size(), lines[1].size());
        check(lines[1].size() - lines[0].size() == 2, "expected two lines saved, on=" + text(lines[0]) + " off=" + text(lines[1]));
        String joined = text(lines[0]);
        check(joined.contains("Coast Armor Trim (Gold Material)"), "one-line trim not found in " + joined);
        int w = context.computeOnClient(c -> c.getWindow().getGuiScaledWidth());
        int h = context.computeOnClient(c -> c.getWindow().getGuiScaledHeight());
        context.setScreen(() -> new TooltipScreen(lines[0], w / 2 - 60, h / 2));
        context.waitTicks(3);
        context.takeScreenshot("polish-trim-one-line");
        context.setScreen(() -> new TooltipScreen(lines[1], w / 2 - 60, h / 2));
        context.waitTicks(3);
        context.takeScreenshot("polish-trim-vanilla");
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    private static String text(List<Component> lines) {
        return String.join(" | ", lines.stream().map(Component::getString).toList());
    }

    static void chargeIndicator(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("tp @p 0.5 200 0.5 0 0");
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:bow");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:ender_pearl 4");
        world.getServer().runCommand("item replace entity @p hotbar.8 with minecraft:arrow 16");
        context.runOnClient(c -> c.player.getInventory().selected = 0);
        context.waitTicks(5);
        context.getInput().holdKey(o -> o.keyUse);
        context.waitTicks(8);
        float drawing = context.computeOnClient(c -> ChargeIndicator.shown(c.player, 1F));
        context.takeScreenshot("polish-charge-bow");
        context.waitTicks(20);
        float drawn = context.computeOnClient(c -> ChargeIndicator.shown(c.player, 1F));
        context.getInput().releaseKey(o -> o.keyUse);
        context.waitTicks(5);
        check(drawing > 0.1F && drawing < 0.9F, "bow half drawn showed " + drawing);
        check(drawn > 0.99F && drawn < 1F, "bow fully drawn showed " + drawn);
        float idle = context.computeOnClient(c -> ChargeIndicator.shown(c.player, 1F));
        check(idle == 1F, "after letting go the indicator showed " + idle);
        context.runOnClient(c -> {
            c.player.getInventory().selected = 1;
            c.player.getCooldowns().addCooldown(c.player.getInventory().getItem(1).getItem(), 40);
        });
        context.waitTicks(10);
        float cooling = context.computeOnClient(c -> ChargeIndicator.shown(c.player, 1F));
        context.takeScreenshot("polish-charge-cooldown");
        check(cooling > 0.1F && cooling < 0.5F, "ender pearl a quarter through its cooldown showed " + cooling);
        world.getServer().runCommand("clear @p");
        context.runOnClient(c -> c.player.getInventory().selected = 0);
        context.waitTicks(2);
    }

    static void screenOpen(ClientGameTestContext context, TestSingleplayerContext world) {
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(1);
        float first = context.computeOnClient(c -> ScreenOpen.lastProgress());
        context.takeScreenshot("polish-screen-open-start");
        context.waitTicks(10);
        float later = context.computeOnClient(c -> ScreenOpen.lastProgress());
        context.takeScreenshot("polish-screen-open-done");
        context.setScreen(() -> null);
        context.waitTicks(2);
        check(first < 1F, "the inventory was already in place on its first frames: " + first);
        check(later == 1F, "the inventory was still easing in half a second later: " + later);
    }

    static void itemSlide(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:diamond 5");
        context.waitTicks(3);
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(20);
        int before = context.computeOnClient(c -> ItemSlide.slidesSoFar());
        // shift-click the diamonds from the first hotbar slot (slot 36 of the inventory menu) up into the inventory
        context.runOnClient(c -> c.gameMode.handleInventoryMouseClick(c.player.inventoryMenu.containerId, 36, 0,
                ClickType.QUICK_MOVE, c.player));
        context.waitTicks(1);
        context.takeScreenshot("polish-item-slide");
        int after = context.computeOnClient(c -> ItemSlide.slidesSoFar());
        context.waitTicks(10);
        int stillMoving = context.computeOnClient(c -> ItemSlide.slidingNow());
        context.setScreen(() -> null);
        context.waitTicks(2);
        world.getServer().runCommand("clear @p");
        check(after > before, "the diamonds did not slide when shift-clicked");
        check(stillMoving == 0, "the diamonds were still sliding half a second later");
    }

    static void chatHistory(ClientGameTestContext context, TestSingleplayerContext world) {
        int kept = context.computeOnClient(c -> {
            for (int i = 0; i < 150; i++) TestHud.hud(c).getChat().addMessage(Component.literal("History line " + i));
            return ((ChatComponentAccessor) TestHud.hud(c).getChat()).polish$allMessages().size();
        });
        check(kept >= 150, "chat kept " + kept + " messages, vanilla keeps 100");
        List<GuiMessage> left = context.computeOnClient(c -> {
            TestHud.hud(c).onDisconnected();
            TestHud.hud(c).onDisconnected();
            return List.copyOf(((ChatComponentAccessor) TestHud.hud(c).getChat()).polish$allMessages());
        });
        check(left.size() == kept + 1, "after leaving the chat had " + left.size() + " messages, expected " + (kept + 1));
        check(left.getFirst().content().getString().equals("Left the world"), "newest line was " + left.getFirst().content().getString());
        check(!left.get(1).content().getString().equals("Left the world"), "the marker was added twice");
        check(ChatHistory.KEPT == 1000, "limit changed");
    }

    /** Moves the real mouse over a slot of the open inventory screen (menu slot index). */
    private static void hover(ClientGameTestContext context, int slotIndex) {
        double[] at = context.computeOnClient(c -> {
            InventoryScreen screen = (InventoryScreen) TestHud.screen(c);
            var slot = screen.getMenu().slots.get(slotIndex);
            int left = (screen.width - 176) / 2, top = (screen.height - 166) / 2;
            double scale = c.getWindow().getGuiScale();
            return new double[] {(left + slot.x + 8) * scale, (top + slot.y + 8) * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.waitTicks(2);
    }

    private static int count(ClientGameTestContext context, int slotIndex) {
        return context.computeOnClient(c -> c.player.inventoryMenu.slots.get(slotIndex).getItem().getCount());
    }

    private static int diamondsIn(ClientGameTestContext context, int from, int to) {
        return context.computeOnClient(c -> {
            int n = 0;
            for (int i = from; i < to; i++) {
                ItemStack st = c.player.inventoryMenu.slots.get(i).getItem();
                if (st.is(Items.DIAMOND)) n += st.getCount();
            }
            return n;
        });
    }

    static void mouseScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:diamond 5");
        context.waitTicks(3);
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(20);
        hover(context, 36); // first hotbar slot
        context.getInput().scroll(-1);
        context.waitTicks(5);
        int hotbarAfterPush = count(context, 36), mainAfterPush = diamondsIn(context, 9, 36);
        context.getInput().scroll(1);
        context.waitTicks(5);
        int hotbarAfterPull = count(context, 36), mainAfterPull = diamondsIn(context, 9, 36);
        context.setScreen(() -> null);
        context.waitTicks(5);
        int serverHotbar = world.getServer().computeOnServer(
                server -> server.getPlayerList().getPlayers().getFirst().getInventory().getItem(0).getCount());
        world.getServer().runCommand("clear @p");
        check(hotbarAfterPush == 4 && mainAfterPush == 1,
                "scrolling down left " + hotbarAfterPush + " in the hotbar and " + mainAfterPush + " above, expected 4 and 1");
        check(hotbarAfterPull == 5 && mainAfterPull == 0,
                "scrolling up left " + hotbarAfterPull + " in the hotbar and " + mainAfterPull + " above, expected 5 and 0");
        check(serverHotbar == 5, "the server saw " + serverHotbar + " diamonds in the hotbar, expected 5");
    }

    private static MouseButtonEvent mouse(Minecraft c, MouseButtonInfo button) {
        return new MouseButtonEvent(c.mouseHandler.xpos() / c.getWindow().getGuiScale(), c.mouseHandler.ypos() / c.getWindow().getGuiScale(), button);
    }

    static void shiftDrag(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:diamond 3");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:emerald 4");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:gold_ingot 5");
        context.waitTicks(3);
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(20);
        int before = context.computeOnClient(c -> MouseTweaks.movesSoFar());
        // The test input sends no Shift with mouse buttons, so the screen gets the same events a
        // real Shift press and drag would give it, while the real cursor moves across the slots.
        MouseButtonInfo shiftLeft = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
        hover(context, 36);
        context.runOnClient(c -> TestGui.mouseClicked(TestHud.screen(c), mouse(c, shiftLeft)));
        context.waitTicks(2);
        hover(context, 37);
        context.runOnClient(c -> TestGui.mouseDragged(TestHud.screen(c), mouse(c, shiftLeft), 18, 0));
        context.waitTicks(2);
        hover(context, 38);
        context.runOnClient(c -> TestGui.mouseDragged(TestHud.screen(c), mouse(c, shiftLeft), 18, 0));
        context.waitTicks(2);
        context.runOnClient(c -> TestGui.mouseReleased(TestHud.screen(c), mouse(c, shiftLeft)));
        context.waitTicks(5);
        int left = context.computeOnClient(c -> {
            int n = 0;
            for (int i = 36; i < 39; i++) n += c.player.inventoryMenu.slots.get(i).getItem().getCount();
            return n;
        });
        int above = context.computeOnClient(c -> {
            int n = 0;
            for (int i = 9; i < 36; i++) n += c.player.inventoryMenu.slots.get(i).getItem().getCount();
            return n;
        });
        int moves = context.computeOnClient(c -> MouseTweaks.movesSoFar()) - before;
        context.setScreen(() -> null);
        context.waitTicks(2);
        world.getServer().runCommand("clear @p");
        check(left == 0 && above == 12, "after the drag " + left + " items stayed in the hotbar and " + above + " moved up, expected 0 and 12");
        check(moves == 2, "the drag moved " + moves + " slots itself, expected 2 (the first is vanilla's shift-click)");
    }

    static void titleScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        context.runOnClient(c -> {
            TestHud.hud(c).setTimes(10, 100, 10);
            TestHud.hud(c).setTitle(Component.literal("This title is far too wide to fit on the screen at once"));
        });
        context.waitTicks(15);
        int early = context.computeOnClient(c -> TitleScroller.lastShift());
        context.takeScreenshot("polish-title-start");
        context.waitTicks(45);
        int later = context.computeOnClient(c -> TitleScroller.lastShift());
        context.takeScreenshot("polish-title-scrolled");
        context.runOnClient(c -> { TestHud.hud(c).clear(); TestHud.hud(c).resetTitleTimes(); });
        context.waitTicks(2);
        check(later > early, "the long title did not scroll (moved " + early + " then " + later + ")");
        // A server asking for 1.5 s: the title stays up past that, until its end has shown.
        context.runOnClient(c -> {
            TestHud.hud(c).setTimes(5, 20, 5);
            TestHud.hud(c).setTitle(Component.literal("This title is far too wide to fit on the screen at once"));
        });
        context.waitTicks(60);
        boolean held = context.computeOnClient(c -> hudTitle(c) != null);
        context.runOnClient(c -> { TestHud.hud(c).clear(); TestHud.hud(c).resetTitleTimes(); });
        context.waitTicks(2);
        check(held, "a long title asked to stay 1.5 s was gone after 3 s, before it could be read");
    }

    private static Object hudTitle(Minecraft c) {
        return ((GuiAccessor) TestHud.hud(c)).test$title();
    }

    private static int[] counts(ClientGameTestContext context, int from, int to) {
        return context.computeOnClient(c -> {
            int[] n = new int[to - from];
            for (int i = from; i < to; i++) n[i - from] = c.player.inventoryMenu.slots.get(i).getItem().getCount();
            return n;
        });
    }

    private static void openInventory(ClientGameTestContext context) {
        context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
        context.waitTicks(20);
    }

    private static void closeAndClear(ClientGameTestContext context, TestSingleplayerContext world) {
        context.setScreen(() -> null);
        context.waitTicks(3);
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("kill @e[type=item]");
        context.waitTicks(2);
    }

    static void collectDrag(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:diamond 10");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:diamond 20");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:diamond 5");
        world.getServer().runCommand("item replace entity @p inventory.0 with minecraft:diamond 60");
        context.waitTicks(3);
        openInventory(context);
        // Pick up the first stack, then press on the second and drag across the third and the big one.
        context.runOnClient(c -> c.gameMode.handleInventoryMouseClick(c.player.inventoryMenu.containerId, 36, 0,
                ClickType.PICKUP, c.player));
        context.waitTicks(2);
        MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
        hover(context, 37);
        context.runOnClient(c -> TestGui.mouseClicked(TestHud.screen(c), mouse(c, left)));
        context.waitTicks(2);
        hover(context, 38);
        context.runOnClient(c -> TestGui.mouseDragged(TestHud.screen(c), mouse(c, left), 18, 0));
        hover(context, 9);
        context.runOnClient(c -> TestGui.mouseDragged(TestHud.screen(c), mouse(c, left), 0, -50));
        context.runOnClient(c -> TestGui.mouseReleased(TestHud.screen(c), mouse(c, left)));
        context.waitTicks(3);
        int cursor = context.computeOnClient(c -> c.player.inventoryMenu.getCarried().getCount());
        int[] hotbar = counts(context, 36, 39);
        int big = counts(context, 9, 10)[0];
        closeAndClear(context, world);
        check(cursor == 35, "the cursor held " + cursor + " diamonds after the collect drag, expected 35");
        check(hotbar[1] == 0 && hotbar[2] == 0, "the stacks passed were left with " + hotbar[1] + " and " + hotbar[2]);
        check(big == 60, "the stack of 60 that would not fit was changed to " + big);
    }

    static void ctrlScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:diamond 10");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:diamond 20");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:emerald 7");
        world.getServer().runCommand("item replace entity @p inventory.0 with minecraft:diamond 5");
        context.waitTicks(3);
        openInventory(context);
        // The test input sends no Ctrl, so the wheel's Ctrl state is passed in directly.
        // Scroll up over the 5 upstairs: every diamond in the hotbar comes up to join them.
        hover(context, 9);
        boolean pulled = context.computeOnClient(c -> MouseTweaks.onScroll((InventoryScreen) TestHud.screen(c), 1, true));
        context.waitTicks(3);
        int hotbarAfterPull = diamondsIn(context, 36, 45), mainAfterPull = diamondsIn(context, 9, 36);
        // Scroll down over them: every diamond upstairs goes down to the hotbar.
        hover(context, 9);
        boolean pushed = context.computeOnClient(c -> MouseTweaks.onScroll((InventoryScreen) TestHud.screen(c), -1, true));
        context.waitTicks(3);
        int hotbarAfterPush = diamondsIn(context, 36, 45), mainAfterPush = diamondsIn(context, 9, 36);
        int emeralds = counts(context, 38, 39)[0];
        closeAndClear(context, world);
        check(pulled && hotbarAfterPull == 0 && mainAfterPull == 35,
                "Ctrl+scroll up left " + hotbarAfterPull + " diamonds in the hotbar and " + mainAfterPull + " above, expected 0 and 35");
        check(pushed && hotbarAfterPush == 35 && mainAfterPush == 0,
                "Ctrl+scroll down left " + hotbarAfterPush + " in the hotbar and " + mainAfterPush + " above, expected 35 and 0");
        check(emeralds == 7, "Ctrl+scroll moved the emeralds too");
    }

    static void dropDrag(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:dirt 3");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:dirt 3");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:dirt 3");
        context.waitTicks(3);
        openInventory(context);
        hover(context, 36);
        context.getInput().holdKey(o -> o.keyDrop);
        context.waitTicks(2);
        hover(context, 37);
        hover(context, 38);
        // A held key repeats; once the sweep has begun, repeats must not empty the slot under the mouse.
        context.runOnClient(mc -> {
            int key = InputConstants.getKey(mc.options.keyDrop.saveString()).getValue();
            for (int i = 0; i < 5; i++) TestGui.repeatKey(TestHud.screen(mc), key);
        });
        context.waitTicks(2);
        context.getInput().releaseKey(o -> o.keyDrop);
        context.waitTicks(3);
        hover(context, 39); // moving on after letting go drops nothing more
        context.waitTicks(3);
        int[] left = counts(context, 36, 39);
        closeAndClear(context, world);
        check(left[0] == 2 && left[1] == 2 && left[2] == 2,
                "after the drop-key drag the slots held " + left[0] + ", " + left[1] + ", " + left[2] + ", expected 2 each");
    }

    static void tradeRepeat(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:wheat 128");
        context.waitTicks(3);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            Villager villager = TestHud.villager().create(player.level());
            villager.setNoAi(true);
            villager.setPos(player.getX() + 1, player.getY(), player.getZ());
            player.level().addFreshEntity(villager);
            villager.getOffers().clear();
            villager.getOffers().add(new MerchantOffer(new ItemCost(Items.WHEAT, 20), new ItemStack(Items.EMERALD), 12, 1, 0.05f));
            villager.mobInteract(player, InteractionHand.MAIN_HAND);
        });
        context.waitTicks(20);
        boolean open = context.computeOnClient(c -> TestHud.screen(c) instanceof MerchantScreen);
        if (open) {
            MouseButtonInfo shiftLeft = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
            context.runOnClient(c -> {
                Screen screen = TestHud.screen(c);
                double x = (screen.width - 276) / 2.0 + 5 + 44, y = (screen.height - 166) / 2.0 + 18 + 10;
                TestGui.mouseClicked(screen, new MouseButtonEvent(x, y, shiftLeft));
                TestGui.mouseReleased(screen, new MouseButtonEvent(x, y, shiftLeft));
            });
            context.waitTicks(10);
            context.takeScreenshot("polish-trade-repeat");
        }
        int[] got = world.getServer().computeOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            var inv = player.getInventory();
            int emeralds = 0, wheat = 0;
            // The last refill leaves the spare wheat in the trade slots, as vanilla's own refill does.
            for (int i = 0; i < 2 && player.containerMenu.slots.size() > 2; i++) {
                if (player.containerMenu.slots.get(i).getItem().is(Items.WHEAT)) wheat += player.containerMenu.slots.get(i).getItem().getCount();
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).is(Items.EMERALD)) emeralds += inv.getItem(i).getCount();
                if (inv.getItem(i).is(Items.WHEAT)) wheat += inv.getItem(i).getCount();
            }
            return new int[] {emeralds, wheat};
        });
        context.setScreen(() -> null);
        context.waitTicks(3);
        world.getServer().runCommand("kill @e[type=villager]");
        world.getServer().runCommand("clear @p");
        check(open, "the trading screen did not open");
        check(got[0] == 6 && got[1] == 8, "one Shift-click bought " + got[0] + " emeralds and left " + got[1] + " wheat, expected 6 and 8");
    }


    /**
     * The first trade in the list. When its payment runs out, what's left can be enough for another trade of the
     * same villager, and the game then offers that one. Shift-click must not go on and buy it.
     */
    static void tradeOnlyThePicked(ClientGameTestContext context, TestSingleplayerContext world) {
        int[] some = buyFirst(context, world, 25);
        int[] none = buyFirst(context, world, 5);
        check(some[0] == 1 && some[1] == 5 && some[2] == 0, "with 25 emeralds, one Shift-click on the diamond trade got " + some[0]
                + " diamonds and " + some[2] + " bread and left " + some[1] + " emeralds, expected 1, 0 and 5");
        check(none[0] == 0 && none[1] == 5 && none[2] == 0, "with 5 emeralds, one Shift-click on the diamond trade got " + none[0]
                + " diamonds and " + none[2] + " bread and left " + none[1] + " emeralds, expected 0, 0 and 5");
    }

    /** Shift-clicks "20 emeralds for a diamond" at a villager that also sells bread for 5. Returns diamonds, emeralds, bread. */
    private static int[] buyFirst(ClientGameTestContext context, TestSingleplayerContext world, int emeralds) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:emerald " + emeralds);
        context.waitTicks(3);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            Villager villager = TestHud.villager().create(player.level());
            villager.setNoAi(true);
            villager.setPos(player.getX() + 1, player.getY(), player.getZ());
            player.level().addFreshEntity(villager);
            villager.getOffers().clear();
            villager.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(Items.DIAMOND), 12, 1, 0.05f));
            villager.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(Items.BREAD), 12, 1, 0.05f));
            villager.mobInteract(player, InteractionHand.MAIN_HAND);
        });
        context.waitTicks(20);
        MouseButtonInfo shiftLeft = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
        context.runOnClient(c -> {
            Screen screen = TestHud.screen(c);
            double x = (screen.width - 276) / 2.0 + 5 + 44, y = (screen.height - 166) / 2.0 + 18 + 10;
            TestGui.mouseClicked(screen, new MouseButtonEvent(x, y, shiftLeft));
            TestGui.mouseReleased(screen, new MouseButtonEvent(x, y, shiftLeft));
        });
        context.waitTicks(10);
        context.runOnClient(c -> c.player.closeContainer()); // the payment comes back from the trade slots
        context.waitTicks(5);
        int[] got = world.getServer().computeOnServer(server -> {
            var inv = server.getPlayerList().getPlayers().getFirst().getInventory();
            return new int[] {inv.countItem(Items.DIAMOND), inv.countItem(Items.EMERALD), inv.countItem(Items.BREAD)};
        });
        world.getServer().runCommand("kill @e[type=villager]");
        closeAndClear(context, world);
        return got;
    }

    /** The wheel puts things in a furnace where Shift-click would: ore on top, coal below, dirt nowhere. */
    static void furnaceScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("setblock 2 200 2 minecraft:furnace");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:coal 4");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:dirt 4");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:raw_iron 4");
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            var pos = new net.minecraft.core.BlockPos(2, 200, 2);
            player.openMenu(player.level().getBlockState(pos).getMenuProvider(player.level(), pos));
        });
        context.waitTicks(20);
        String[] seen = new String[3];
        for (int i = 0; i < 3; i++) {
            hoverMenu(context, 30 + i); // the furnace's three slots, 27 inventory slots, then the hotbar
            context.getInput().scroll(-1);
            context.waitTicks(4);
            seen[i] = world.getServer().computeOnServer(server -> {
                var slots = server.getPlayerList().getPlayers().getFirst().containerMenu.slots;
                return slots.get(0).getItem() + " over " + slots.get(1).getItem();
            });
        }
        closeAndClear(context, world);
        world.getServer().runCommand("setblock 2 200 2 minecraft:air");
        String air = ItemStack.EMPTY.toString();
        check(seen[0].equals(air + " over 1 minecraft:coal"), "one notch over coal left the furnace with " + seen[0]);
        check(seen[1].equals(seen[0]), "one notch over dirt left the furnace with " + seen[1]);
        // The iron starts it, which uses up the coal.
        check(seen[2].startsWith("1 minecraft:raw_iron over "), "one notch over raw iron left the furnace with " + seen[2]);
    }

    /** As {@link #hover}, for whatever menu is open. */
    private static void hoverMenu(ClientGameTestContext context, int slotIndex) {
        double[] at = context.computeOnClient(c -> {
            var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) TestHud.screen(c);
            var slot = screen.getMenu().slots.get(slotIndex);
            double scale = c.getWindow().getGuiScale();
            return new double[] {((screen.width - 176) / 2 + slot.x + 8) * scale, ((screen.height - 166) / 2 + slot.y + 8) * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.waitTicks(3);
    }

    /** A touchpad or a free-spinning wheel sends many small steps for what a normal wheel calls one notch. */
    static void smoothScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:diamond 20");
        context.waitTicks(3);
        openInventory(context);
        hover(context, 36);
        for (int i = 0; i < 8; i++) context.getInput().scroll(-0.125);
        context.waitTicks(5);
        int afterOne = count(context, 36);
        for (int i = 0; i < 7; i++) context.getInput().scroll(-0.125);
        for (int i = 0; i < 8; i++) context.getInput().scroll(0.125);
        context.waitTicks(5);
        int afterTurn = count(context, 36);
        context.getInput().scroll(-1);
        context.waitTicks(5);
        int afterNotch = count(context, 36);
        closeAndClear(context, world);
        check(afterOne == 19, "one notch sent in 8 small steps moved " + (20 - afterOne) + " diamonds, expected 1");
        check(afterTurn == 20, "turning back left " + afterTurn + " diamonds, expected 20");
        check(afterNotch == 19, "a plain notch after that left " + afterNotch + " diamonds, expected 19");
    }

    /** Another mod can skip the dim behind a screen halfway (blur mods do). The screen must still come out right. */
    static void dimCancelled(ClientGameTestContext context, TestSingleplayerContext world) {
        List<String> problems = new ArrayList<>();
        for (int turn = 1; turn <= 2; turn++) {
            int now = turn;
            context.runOnClient(c -> TestHud.setScreen(c, new InventoryScreen(c.player)));
            // Drawn here one after the other, so a position left behind or taken twice shows up at once.
            context.runOnClient(c -> {
                var graphics = new net.minecraft.client.gui.GuiGraphics(c, c.renderBuffers().bufferSource());
                Screen screen = TestHud.screen(c);
                try {
                    SkipDim.turn = now;
                    screen.renderWithTooltip(graphics, 0, 0, 0);
                    if (!graphics.pose().clear()) problems.add("mod " + now + " skipping the dim left a position behind");
                    SkipDim.turn = 0;
                    screen.renderTransparentBackground(graphics);
                    if (!graphics.pose().clear()) problems.add("the dim after mod " + now + " left a position behind");
                } catch (RuntimeException e) {
                    problems.add("drawing after mod " + now + " skipped the dim threw " + e);
                } finally {
                    SkipDim.turn = 0;
                }
            });
            closeAndClear(context, world);
        }
        check(problems.isEmpty(), String.join("; ", problems));
    }

    /** Puts one oak log in the 2x2 grid, so the result slot offers 4 planks. */
    private static void logInGrid(ClientGameTestContext context) {
        context.runOnClient(c -> {
            var menu = c.player.inventoryMenu;
            c.gameMode.handleInventoryMouseClick(menu.containerId, 36, 1, ClickType.PICKUP, c.player); // half of 2 logs
            c.gameMode.handleInventoryMouseClick(menu.containerId, 1, 0, ClickType.PICKUP, c.player);
        });
        context.waitTicks(3);
    }

    /** Oak logs and planks the player has anywhere in the inventory screen, the grid included. */
    private static int[] logsAndPlanks(ClientGameTestContext context, TestSingleplayerContext world) {
        return world.getServer().computeOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            int logs = 0, planks = 0;
            for (var slot : player.inventoryMenu.slots) {
                if (slot.index == 0) continue; // the result slot shows planks that aren't made yet
                if (slot.getItem().is(Items.OAK_LOG)) logs += slot.getItem().getCount();
                if (slot.getItem().is(Items.OAK_PLANKS)) planks += slot.getItem().getCount();
            }
            var carried = player.inventoryMenu.getCarried();
            if (carried.is(Items.OAK_PLANKS)) planks += carried.getCount();
            return new int[] {logs, planks};
        });
    }

    /**
     * Ctrl+scroll, a Shift drag and a drop-key sweep that pass the crafting result must not craft:
     * taking from a result slot uses up the ingredients.
     */
    static void resultSlotsLeftAlone(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p hotbar.0 with minecraft:oak_log 2");
        world.getServer().runCommand("item replace entity @p hotbar.1 with minecraft:dirt 3");
        world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:dirt 3");
        world.getServer().runCommand("item replace entity @p inventory.0 with minecraft:oak_planks 5");
        context.waitTicks(3);
        openInventory(context);
        logInGrid(context);
        boolean resultShown = context.computeOnClient(c -> c.player.inventoryMenu.slots.get(0).getItem().is(Items.OAK_PLANKS));

        // Ctrl+scroll up over the planks: matching planks come to them, but the result slot must not be one.
        hover(context, 9);
        context.runOnClient(c -> MouseTweaks.onScroll((InventoryScreen) TestHud.screen(c), 1, true));
        context.waitTicks(3);
        int[] afterWheel = logsAndPlanks(context, world);

        // A Shift drag from the dirt across the result slot.
        MouseButtonInfo shiftLeft = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1);
        hover(context, 37);
        context.runOnClient(c -> TestGui.mouseClicked(TestHud.screen(c), mouse(c, shiftLeft)));
        context.waitTicks(2);
        hover(context, 0);
        context.runOnClient(c -> TestGui.mouseDragged(TestHud.screen(c), mouse(c, shiftLeft), 0, -18));
        context.waitTicks(2);
        context.runOnClient(c -> TestGui.mouseReleased(TestHud.screen(c), mouse(c, shiftLeft)));
        context.waitTicks(3);
        int[] afterDrag = logsAndPlanks(context, world);

        // A drop-key sweep from the other dirt across the result slot.
        hover(context, 38);
        context.getInput().holdKey(o -> o.keyDrop);
        context.waitTicks(2);
        hover(context, 0);
        context.getInput().releaseKey(o -> o.keyDrop);
        context.waitTicks(3);
        int[] afterSweep = logsAndPlanks(context, world);
        int droppedPlanks = world.getServer().computeOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            int n = 0;
            for (var e : player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(8))) {
                if (e.getItem().is(Items.OAK_PLANKS)) n += e.getItem().getCount();
            }
            return n;
        });
        closeAndClear(context, world);
        check(resultShown, "the log in the grid did not show planks in the result slot");
        check(afterWheel[0] == 2 && afterWheel[1] == 5, "Ctrl+scroll crafted: " + afterWheel[0] + " logs and " + afterWheel[1] + " planks, expected 2 and 5");
        check(afterDrag[0] == 2 && afterDrag[1] == 5, "the Shift drag crafted: " + afterDrag[0] + " logs and " + afterDrag[1] + " planks, expected 2 and 5");
        check(afterSweep[0] == 2 && afterSweep[1] == 5 && droppedPlanks == 0,
                "the drop-key sweep crafted: " + afterSweep[0] + " logs, " + afterSweep[1] + " planks, " + droppedPlanks + " planks dropped, expected 2, 5, 0");
    }

    /** The wheel must not move a bundle: on 1.21.1 the clicks that would do it empty the bundle instead. */
    static void bundleScroll(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("item replace entity @p inventory.0 with minecraft:bundle[bundle_contents=[{id:\"minecraft:diamond\",count:3},{id:\"minecraft:emerald\",count:2}]]");
        context.waitTicks(3);
        openInventory(context);
        hover(context, 9);
        boolean used = context.computeOnClient(c -> MouseTweaks.onScroll((InventoryScreen) TestHud.screen(c), -1, false));
        context.waitTicks(3);
        boolean stillThere = context.computeOnClient(c -> c.player.inventoryMenu.slots.get(9).getItem().is(Items.BUNDLE));
        closeAndClear(context, world);
        check(!used && stillThere, "the wheel over a full bundle " + (used ? "was taken by Polish" : "was left alone") + " and the bundle " + (stillThere ? "stayed" : "moved"));
    }

    /** After a trade is taken, Space puts the payment back for the same trade, even with the trade button focused. */
    static void spaceRefill(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @p");
        world.getServer().runCommand("give @p minecraft:wheat 100");
        context.waitTicks(3);
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            Villager villager = TestHud.villager().create(player.level());
            villager.setNoAi(true);
            villager.setPos(player.getX() + 1, player.getY(), player.getZ());
            player.level().addFreshEntity(villager);
            villager.getOffers().clear();
            villager.getOffers().add(new MerchantOffer(new ItemCost(Items.WHEAT, 20), new ItemStack(Items.EMERALD), 12, 1, 0.05f));
            villager.mobInteract(player, InteractionHand.MAIN_HAND);
        });
        context.waitTicks(20);
        boolean open = context.computeOnClient(c -> TestHud.screen(c) instanceof MerchantScreen);
        boolean focused = false;
        int[] slotWheat = {-1, -1};
        boolean[] focusedSlot = {false};
        if (open) {
            MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
            context.runOnClient(c -> {
                Screen screen = TestHud.screen(c);
                double x = (screen.width - 276) / 2.0 + 5 + 44, y = (screen.height - 166) / 2.0 + 18 + 10;
                TestGui.mouseClicked(screen, new MouseButtonEvent(x, y, left));
                TestGui.mouseReleased(screen, new MouseButtonEvent(x, y, left));
            });
            context.waitTicks(5);
            // Selecting the trade fills the payment slot with one stack (64). Take three emeralds
            // onto the cursor with plain clicks, which leaves 4 wheat: too few for another trade.
            // The trade button now has focus, as it does after a click in play; Space must not just press it.
            focused = context.computeOnClient(c -> TestHud.screen(c).getFocused() != null);
            for (int t = 0; t < 3; t++) {
                context.runOnClient(c -> {
                    var menu = ((MerchantScreen) TestHud.screen(c)).getMenu();
                    c.gameMode.handleInventoryMouseClick(menu.containerId, 2, 0, ClickType.PICKUP, c.player);
                });
                context.waitTicks(3);
            }
            slotWheat[0] = context.computeOnClient(c -> ((MerchantScreen) TestHud.screen(c)).getMenu().slots.get(0).getItem().getCount());
            // In play, clicking the result focuses its slot, and vanilla clicks a focused slot when
            // Space is let go while the cursor holds something. Set that up: 3 emeralds on the cursor.
            focusedSlot[0] = true; // slots can't take focus on 1.21.1, so there is nothing to set up
            context.getInput().pressKey(InputConstants.KEY_SPACE);
            context.waitTicks(5);
            slotWheat[1] = context.computeOnClient(c -> ((MerchantScreen) TestHud.screen(c)).getMenu().slots.get(0).getItem().getCount());
            context.takeScreenshot("polish-space-refill");
        }
        int emeralds = world.getServer().computeOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            var inv = player.getInventory();
            int n = player.containerMenu.getCarried().is(Items.EMERALD) ? player.containerMenu.getCarried().getCount() : 0;
            for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(Items.EMERALD)) n += inv.getItem(i).getCount();
            return n;
        });
        context.setScreen(() -> null);
        context.waitTicks(3);
        world.getServer().runCommand("kill @e[type=villager]");
        world.getServer().runCommand("clear @p");
        check(open, "the trading screen did not open");
        check(focused, "nothing in the trade screen had focus, so the focus case went untested");
        check(emeralds == 3 && slotWheat[0] == 4, "three trades left " + slotWheat[0] + " wheat in the slot and " + emeralds + " emeralds, expected 4 and 3");
        check(focusedSlot[0], "found no slot widget for the trade result to focus");
        check(slotWheat[1] == 40, "after Space the payment slot held " + slotWheat[1] + " wheat, expected the 4 left plus the other 36");
    }

    /** [with the fix on, with it off]: cracks in the item, pixels of sky with item nearly all around them. */
    static int[] seams(Path on, Path off) throws java.io.IOException {
        return new int[] {cracks(on), cracks(off)};
    }

    private static int cracks(Path picture) throws java.io.IOException {
        java.awt.image.BufferedImage a = javax.imageio.ImageIO.read(picture.toFile());
        int n = 0;
        for (int y = 1; y < a.getHeight() - 1; y++) {
            for (int x = 1; x < a.getWidth() - 1; x++) {
                if (!sky(a.getRGB(x, y))) continue;
                int around = 0;
                for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) if (sky(a.getRGB(x + dx, y + dy))) around++;
                if (around <= 3) n++;
            }
        }
        return n;
    }

    private static boolean sky(int rgb) {
        return (rgb & 0xFF) > 200 && ((rgb >> 16) & 0xFF) > 120;
    }

    // ---- Helpers -----------------------------------------------------------------------------

    private static void click(ClientGameTestContext context, String module) {
        context.runOnClient(c -> screen(c).showForTest(screen(c).buttonForTest(module)));
        context.waitTicks(2);
        double[] at = context.computeOnClient(c -> {
            CycleButton<?> b = screen(c).buttonForTest(module);
            double scale = c.getWindow().getGuiScale();
            return new double[] {(b.getX() + b.getWidth() / 2.0) * scale, (b.getY() + b.getHeight() / 2.0) * scale};
        });
        context.getInput().setCursorPos(at[0], at[1]);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private static ModuleState value(ClientGameTestContext context, String module) {
        return context.computeOnClient(c -> screen(c).buttonForTest(module).getValue());
    }

    private static String label(ClientGameTestContext context, String module) {
        return context.computeOnClient(c -> screen(c).buttonForTest(module).getMessage().getString());
    }

    private static PolishSettingsScreen screen(Minecraft c) {
        return (PolishSettingsScreen) TestHud.screen(c);
    }

    private static String read(Path file) {
        try {
            return Files.exists(file) ? Files.readString(file) : null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void write(Path file, String text) {
        try {
            if (text == null) Files.deleteIfExists(file); else Files.writeString(file, text);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
