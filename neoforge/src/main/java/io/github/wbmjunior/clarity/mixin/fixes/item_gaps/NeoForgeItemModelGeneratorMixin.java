package io.github.wbmjunior.clarity.mixin.fixes.item_gaps;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.math.Quadrant;
import io.github.wbmjunior.clarity.feature.ItemGaps;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The NeoForge half of ItemModelGeneratorMixin: NeoForge passes face data to the same call. */
@Mixin(ItemModelGenerator.class)
abstract class NeoForgeItemModelGeneratorMixin {
    @WrapOperation(method = "bakeSideFaces(Lnet/minecraft/client/resources/model/geometry/QuadCollection$Builder;Lnet/minecraft/client/resources/model/ModelBaker$Interner;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;ILnet/neoforged/neoforge/client/model/ExtraFaceData;)V",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/cuboid/FaceBakery;bakeQuad(Lnet/minecraft/client/resources/model/ModelBaker$Interner;Lorg/joml/Vector3fc;Lorg/joml/Vector3fc;Lnet/minecraft/client/resources/model/cuboid/CuboidFace$UVs;Lcom/mojang/math/Quadrant;Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;Lnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/block/dispatch/ModelState;Lnet/minecraft/client/resources/model/cuboid/CuboidRotation;Lnet/neoforged/neoforge/client/model/ExtraFaceData;)Lnet/minecraft/client/resources/model/geometry/BakedQuad;"))
    private static BakedQuad clarity$closeGapsNeoForge(ModelBaker.Interner interner, Vector3fc from, Vector3fc to, CuboidFace.UVs uvs,
                                                       Quadrant rotation, BakedQuad.MaterialInfo material, Direction facing,
                                                       ModelState state, CuboidRotation elementRotation, ExtraFaceData data,
                                                       Operation<BakedQuad> original) {
        if (!ItemGaps.active()) return original.call(interner, from, to, uvs, rotation, material, facing, state, elementRotation, data);
        Vector3fc[] grown = ItemGaps.lengthen(from, to);
        return original.call(interner, grown[0], grown[1], uvs, rotation, material, facing, state, elementRotation, data);
    }
}
