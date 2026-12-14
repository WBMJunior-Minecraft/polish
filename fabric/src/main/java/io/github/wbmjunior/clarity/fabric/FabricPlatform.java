package io.github.wbmjunior.clarity.fabric;

import io.github.wbmjunior.clarity.platform.Platform;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

public class FabricPlatform implements Platform {
    @Override public String loaderName() { return "Fabric"; }

    @Override public Path configDir() { return FabricLoader.getInstance().getConfigDir(); }

    @Override
    public Set<String> loadedModIds() {
        return FabricLoader.getInstance().getAllMods().stream()
                .map(c -> c.getMetadata().getId()).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public String modName(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(ModContainer::getMetadata)
                .map(m -> m.getName()).orElse(modId);
    }
}
