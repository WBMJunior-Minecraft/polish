package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.components.inventory.SlotWidget;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MouseTweaks.Hovered {
    @Shadow @Final protected T menu;
    @Shadow @Final protected Set<SlotWidget> quickCraftSlots;

    @Shadow protected abstract @Nullable SlotWidget getHoveredSlot();

    @Shadow private void setQuickCrafting(boolean isQuickCrafting) {}

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    private AbstractContainerScreen<?> polish$self() {
        return (AbstractContainerScreen<?>) (Object) this;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void polish$startDrag(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hovered = getHoveredSlot();
        MouseTweaks.onPress(polish$self(), menu, hovered == null ? null : hovered.slot(), event.isLeftMouse(), event.hasShiftDown());
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void polish$drag(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hovered = getHoveredSlot();
        if (MouseTweaks.onDrag(polish$self(), menu, hovered == null ? null : hovered.slot(),
                event.isLeftMouse(), event.hasShiftDown())) {
            cir.setReturnValue(true);
        } else if (event.isLeftMouse() && MouseTweaks.onCollectDrag(menu, hovered == null ? null : hovered.slot())) {
            quickCraftSlots.clear();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void polish$endCollect(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (MouseTweaks.endCollect()) {
            quickCraftSlots.clear();
            setQuickCrafting(false);
            setDragging(false); // what the screen's own release would do first
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void polish$dropDown(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (minecraft != null && minecraft.options.keyDrop.matches(event)) {
            SlotWidget hovered = getHoveredSlot();
            if (MouseTweaks.onDropKey(hovered == null ? null : hovered.slot(), true, event.hasControlDown())) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "keyReleased", at = @At("HEAD"), cancellable = true)
    private void polish$dropUp(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (minecraft != null && minecraft.options.keyDrop.matches(event)) MouseTweaks.onDropKey(null, false, false);
        // A Space that refilled a trade ends there: let go, it would otherwise click the focused slot.
        if (MouseTweaks.takeSpaceRelease(event.key())) cir.setReturnValue(true);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void polish$closed(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        MouseTweaks.onDropKey(null, false, false);
        MouseTweaks.endCollect();
        MouseTweaks.spaceRefilled(-1); // a Space still held when the screen closed must not eat a later release
    }

    /** For the scroll wheel and mouse moves, which reach the screen through MouseHandler. */
    @Override
    public @Nullable Slot polish$hoveredSlot() {
        SlotWidget widget = getHoveredSlot();
        return widget == null ? null : widget.slot();
    }
}
