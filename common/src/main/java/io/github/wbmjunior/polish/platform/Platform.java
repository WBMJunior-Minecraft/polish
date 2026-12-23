package io.github.wbmjunior.polish.platform;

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

    /** Whether the loader already lines up the edges of flat item models itself, as newer NeoForge 21.1 builds do. */
    default boolean alignsItemEdges() {
        return false;
    }

    /** Display name of an installed mod, for the settings screen; the id when unknown. */
    String modName(String modId);
}
