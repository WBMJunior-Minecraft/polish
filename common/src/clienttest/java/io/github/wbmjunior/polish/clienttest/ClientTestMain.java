package io.github.wbmjunior.polish.clienttest;

import net.minecraft.client.Minecraft;

/** Starts the checks in a client launched with -Dpolish.clienttest=true, and quits the game after them. */
public final class ClientTestMain {
    private static final boolean ON = Boolean.getBoolean("polish.clienttest");

    private ClientTestMain() {}

    public static void tick(Minecraft mc) {
        if (ON) ClientGameTestContext.tick(mc, context -> {
            try {
                new PolishClientTests().runTest(context);
            } catch (Throwable t) {
                PolishClientTests.LOG.error("Polish client checks: failed", t);
            } finally {
                mc.execute(mc::stop);
            }
        });
    }

    public static boolean held(int key) {
        return ON && ClientGameTestContext.HELD.contains(key);
    }
}
