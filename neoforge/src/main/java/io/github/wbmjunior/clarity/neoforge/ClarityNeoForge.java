package io.github.wbmjunior.clarity.neoforge;

import io.github.wbmjunior.clarity.Clarity;
import io.github.wbmjunior.clarity.client.ClaritySettingsScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Clarity only does anything on the client. The Config button in the mods list opens its settings. */
@Mod(value = Clarity.MOD_ID, dist = Dist.CLIENT)
public final class ClarityNeoForge {
    public ClarityNeoForge(ModContainer container) {
        Clarity.bootstrap();
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ClaritySettingsScreen(parent));
    }
}
