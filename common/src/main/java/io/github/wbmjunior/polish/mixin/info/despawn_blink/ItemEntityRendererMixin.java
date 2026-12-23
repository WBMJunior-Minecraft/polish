package io.github.wbmjunior.polish.mixin.info.despawn_blink;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.wbmjunior.polish.compat.BlinkState;
import io.github.wbmjunior.polish.feature.DespawnBlinker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.1 draws the entity itself, with no render state in between, so the state lives here for one draw. */
@Mixin(ItemEntityRenderer.class)
abstract class ItemEntityRendererMixin {
    @Unique private final BlinkState polish$state = new BlinkState();

    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void polish$blink(ItemEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers,
                              int light, CallbackInfo ci) {
        DespawnBlinker.extract(entity, polish$state, partialTicks);
        if (!DespawnBlinker.shown(polish$state)) ci.cancel();
    }
}
