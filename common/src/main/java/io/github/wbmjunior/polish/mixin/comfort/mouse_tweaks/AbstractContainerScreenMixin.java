package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements MouseTweaks.Hovered {
    @Shadow @Final protected T menu;

    @Shadow protected abstract @Nullable SlotWidget getHoveredSlot();

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void polish$startDrag(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hovered = getHoveredSlot();
        MouseTweaks.onPress(hovered == null ? null : hovered.slot());
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void polish$shiftDrag(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        SlotWidget hovered = getHoveredSlot();
        if (MouseTweaks.onDrag((AbstractContainerScreen<?>) (Object) this, menu, hovered == null ? null : hovered.slot(),
                event.isLeftMouse(), event.hasShiftDown())) {
            cir.setReturnValue(true);
        }
    }

    /** For the scroll wheel, which reaches the screen through MouseHandler. */
    @Override
    public @Nullable SlotWidget polish$hoveredSlot() {
        return getHoveredSlot();
    }
}
