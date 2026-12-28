package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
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
 * 26.1 to 26.3: slots are plain slots the screen finds under the mouse, and the screen has no
 * key-release handler of its own, so this adds one.
 */
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MouseTweaks.Hovered {
    @Shadow @Final protected T menu;
    @Shadow @Final protected Set<Slot> quickCraftSlots;
    @Shadow protected boolean isQuickCrafting;
    @Shadow protected @Nullable Slot hoveredSlot;

    @Shadow protected abstract @Nullable Slot getHoveredSlot(double x, double y);

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    private AbstractContainerScreen<?> polish$self() {
        return (AbstractContainerScreen<?>) (Object) this;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void polish$startDrag(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        MouseTweaks.onPress(polish$self(), menu, getHoveredSlot(event.x(), event.y()), (event.button() == InputConstants.MOUSE_BUTTON_LEFT), event.hasShiftDown());
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void polish$drag(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        Slot hovered = getHoveredSlot(event.x(), event.y());
        if (MouseTweaks.onDrag(polish$self(), menu, hovered, (event.button() == InputConstants.MOUSE_BUTTON_LEFT), event.hasShiftDown())) {
            cir.setReturnValue(true);
        } else if ((event.button() == InputConstants.MOUSE_BUTTON_LEFT) && MouseTweaks.onCollectDrag(menu, hovered)) {
            quickCraftSlots.clear();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void polish$endCollect(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (MouseTweaks.endCollect()) {
            quickCraftSlots.clear();
            isQuickCrafting = false;
            setDragging(false); // what the screen's own release would do first
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void polish$dropDown(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (minecraft != null && minecraft.options.keyDrop.matches(event)
                && MouseTweaks.onDropKey(polish$hoveredSlot(), true, event.hasControlDown())) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (minecraft != null && minecraft.options.keyDrop.matches(event)) MouseTweaks.onDropKey(null, false, false);
        if (MouseTweaks.takeSpaceRelease(event.key())) return true;
        return super.keyReleased(event);
    }

    @Inject(method = "removed", at = @At("HEAD"))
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
        return getHoveredSlot(minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()),
                minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()));
    }
}
