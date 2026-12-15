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
    void tallTooltipsShrink() {
        assertEquals(1f, TooltipFit.scaleToFit(100, 240, 0.5f));
        float s = TooltipFit.scaleToFit(400, 240, 0.5f);
        assertTrue(s < 1f && 400 * s <= 240 - 8);
        // Never smaller than readable, even if the tooltip then runs off the bottom.
        assertEquals(0.5f, TooltipFit.scaleToFit(2000, 240, 0.5f));
        assertEquals(1f, TooltipFit.minScale(1)); // at GUI scale 1 there is nothing to spare
        assertEquals(0.5f, TooltipFit.minScale(4));
    }

    @Test
    void blinkOnlyInTheLastTwentySeconds() {
        assertEquals(-1, DespawnBlink.remaining(-32768));
        assertEquals(6000, DespawnBlink.remaining(0));
        for (float t = 0; t < 100; t += 0.5f) {
            assertTrue(DespawnBlink.visible(401, t));
            assertTrue(DespawnBlink.visible(-1, t));
        }
        int hidden = 0;
        for (float t = 0; t < 100; t += 0.5f) if (!DespawnBlink.visible(100, t)) hidden++;
        assertTrue(hidden > 40 && hidden < 120, "hidden " + hidden);
        assertTrue(DespawnBlink.period(0) < DespawnBlink.period(400));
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
}
