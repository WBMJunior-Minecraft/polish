package io.github.wbmjunior.clarity.core.module;

import java.util.Comparator;
import java.util.Optional;
import java.util.Set;

/**
 * Works out what a module's setting means given the mods that are installed.
 *
 * <p>Two separate answers: whether the module's mixins are applied at all (decided once, while
 * the game loads) and whether the module is active right now (re-read every time, so switches
 * work live). Mixins are left out only when another installed mod does the same job and the
 * player has not forced the module on.
 */
public final class Resolver {
    private Resolver() {}

    /**
     * @param mixinsPresent the module's code is in the game this session
     * @param active        the module is doing its job right now
     * @param otherMod      the installed mod that does the same job, if any
     * @param reason        short plain words for the settings screen and the log
     */
    public record Resolution(ClarityModule module, ModuleState state, boolean mixinsPresent, boolean active,
                             Optional<String> otherMod, String reason) {}

    public static Resolution resolve(ClarityModule m, ModuleState state, Set<String> loadedMods) {
        Optional<String> other = m.stepAsideFor().stream().filter(loadedMods::contains)
                .min(Comparator.naturalOrder());
        boolean mixins = other.isEmpty() || state == ModuleState.ON;
        boolean wanted = switch (state) {
            case ON -> true;
            case OFF -> false;
            case AUTO -> m.defaultOn() && other.isEmpty();
        };
        boolean active = wanted && mixins;
        String reason;
        if (state == ModuleState.OFF) reason = "off, as you set it";
        else if (other.isPresent() && state == ModuleState.AUTO) reason = "off: " + other.get() + " does the same job";
        else if (other.isPresent()) reason = "on, as you set it, though " + other.get() + " does the same job and may conflict";
        else if (state == ModuleState.ON) reason = "on, as you set it";
        else reason = m.defaultOn() ? "on" : "off until you switch it on";
        return new Resolution(m, state, mixins, active, other, reason);
    }

    /**
     * Whether switching to {@code next} needs a restart to take effect: only when the module's
     * mixins were left out at load and the new setting would need them.
     */
    public static boolean needsRestart(Resolution atLoad, ModuleState next, Set<String> loadedMods) {
        Resolution r = resolve(atLoad.module(), next, loadedMods);
        return r.active() && !atLoad.mixinsPresent();
    }
}
