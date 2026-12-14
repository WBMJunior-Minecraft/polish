package io.github.wbmjunior.clarity.mixin.info.despawn_blink;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.wbmjunior.clarity.feature.DespawnBlinker;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
abstract class ItemEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void clarity$readAge(ItemEntity entity, ItemEntityRenderState state, float partialTicks, CallbackInfo ci) {
        DespawnBlinker.extract(entity, (DespawnBlinker.State) state);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void clarity$blink(ItemEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                               CameraRenderState camera, CallbackInfo ci) {
        if (!DespawnBlinker.shown((DespawnBlinker.State) state, state.ageInTicks)) ci.cancel();
    }
}
