package io.github.wbmjunior.polish.neoforge;

import io.github.wbmjunior.polish.platform.Platform;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.moddiscovery.ModInfo;
import net.neoforged.neoforge.client.ClientHooks;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

/** FML 4 (NeoForge 21.1): the list of loading mods is static on FMLLoader. */
public class NeoForgePlatform implements Platform {
    @Override public String loaderName() { return "NeoForge"; }

    @Override public Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    @Override
    public Set<String> loadedModIds() {
        return FMLLoader.getLoadingModList().getMods().stream()
                .map(ModInfo::getModId).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean alignsItemEdges() {
        for (Method m : ClientHooks.class.getMethods()) if (m.getName().equals("fixItemModelSeams")) return true;
        return false;
    }

    @Override
    public String modName(String modId) {
        return FMLLoader.getLoadingModList().getMods().stream()
                .filter(m -> m.getModId().equals(modId)).map(ModInfo::getDisplayName).findFirst().orElse(modId);
    }
}
