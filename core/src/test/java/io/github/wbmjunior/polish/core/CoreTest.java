package io.github.wbmjunior.polish.core;

import io.github.wbmjunior.polish.core.config.PolishConfig;
import io.github.wbmjunior.polish.core.module.PolishModule;
import io.github.wbmjunior.polish.core.module.MixinGate;
import io.github.wbmjunior.polish.core.module.ModuleState;
import io.github.wbmjunior.polish.core.module.Modules;
import io.github.wbmjunior.polish.core.module.Resolver;
import io.github.wbmjunior.polish.core.util.ChargeMeter;
import io.github.wbmjunior.polish.core.util.DespawnBlink;
import io.github.wbmjunior.polish.core.util.DurabilityAlarm;
import io.github.wbmjunior.polish.core.util.Ease;
import io.github.wbmjunior.polish.core.util.ScreenEnter;
import io.github.wbmjunior.polish.core.util.SlotMoves;
import io.github.wbmjunior.polish.core.util.TooltipFit;
import io.github.wbmjunior.polish.core.util.TooltipPages;
import io.github.wbmjunior.polish.core.util.TextScroll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    private static final PolishModule CHAT = Modules.byId("anim.chat_slide").orElseThrow();

    @Test
    void moduleIdsAreUniqueAndAreasParse() {
        Set<String> seen = new HashSet<>();
        for (PolishModule m : Modules.ALL) {
            assertTrue(seen.add(m.id()), m.id());
            assertNotNull(m.area());
            assertFalse(m.summary().isBlank());
        }
    }

    @Test
    void autoStepsAsideAndLeavesMixinsOut() {
        var r = Resolver.resolve(CHAT, ModuleState.AUTO, Set.of("chatanimation"));
        assertFalse(r.active());
        assertFalse(r.mixinsPresent());
        assertEquals(Optional.of("chatanimation"), r.otherMod());
        assertTrue(r.reason().contains("chatanimation"));
    }

    @Test
    void onOverridesStepAsideWithWarning() {
        var r = Resolver.resolve(CHAT, ModuleState.ON, Set.of("chatanimation"));
        assertTrue(r.active());
        assertTrue(r.mixinsPresent());
        assertTrue(r.reason().contains("conflict"));
    }

    @Test
    void offKeepsMixinsSoItCanComeBackLive() {
        var r = Resolver.resolve(CHAT, ModuleState.OFF, Set.of());
        assertFalse(r.active());
        assertTrue(r.mixinsPresent());
        assertFalse(Resolver.needsRestart(r, ModuleState.ON, Set.of()));
        var stepped = Resolver.resolve(CHAT, ModuleState.AUTO, Set.of("chatanimation"));
        assertTrue(Resolver.needsRestart(stepped, ModuleState.ON, Set.of("chatanimation")));
    }

    @Test
    void mixinGateReadsPackage() {
        assertEquals(Optional.of("info.despawn_blink"),
                MixinGate.moduleOf("io.github.wbmjunior.polish.mixin.info.despawn_blink.ItemEntityRendererMixin"));
        assertEquals(Optional.empty(), MixinGate.moduleOf("io.github.wbmjunior.polish.mixin.Foo"));
        assertTrue(MixinGate.isShared("io.github.wbmjunior.polish.mixin.shared.access.FooAccessor"));
    }

    @Test
    void configRoundTripsAndKeepsUnknownLines() {
        PolishConfig c = PolishConfig.parse("module.anim.chat_slide=off\nmodule.future.thing=on\nsomething=else\n")
                .withState(Modules.byId("fixes.item_gaps").orElseThrow(), ModuleState.ON);
        PolishConfig back = PolishConfig.parse(c.render());
        assertTrue(back.sameAs(c));
        assertEquals(ModuleState.OFF, back.stateOf(CHAT));
        assertTrue(c.render().contains("module.future.thing=on"));
        assertTrue(c.render().contains("something=else"));
        assertEquals(ModuleState.AUTO, back.withState(CHAT, ModuleState.AUTO).stateOf(CHAT));
    }

    @Test
    void damagedSettingsFileIsReportedNotThrown(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        // A broken unicode escape makes java.util.Properties throw IllegalArgumentException, which
        // the mod's loader (run while mixins load) did not catch: the game would not start.
        java.nio.file.Files.writeString(dir.resolve(PolishConfig.FILE_NAME), "module.anim.chat_slide=off\nbad=\\" + "u" + "ZZ\n");
        assertThrows(java.io.IOException.class, () -> PolishConfig.load(dir));
        // The damaged file is set aside, not overwritten by the next save.
        java.nio.file.Path aside = PolishConfig.setAside(dir);
        assertNotNull(aside);
        assertTrue(java.nio.file.Files.exists(aside));
        assertFalse(java.nio.file.Files.exists(dir.resolve(PolishConfig.FILE_NAME)));
        assertTrue(java.nio.file.Files.readString(aside).contains("chat_slide=off"));
    }

    @Test
    void emptySettingsFileMeansDefaults(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        java.nio.file.Files.writeString(dir.resolve(PolishConfig.FILE_NAME), "");
        assertEquals(ModuleState.AUTO, PolishConfig.load(dir).stateOf(CHAT));
    }

    @Test
    void tooltipWidthPicksTheRoomierSide() {
        assertEquals(400 - 12 - 4, TooltipFit.availableWidth(800, 400));
        assertEquals(800 - 112 - 4, TooltipFit.availableWidth(800, 100));
        assertEquals(700 - 16, TooltipFit.availableWidth(800, 700));
        // A tiny screen never wraps narrower than the minimum, nor wider than the screen.
        assertEquals(80, TooltipFit.availableWidth(150, 75));
        assertEquals(42, TooltipFit.availableWidth(50, 25));
        assertTrue(TooltipFit.needsWrap(500, 800, 400));
        assertFalse(TooltipFit.needsWrap(300, 800, 400));
    }

    @Test
    void blinkOnlyInTheLastTwentySeconds() {
        assertEquals(-1, DespawnBlink.remaining(-32768));
        assertEquals(6000, DespawnBlink.remaining(0));
        for (float t = 400.5f; t < 6000; t += 7.3f) assertTrue(DespawnBlink.visible(t));
        assertTrue(DespawnBlink.visible(-1));
    }

    @Test
    void blinkSpeedSaysHowCloseTheEndIs() {
        assertEquals(DespawnBlink.SLOW_PERIOD, DespawnBlink.period(400));
        assertEquals(DespawnBlink.SLOW_PERIOD, DespawnBlink.period(201));
        assertEquals(DespawnBlink.MEDIUM_PERIOD, DespawnBlink.period(200));
        assertEquals(DespawnBlink.MEDIUM_PERIOD, DespawnBlink.period(101));
        assertEquals(DespawnBlink.FAST_PERIOD, DespawnBlink.period(100));
        // count blinks (shown -> hidden) in each stretch, a twentieth of a tick at a time
        int[] blinks = new int[3];
        boolean was = true;
        for (float left = 400; left >= 0; left -= 0.05f) {
            boolean now = DespawnBlink.visible(left);
            if (was && !now) blinks[left > 200 ? 0 : left > 100 ? 1 : 2]++;
            was = now;
        }
        assertEquals(10, blinks[0], "once a second for 10 seconds");
        assertEquals(10, blinks[1], "twice a second for 5 seconds");
        assertEquals(25, blinks[2], "five times a second for 5 seconds");
        // every speed starts on a fresh blink: shown right as it begins
        assertTrue(DespawnBlink.visible(200f) && DespawnBlink.visible(199.9f));
        assertTrue(DespawnBlink.visible(100f) && DespawnBlink.visible(99.9f));
    }

    @Test
    void easingConvergesAtAnyFrameRate() {
        float a = 0, b = 0;
        for (int i = 0; i < 60; i++) a = Ease.approach(a, 100, 1 / 60f, 0.05f, 0.01f);
        for (int i = 0; i < 240; i++) b = Ease.approach(b, 100, 1 / 240f, 0.05f, 0.01f);
        assertEquals(100f, a, 0.01f);
        assertEquals(100f, b, 0.01f);
        float half = Ease.approach(0, 100, 0.05f, 0.05f, 0.01f);
        assertEquals(50f, half, 0.01f);
        assertEquals(1f, Ease.outCubic(2f));
    }

    @Test
    void durabilityThresholds() {
        assertEquals(47, DurabilityAlarm.threshold(1561)); // diamond
        assertEquals(60, DurabilityAlarm.threshold(2031)); // netherite, capped
        assertEquals(5, DurabilityAlarm.threshold(59));    // wood
        assertTrue(DurabilityAlarm.isLow(1561 - 47, 1561));
        assertFalse(DurabilityAlarm.isLow(1561 - 48, 1561));
        assertFalse(DurabilityAlarm.isLow(0, 0));
    }

    @Test
    void chargeMeterStaysUnderVanillasFullMark() {
        assertEquals(0F, ChargeMeter.shown(-1F));
        assertEquals(0.5F, ChargeMeter.shown(0.5F));
        assertTrue(ChargeMeter.shown(1F) < 1F, "a full charge must stay under 1 or vanilla hides the bar");
        assertTrue(ChargeMeter.shown(3F) * 17 >= 16F, "a full charge fills the crosshair bar");
        assertEquals(0.25F, ChargeMeter.cooldown(0.75F), 1e-6);
        assertEquals(0.3F, ChargeMeter.lower(Float.NaN, 0.3F));
        assertEquals(0.2F, ChargeMeter.lower(0.2F, 0.3F));
        assertTrue(Float.isNaN(ChargeMeter.lower(Float.NaN, Float.NaN)));
    }

    @Test
    void tooltipPagesFillAndRepeatTheName() {
        int[] tall = new int[61];
        java.util.Arrays.fill(tall, 10);
        // the name is line 0; 60 lines of 10 below it, 200 of room a page: 20 lines a page
        assertEquals(java.util.List.of(1, 21, 41), TooltipPages.starts(tall, 1, 200));
        // a line taller than the room still gets its own page
        assertEquals(java.util.List.of(1, 2, 3), TooltipPages.starts(new int[]{10, 10, 500, 10}, 1, 100));
        // nothing below the name: one page
        assertEquals(java.util.List.of(1), TooltipPages.starts(new int[]{10}, 1, 100));
        assertEquals(0, TooltipPages.step(0, -1, 3));
        assertEquals(2, TooltipPages.step(2, 1, 3));
        assertEquals(1, TooltipPages.step(0, 1, 3));
        assertEquals(0, TooltipPages.step(5, 0, 0));
        // Turning by itself goes round: after the last page comes the first.
        assertEquals(1, TooltipPages.next(0, 3));
        assertEquals(0, TooltipPages.next(2, 3));
        assertEquals(0, TooltipPages.next(0, 0));
    }

    @Test
    void slotMovesFindWhereItemsWent() {
        Object dirt = new Object(), stone = new Object();
        // shift-click: dirt leaves slot 0 and turns up in slot 2
        var m = SlotMoves.find(new Object[]{dirt, null, null}, new int[]{5, 0, 0},
                new Object[]{null, null, dirt}, new int[]{0, 0, 5});
        assertEquals(java.util.List.of(new SlotMoves.Move(2, 0, false)), m);
        // joining a stack elsewhere
        m = SlotMoves.find(new Object[]{dirt, dirt}, new int[]{5, 10}, new Object[]{null, dirt}, new int[]{0, 15});
        assertEquals(java.util.List.of(new SlotMoves.Move(1, 0, true)), m);
        // number-key swap: two slides
        m = SlotMoves.find(new Object[]{dirt, stone}, new int[]{1, 1}, new Object[]{stone, dirt}, new int[]{1, 1});
        assertEquals(java.util.List.of(new SlotMoves.Move(0, 1, false), new SlotMoves.Move(1, 0, false)), m);
        // one stack split into two slots: both come from the same place
        m = SlotMoves.find(new Object[]{dirt, null, null}, new int[]{64, 0, 0},
                new Object[]{null, dirt, dirt}, new int[]{0, 32, 32});
        assertEquals(java.util.List.of(new SlotMoves.Move(1, 0, false), new SlotMoves.Move(2, 0, false)), m);
        // an item from nowhere (a pickup, or put down with the cursor) does not slide
        assertTrue(SlotMoves.find(new Object[]{null}, new int[]{0}, new Object[]{dirt}, new int[]{1}).isEmpty());
        // nothing moves when nothing changed, or the slot count changed
        assertTrue(SlotMoves.find(new Object[]{dirt}, new int[]{1}, new Object[]{dirt}, new int[]{1}).isEmpty());
        assertTrue(SlotMoves.find(new Object[]{dirt}, new int[]{1}, new Object[0], new int[0]).isEmpty());
        // a different item taking a slot's place is not a move from that slot
        assertTrue(SlotMoves.find(new Object[]{dirt}, new int[]{1}, new Object[]{stone}, new int[]{1}).isEmpty());
    }

    @Test
    void slotMovesLandOnTime() {
        assertEquals(0F, SlotMoves.progress(0F));
        assertEquals(0F, SlotMoves.progress(Float.NaN));
        assertEquals(1F, SlotMoves.progress(SlotMoves.SECONDS), 1e-6);
        assertTrue(SlotMoves.progress(SlotMoves.SECONDS / 2) > 0.5F, "slides ease out");
    }

    @Test
    void screenEnterEasesIntoPlace() {
        assertEquals(ScreenEnter.START_SCALE, ScreenEnter.scale(ScreenEnter.progress(0F)), 1e-6);
        assertEquals(ScreenEnter.START_DROP, ScreenEnter.drop(ScreenEnter.progress(0F)), 1e-6);
        assertEquals(1F, ScreenEnter.scale(ScreenEnter.progress(ScreenEnter.SECONDS)), 1e-6);
        assertEquals(0F, ScreenEnter.drop(ScreenEnter.progress(ScreenEnter.SECONDS)), 1e-6);
        float half = ScreenEnter.progress(ScreenEnter.SECONDS / 2);
        assertTrue(half > 0.5F && half < 1F, "eases out: past halfway at half time, got " + half);
        assertTrue(ScreenEnter.done(ScreenEnter.SECONDS));
    }

    @Test
    void longTitlesScrollBackAndForth() {
        // A line that fits never moves.
        assertEquals(0, TextScroll.offset(100, 120, 3.0, 20), 1e-9);
        // 40 units too wide at 20 a second: rest, slide for 2 s, rest, slide back.
        assertEquals(0, TextScroll.offset(140, 100, 0.5, 20), 1e-9);
        assertEquals(20, TextScroll.offset(140, 100, TextScroll.PAUSE + 1.0, 20), 1e-9);
        assertEquals(40, TextScroll.offset(140, 100, TextScroll.PAUSE + 2.0 + 0.1, 20), 1e-9);
        assertEquals(20, TextScroll.offset(140, 100, 2 * TextScroll.PAUSE + 3.0, 20), 1e-9);
        double cycle = 2 * (TextScroll.PAUSE + 2.0);
        assertEquals(0, TextScroll.offset(140, 100, cycle + 0.1, 20), 1e-9);
        // Never past either end.
        for (double t = 0; t < 20; t += 0.05) {
            double o = TextScroll.offset(140, 100, t, 20);
            assertTrue(o >= 0 && o <= 40, "offset " + o + " at " + t);
        }
        // Fast enough to show the whole line once while it is up, when that is still readable.
        double speed = TextScroll.speed(160, 100, 1f, 4.0);
        assertTrue((160 - 100) / speed <= 4.0 - 2 * TextScroll.PAUSE + 1e-9);
        assertEquals(TextScroll.MIN_SPEED / 4f, TextScroll.speed(101, 100, 4f, 4.0), 1e-6);
        // A long 4x title is capped at a readable pace on screen, and kept up long enough instead.
        assertEquals(TextScroll.MAX_SCREEN_SPEED / 4f, TextScroll.speed(400, 100, 4f, 4.0), 1e-6);
        assertEquals(TextScroll.MAX_TEXT_SPEED, TextScroll.speed(2000, 100, 1f, 3.0), 1e-6);
        assertEquals(2 * TextScroll.PAUSE + 10.0, TextScroll.readSeconds(400, 100, 30), 1e-9);
        assertEquals(0, TextScroll.readSeconds(90, 100, 30), 1e-9);
        // A 4x title on a 480-wide screen has (480 - 16) / 4 = 116 units of room.
        assertEquals(116, TextScroll.room(480, 4f));
    }
}
