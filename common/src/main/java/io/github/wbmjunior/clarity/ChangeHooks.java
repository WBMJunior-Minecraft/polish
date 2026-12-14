package io.github.wbmjunior.clarity;

import net.minecraft.client.Minecraft;

/** What has to happen when a module is switched while the game runs. */
final class ChangeHooks {
    private ChangeHooks() {}

    static void changed(String moduleId, boolean nowOn) {
        if (moduleId.equals("fixes.item_gaps")) {
            // Item models are built when resources load, so rebuilding them applies the change.
            Minecraft mc = Minecraft.getInstance();
            if (mc != null) mc.reloadResourcePacks();
        }
    }
}
