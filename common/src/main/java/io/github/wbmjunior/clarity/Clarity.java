package io.github.wbmjunior.clarity;

import io.github.wbmjunior.clarity.core.config.ClarityConfig;
import io.github.wbmjunior.clarity.core.module.ClarityModule;
import io.github.wbmjunior.clarity.core.module.ModuleState;
import io.github.wbmjunior.clarity.core.module.Modules;
import io.github.wbmjunior.clarity.core.module.Resolver;
import io.github.wbmjunior.clarity.core.module.Resolver.Resolution;
import io.github.wbmjunior.clarity.platform.Services;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Bootstrap and the live switches. Runs once, from the mixin plugin (or the loader entrypoint if
 * that comes first). Decides which modules' mixins go into the game; after that, every module asks
 * {@link #on} each time it acts, so a change in the settings screen takes effect at once.
 */
public final class Clarity {
    public static final String MOD_ID = "clarity_qol";
    public static final Logger LOG = LoggerFactory.getLogger("Clarity");

    private static volatile Map<String, Resolution> atLoad;
    private static volatile Map<String, Boolean> active = Map.of();
    private static volatile ClarityConfig config;
    private static volatile Set<String> loadedMods;

    private Clarity() {}

    public static synchronized void bootstrap() {
        if (atLoad != null) return;
        loadedMods = Services.PLATFORM.loadedModIds();
        try {
            config = ClarityConfig.load(configDir());
        } catch (IOException e) {
            LOG.error("Could not read {}, using defaults", ClarityConfig.FILE_NAME, e);
            config = ClarityConfig.defaults();
        }
        Map<String, Resolution> r = new LinkedHashMap<>();
        for (ClarityModule m : Modules.ALL) r.put(m.id(), Resolver.resolve(m, config.stateOf(m), loadedMods));
        atLoad = Map.copyOf(r);
        refreshActive();
        long on = active.values().stream().filter(b -> b).count();
        LOG.info("Clarity on {}: {} of {} modules on", Services.PLATFORM.loaderName(), on, Modules.ALL.size());
        for (Resolution res : r.values()) {
            LOG.info("  {} {}: {}", res.active() ? "[on] " : "[off]", res.module().id(), res.reason());
        }
    }

    private static void refreshActive() {
        Map<String, Boolean> next = new LinkedHashMap<>();
        for (ClarityModule m : Modules.ALL) {
            Resolution now = Resolver.resolve(m, config.stateOf(m), loadedMods);
            next.put(m.id(), now.active() && atLoad.get(m.id()).mixinsPresent());
        }
        active = Map.copyOf(next);
    }

    /** Is this module doing its job right now? Cheap; called from render code every frame. */
    public static boolean on(String moduleId) {
        Boolean b = active.get(moduleId);
        return b != null && b;
    }

    /** Whether the module's mixins were applied this session. */
    public static boolean mixinsPresent(String moduleId) {
        bootstrap();
        Resolution r = atLoad.get(moduleId);
        return r != null && r.mixinsPresent();
    }

    public static Resolution atLoad(String moduleId) {
        bootstrap();
        return atLoad.get(moduleId);
    }

    public static ClarityConfig config() {
        bootstrap();
        return config;
    }

    public static Set<String> loadedMods() {
        bootstrap();
        return loadedMods;
    }

    /** Applies new settings now, saves them, and tells modules that care (item models need a reload). */
    public static void apply(ClarityConfig next) {
        bootstrap();
        Map<String, Boolean> before = active;
        config = next;
        refreshActive();
        try {
            next.write(configDir().resolve(ClarityConfig.FILE_NAME));
        } catch (IOException e) {
            LOG.error("Could not save {}", ClarityConfig.FILE_NAME, e);
        }
        for (ClarityModule m : Modules.ALL) {
            if (!before.get(m.id()).equals(active.get(m.id()))) {
                LOG.info("Clarity: {} is now {}", m.id(), on(m.id()) ? "on" : "off");
                ChangeHooks.changed(m.id(), on(m.id()));
            }
        }
    }

    public static ModuleState stateOf(String moduleId) {
        return config().stateOf(Modules.byId(moduleId).orElseThrow());
    }

    /** Where clarity.properties lives. Tests point this at their own folder. */
    public static Path configDir() {
        String dir = System.getProperty("clarity.configDir");
        return dir != null ? Path.of(dir) : Services.PLATFORM.configDir();
    }
}
