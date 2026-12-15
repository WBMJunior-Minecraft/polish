package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.util.DespawnBlink;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * info.despawn_blink: a dropped item blinks during its last 20 seconds: slowly, then faster, then
 * fast, so the speed says how close it is to vanishing.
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
        float polish$remaining();

        void polish$setRemaining(float ticks);
    }

    private DespawnBlinker() {}

    public static void extract(ItemEntity item, State state, float partialTicks) {
        if (!Polish.on(ID)) {
            state.polish$setRemaining(-1);
            return;
        }
        int age = item.getAge();
        if (age == -32768) {
            state.polish$setRemaining(-1);
            return;
        }
        state.polish$setRemaining(Math.max(0f, DespawnBlink.remaining(age + offset(item, age)) - partialTicks));
    }

    /** False while the item should be hidden for a blink. */
    public static boolean shown(State state) {
        return DespawnBlink.visible(state.polish$remaining());
    }

    /** For the client tests: ticks left as Polish sees them, or -1. */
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
