package io.github.wbmjunior.polish.neoforge;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.client.PolishSettingsScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Polish only does anything on the client. The Config button in the mods list opens its settings. */
@Mod(value = Polish.MOD_ID, dist = Dist.CLIENT)
public final class PolishNeoForge {
    public PolishNeoForge(ModContainer container) {
        Polish.bootstrap();
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new PolishSettingsScreen(parent));
    }
}
