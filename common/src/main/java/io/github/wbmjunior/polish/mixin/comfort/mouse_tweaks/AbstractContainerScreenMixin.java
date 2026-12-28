package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/**
 * On 1.21.1 slots are plain slots the screen finds under the mouse, and the screen has no
 * key-release handler of its own, so this adds one.
 */
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MouseTweaks.Hovered {
    @Shadow @Final protected T menu;
    @Shadow @Final protected Set<Slot> quickCraftSlots;
    @Shadow protected boolean isQuickCrafting;
    @Shadow protected @Nullable Slot hoveredSlot;

    @Shadow private @Nullable Slot findSlot(double x, double y) {
        return null;
    }

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    private AbstractContainerScreen<?> polish$self() {
        return (AbstractContainerScreen<?>) (Object) this;
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"))
    private void polish$startDrag(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        MouseTweaks.onPress(polish$self(), menu, findSlot(x, y), button == InputConstants.MOUSE_BUTTON_LEFT, hasShiftDown());
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    private void polish$drag(double x, double y, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        Slot hovered = findSlot(x, y);
        if (MouseTweaks.onDrag(polish$self(), menu, hovered, button == InputConstants.MOUSE_BUTTON_LEFT, hasShiftDown())) {
            cir.setReturnValue(true);
        } else if (button == InputConstants.MOUSE_BUTTON_LEFT && MouseTweaks.onCollectDrag(menu, hovered)) {
            quickCraftSlots.clear();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void polish$endCollect(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (MouseTweaks.endCollect()) {
            quickCraftSlots.clear();
            isQuickCrafting = false;
            setDragging(false); // what the screen's own release would do first
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void polish$dropDown(int key, int scancode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (minecraft != null && minecraft.options.keyDrop.matches(key, scancode)
                && MouseTweaks.onDropKey(polish$hoveredSlot(), true, hasControlDown())) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public boolean keyReleased(int key, int scancode, int modifiers) {
        if (minecraft != null && minecraft.options.keyDrop.matches(key, scancode)) MouseTweaks.onDropKey(null, false, false);
        if (MouseTweaks.takeSpaceRelease(key)) return true;
        return super.keyReleased(key, scancode, modifiers);
    }

    @Inject(method = "removed()V", at = @At("HEAD"))
    private void polish$closed(CallbackInfo ci) {
        MouseTweaks.onDropKey(null, false, false);
        MouseTweaks.endCollect();
        MouseTweaks.spaceRefilled(-1); // a Space still held when the screen closed must not eat a later release
    }

    /**
     * For keys, the scroll wheel and mouse moves. The screen's own hoveredSlot is only brought up
     * to date when it draws, which a mouse move can come before, so look under the mouse now.
     */
    @Override
    public @Nullable Slot polish$hoveredSlot() {
        if (minecraft == null) return hoveredSlot;
        return findSlot(minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth(),
                minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight());
    }
}
