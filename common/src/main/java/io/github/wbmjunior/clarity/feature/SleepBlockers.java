package io.github.wbmjunior.clarity.feature;

import io.github.wbmjunior.clarity.Clarity;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * info.sleep_blockers: when the bed says "You may not rest now, there are monsters nearby", the
 * monsters the game counted glow for ten seconds. It searches the same box the game does: 8 blocks
 * across and 5 up or down from the bed.
 */
public final class SleepBlockers {
    public static final String ID = "info.sleep_blockers";
    public static final String NOT_SAFE_KEY = "block.minecraft.bed.not_safe";
    public static final int GLOW_TICKS = 200;

    private static final IntSet glowing = new IntOpenHashSet();
    private static Vec3 bed;
    private static int ticksLeft;

    private SleepBlockers() {}

    /** Called for every action-bar message. */
    public static void onOverlayMessage(Component message) {
        if (!Clarity.on(ID)) return;
        if (!(message.getContents() instanceof TranslatableContents t) || !NOT_SAFE_KEY.equals(t.getKey())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        BlockPos pos = mc.player.blockPosition();
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
                && mc.level.getBlockState(blockHit.getBlockPos()).getBlock() instanceof AbstractBedBlock) {
            pos = blockHit.getBlockPos();
        }
        bed = Vec3.atBottomCenterOf(pos);
        ticksLeft = GLOW_TICKS;
        scan(mc);
    }

    static void tick(Minecraft mc) {
        if (ticksLeft <= 0) return;
        if (!Clarity.on(ID) || mc.level == null) {
            stop();
            return;
        }
        if (--ticksLeft <= 0) {
            stop();
            return;
        }
        scan(mc);
    }

    private static void scan(Minecraft mc) {
        glowing.clear();
        AABB box = new AABB(bed.x - 8, bed.y - 5, bed.z - 8, bed.x + 8, bed.y + 5, bed.z + 8);
        for (Monster m : mc.level.getEntitiesOfClass(Monster.class, box, SleepBlockers::blocksSleep)) glowing.add(m.getId());
    }

    /** Client-side version of Monster.isPreventingPlayerRest: zombified piglins only count when angry. */
    private static boolean blocksSleep(Monster m) {
        return m.isAlive() && (!(m instanceof ZombifiedPiglin) || m.isAggressive());
    }

    private static void stop() {
        ticksLeft = 0;
        glowing.clear();
    }

    public static boolean glows(Entity entity) {
        return ticksLeft > 0 && glowing.contains(entity.getId());
    }

    /** For the client tests. */
    public static int glowingCount() {
        return glowing.size();
    }
}
