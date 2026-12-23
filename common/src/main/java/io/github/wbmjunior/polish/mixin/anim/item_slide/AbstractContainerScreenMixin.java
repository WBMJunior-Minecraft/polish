package io.github.wbmjunior.polish.mixin.anim.item_slide;

import io.github.wbmjunior.polish.compat.GuiGraphicsExtractor;
import io.github.wbmjunior.polish.feature.ItemSlide;
import net.minecraft.client.gui.GuiGraphics;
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

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen {
    @Shadow @Final protected T menu;

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void polish$look(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        ItemSlide.frame((AbstractContainerScreen<?>) (Object) this, menu);
    }

    /**
     * After the slots and before the item on the cursor. The drawing position is already at the screen's
     * corner here, and the moving items go in front of every slot but behind what the cursor holds.
     */
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void polish$drawMoving(GuiGraphics g, int mouseX, int mouseY, float a, CallbackInfo ci) {
        g.pose().pushPose();
        g.pose().translate(0F, 0F, 200F);
        ItemSlide.drawMoving(new GuiGraphicsExtractor(g), this.font, 0, 0);
        g.pose().popPose();
    }
}
