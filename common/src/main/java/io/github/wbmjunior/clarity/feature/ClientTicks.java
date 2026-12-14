package io.github.wbmjunior.clarity.feature;

import net.minecraft.client.Minecraft;

public final class ClientTicks {
    private ClientTicks() {}

    public static void tick(Minecraft mc) {
        SleepBlockers.tick(mc);
        DurabilityWarning.tick(mc);
    }
}
