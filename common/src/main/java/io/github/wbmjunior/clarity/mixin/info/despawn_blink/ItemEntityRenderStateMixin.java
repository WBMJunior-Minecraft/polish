package io.github.wbmjunior.clarity.mixin.info.despawn_blink;

import io.github.wbmjunior.clarity.feature.DespawnBlinker;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
abstract class ItemEntityRenderStateMixin implements DespawnBlinker.State {
    @Unique private int clarity$remaining = -1;

    @Override public int clarity$remaining() { return clarity$remaining; }

    @Override public void clarity$setRemaining(int ticks) { clarity$remaining = ticks; }
}
