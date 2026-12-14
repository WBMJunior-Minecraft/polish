package io.github.wbmjunior.polish.mixin;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.module.MixinGate;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A module's mixins are applied unless another installed mod already does its job (and the
 * player hasn't forced the module on). Everything else is decided live by {@link Polish#on}.
 */
public class PolishMixinPlugin implements IMixinConfigPlugin {
    @Override public void onLoad(String mixinPackage) { Polish.bootstrap(); }

    @Override public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (MixinGate.isShared(mixinClassName)) return true;
        Optional<String> module = MixinGate.moduleOf(mixinClassName);
        if (module.isEmpty()) {
            Polish.LOG.error("Mixin {} is outside the module package layout and was not applied", mixinClassName);
            return false;
        }
        return Polish.mixinsPresent(module.get());
    }

    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override public List<String> getMixins() { return null; }

    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}

    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
