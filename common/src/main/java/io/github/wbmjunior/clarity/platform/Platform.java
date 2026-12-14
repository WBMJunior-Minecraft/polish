package io.github.wbmjunior.clarity.platform;

import java.nio.file.Path;
import java.util.Set;

/**
 * What common code needs from the loader, found with {@link java.util.ServiceLoader}. Every method
 * must work while mixins are being set up, before Minecraft's own classes load.
 */
public interface Platform {
    String loaderName();

    Path configDir();

    /** Ids of every mod that will load this session. */
    Set<String> loadedModIds();

    /** Display name of an installed mod, for the settings screen; the id when unknown. */
    String modName(String modId);
}
