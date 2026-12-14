package io.github.wbmjunior.clarity.neoforge;

import io.github.wbmjunior.clarity.platform.Platform;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.moddiscovery.ModInfo;

import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

/** FML 13 (NeoForge 26.4): loader state hangs off the FMLLoader.getCurrent() instance. */
public class NeoForgePlatform implements Platform {
    @Override public String loaderName() { return "NeoForge"; }

    @Override public Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    @Override
    public Set<String> loadedModIds() {
        return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
                .map(ModInfo::getModId).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public String modName(String modId) {
        return FMLLoader.getCurrent().getLoadingModList().getMods().stream()
                .filter(m -> m.getModId().equals(modId)).map(ModInfo::getDisplayName).findFirst().orElse(modId);
    }
}
