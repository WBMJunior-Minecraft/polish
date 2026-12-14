package io.github.wbmjunior.clarity.mixin.fixes.item_gaps;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.math.Quadrant;
import io.github.wbmjunior.clarity.feature.ItemGaps;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Flat item models are a front face, a back face and a thin strip along the edge of every run of
 * pixels. Where two strips meet at a corner they only touch along a line, and the GPU can leave a
 * one-pixel crack there. Each strip is lengthened a hair so the strips overlap instead.
 *
 * <p>NeoForge adds a face-data argument to this call, so there the vanilla call is missing and this
 * hook finds nothing (require = 0); NeoForgeItemModelGeneratorMixin does the same job there.
 */
@Mixin(ItemModelGenerator.class)
abstract class ItemModelGeneratorMixin {
    @WrapOperation(method = "bakeSideFaces", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/cuboid/FaceBakery;bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker$Interner;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace$UVs;Lcom/mojang/math/Quadrant;Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;)Lnet/minecraft/client/resources/model/geometry/BakedQuad;"))
    private static BakedQuad clarity$closeGaps(ModelBaker.Interner interner, Vector3fc from, Vector3fc to, CuboidFace.UVs uvs,
                                               Quadrant rotation, BakedQuad.MaterialInfo material, Direction facing,
                                               ModelState state, CuboidRotation elementRotation, Operation<BakedQuad> original) {
        if (!ItemGaps.active()) return original.call(interner, from, to, uvs, rotation, material, facing, state, elementRotation);
        Vector3fc[] grown = ItemGaps.lengthen(from, to);
        return original.call(interner, grown[0], grown[1], uvs, rotation, material, facing, state, elementRotation);
    }
}
