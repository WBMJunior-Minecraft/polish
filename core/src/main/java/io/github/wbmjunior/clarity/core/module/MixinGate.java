package io.github.wbmjunior.clarity.core.module;

import java.util.Optional;

/**
 * Maps a mixin class to its module by package: {@code ...clarity.mixin.info.despawn_blink.XMixin}
 * belongs to {@code info.despawn_blink}. Mixins under {@code ...clarity.mixin.shared} belong to no
 * module and are always applied.
 */
public final class MixinGate {
    public static final String MIXIN_ROOT = "io.github.wbmjunior.clarity.mixin.";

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
