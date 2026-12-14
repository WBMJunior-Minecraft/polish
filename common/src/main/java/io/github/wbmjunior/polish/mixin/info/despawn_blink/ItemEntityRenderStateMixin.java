package io.github.wbmjunior.polish.mixin.info.despawn_blink;

import io.github.wbmjunior.polish.feature.DespawnBlinker;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
abstract class ItemEntityRenderStateMixin implements DespawnBlinker.State {
    @Unique private int polish$remaining = -1;

    @Override public int polish$remaining() { return polish$remaining; }

    @Override public void polish$setRemaining(int ticks) { polish$remaining = ticks; }
}
