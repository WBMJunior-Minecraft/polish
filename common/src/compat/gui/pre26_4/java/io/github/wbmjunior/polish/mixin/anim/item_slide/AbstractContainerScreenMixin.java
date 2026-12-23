package io.github.wbmjunior.polish.mixin.anim.item_slide;

import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** extractContents, not extractRenderState: screens with a recipe book skip the latter. */
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {
    @Shadow @Final protected T menu;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void polish$look(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ItemSlide.frame((AbstractContainerScreen<?>) (Object) this, menu);
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void polish$drawMoving(GuiGraphicsExtractor g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ItemSlide.drawMoving(g, this.font, leftPos, topPos);
    }
}
