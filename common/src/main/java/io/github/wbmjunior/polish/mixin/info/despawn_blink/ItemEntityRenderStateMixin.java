package io.github.wbmjunior.polish.mixin.info.despawn_blink;

import io.github.wbmjunior.polish.feature.DespawnBlinker;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
abstract class ItemEntityRenderStateMixin implements DespawnBlinker.State {
    @Unique private float polish$remaining = -1;

    @Override public float polish$remaining() { return polish$remaining; }

    @Override public void polish$setRemaining(float ticks) { polish$remaining = ticks; }
}
