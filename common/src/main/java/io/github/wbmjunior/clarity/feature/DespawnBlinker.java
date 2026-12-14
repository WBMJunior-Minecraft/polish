package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.core.util.DespawnBlink;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * info.despawn_blink: a dropped item blinks during its last 20 seconds, faster as the end nears.
 *
 * <p>The client counts an item's age from when it first saw it, which is too young for an item
 * that was lying there before the player arrived. In singleplayer the true age is read from the
 * built-in server now and then; on a server the client's own count is the best there is.
 */
public final class DespawnBlinker {
    public static final String ID = "info.despawn_blink";
    private static final int RECHECK_TICKS = 100;
    private static final Map<ItemEntity, int[]> correction = new WeakHashMap<>();

    /** Added to ItemEntityRenderState by a mixin. */
    public interface State {
        int clarity$remaining();

        void clarity$setRemaining(int ticks);
    }

    private DespawnBlinker() {}

    public static void extract(ItemEntity item, State state) {
        if (!Clarity.on(ID)) {
            state.clarity$setRemaining(-1);
            return;
        }
        int age = item.getAge();
        if (age == -32768) {
            state.clarity$setRemaining(-1);
            return;
        }
        state.clarity$setRemaining(DespawnBlink.remaining(age + offset(item, age)));
    }

    /** False while the item should be hidden for a blink. */
    public static boolean shown(State state, float ageInTicks) {
        int remaining = state.clarity$remaining();
        return remaining < 0 || DespawnBlink.visible(remaining, ageInTicks);
    }

    /** For the client tests: ticks left as Clarity sees them, or -1. */
    public static int remainingFor(ItemEntity item) {
        int age = item.getAge();
        return age == -32768 ? -1 : DespawnBlink.remaining(age + offset(item, age));
    }

    private static int offset(ItemEntity item, int clientAge) {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || mc.level == null) return 0;
        int[] c = correction.get(item);
        if (c != null && item.tickCount - c[1] < RECHECK_TICKS) return c[0];
        int off = 0;
        try {
            ServerLevel level = server.getLevel(mc.level.dimension());
            Entity e = level == null ? null : level.getEntity(item.getId());
            if (e instanceof ItemEntity serverItem && serverItem.getAge() != -32768) off = serverItem.getAge() - clientAge;
        } catch (RuntimeException ignored) {
            // The server thread changed its entity list mid-read; try again next time.
            return c == null ? 0 : c[0];
        }
        correction.put(item, new int[] {off, item.tickCount});
        return off;
    }
}
