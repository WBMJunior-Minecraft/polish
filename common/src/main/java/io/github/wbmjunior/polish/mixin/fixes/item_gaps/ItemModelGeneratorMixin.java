package io.github.wbmjunior.polish.mixin.fixes.item_gaps;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.wbmjunior.polish.feature.ItemGaps;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Flat item models are a front face, a back face and a thin strip along every edge of the picture.
 * On 1.21.1 the game also draws each texture a hair smaller than its face, the front by more than the
 * strips, so the strips no longer line up with the pixels they border and the world shows through.
 * ItemGaps moves each strip to where its pixels are really drawn.
 */
@Mixin(ItemModelGenerator.class)
abstract class ItemModelGeneratorMixin {
    @WrapOperation(method = "generateBlockModel(Ljava/util/function/Function;Lnet/minecraft/client/renderer/block/model/BlockModel;)Lnet/minecraft/client/renderer/block/model/BlockModel;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;contents()Lnet/minecraft/client/renderer/texture/SpriteContents;"))
    private SpriteContents polish$noteShrink(TextureAtlasSprite sprite, Operation<SpriteContents> original, @Share("shrink") LocalFloatRef shrink) {
        shrink.set(sprite.uvShrinkRatio());
        return original.call(sprite);
    }

    @ModifyExpressionValue(method = "generateBlockModel(Ljava/util/function/Function;Lnet/minecraft/client/renderer/block/model/BlockModel;)Lnet/minecraft/client/renderer/block/model/BlockModel;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/ItemModelGenerator;processFrames(ILjava/lang/String;Lnet/minecraft/client/renderer/texture/SpriteContents;)Ljava/util/List;"))
    private List<BlockElement> polish$closeGaps(List<BlockElement> elements, @Share("shrink") LocalFloatRef shrink) {
        if (ItemGaps.active()) ItemGaps.close(elements, shrink.get());
        return elements;
    }
}
