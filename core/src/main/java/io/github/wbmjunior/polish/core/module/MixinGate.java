package io.github.wbmjunior.polish.core.module;

import java.util.Optional;

/**
 * Maps a mixin class to its module by package: {@code ...polish.mixin.info.despawn_blink.XMixin}
 * belongs to {@code info.despawn_blink}. Mixins under {@code ...polish.mixin.shared} belong to no
 * module and are always applied.
 */
public final class MixinGate {
    public static final String MIXIN_ROOT = "io.github.wbmjunior.polish.mixin.";

    private MixinGate() {}

    public static Optional<String> moduleOf(String mixinClassName) {
        if (!mixinClassName.startsWith(MIXIN_ROOT)) return Optional.empty();
        String[] parts = mixinClassName.substring(MIXIN_ROOT.length()).split("\\.");
        if (parts.length < 3) return Optional.empty();
        return Optional.of(parts[0] + "." + parts[1]);
    }

    public static boolean isShared(String mixinClassName) {
        return mixinClassName.startsWith(MIXIN_ROOT + "shared.");
    }
}
