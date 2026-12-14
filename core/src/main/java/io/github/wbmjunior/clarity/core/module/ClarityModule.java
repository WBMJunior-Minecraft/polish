package io.github.wbmjunior.clarity.core.module;

import java.util.Set;

/**
 * One feature with its own switch.
 *
 * @param id           "area.name"; also the package of its mixins (mixin.area.name)
 * @param defaultOn    what Auto means when no other mod does the job
 * @param stepAsideFor mod ids of mods that already do this job; when one is installed, Auto means
 *                     off and the module's mixins are left out entirely
 * @param summary      one plain sentence for the settings screen (the language file can replace it)
 */
public record ClarityModule(String id, boolean defaultOn, Set<String> stepAsideFor, String summary) {
    public ClarityModule {
        if (id.indexOf('.') <= 0) throw new IllegalArgumentException("Module id needs an area: " + id);
        stepAsideFor = Set.copyOf(stepAsideFor);
    }

    public Area area() {
        return Area.ofKey(id.substring(0, id.indexOf('.')));
    }
}
