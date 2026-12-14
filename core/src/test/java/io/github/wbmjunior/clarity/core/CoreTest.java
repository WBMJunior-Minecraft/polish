package io.github.wbmjunior.clarity.core;

import io.github.wbmjunior.clarity.core.config.ClarityConfig;
import io.github.wbmjunior.clarity.core.module.ClarityModule;
import io.github.wbmjunior.clarity.core.module.MixinGate;
import io.github.wbmjunior.clarity.core.module.ModuleState;
import io.github.wbmjunior.clarity.core.module.Modules;
import io.github.wbmjunior.clarity.core.module.Resolver;
import io.github.wbmjunior.clarity.core.util.DespawnBlink;
import io.github.wbmjunior.clarity.core.util.DurabilityAlarm;
import io.github.wbmjunior.clarity.core.util.Ease;
import io.github.wbmjunior.clarity.core.util.TooltipFit;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    private static final ClarityModule CHAT = Modules.byId("anim.chat_slide").orElseThrow();

    @Test
    void moduleIdsAreUniqueAndAreasParse() {
        Set<String> seen = new HashSet<>();
        for (ClarityModule m : Modules.ALL) {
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
                MixinGate.moduleOf("io.github.wbmjunior.clarity.mixin.info.despawn_blink.ItemEntityRendererMixin"));
        assertEquals(Optional.empty(), MixinGate.moduleOf("io.github.wbmjunior.clarity.mixin.Foo"));
        assertTrue(MixinGate.isShared("io.github.wbmjunior.clarity.mixin.shared.access.FooAccessor"));
    }

    @Test
    void configRoundTripsAndKeepsUnknownLines() {
        ClarityConfig c = ClarityConfig.parse("module.anim.chat_slide=off\nmodule.future.thing=on\nsomething=else\n")
                .withState(Modules.byId("fixes.item_gaps").orElseThrow(), ModuleState.ON);
        ClarityConfig back = ClarityConfig.parse(c.render());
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
}
