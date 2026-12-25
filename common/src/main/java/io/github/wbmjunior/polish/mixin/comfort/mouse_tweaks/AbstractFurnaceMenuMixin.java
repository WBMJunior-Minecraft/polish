package io.github.wbmjunior.polish.mixin.comfort.mouse_tweaks;

import io.github.wbmjunior.polish.feature.MouseTweaks;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** What Shift-click asks before it puts something in a furnace, smoker or blast furnace. */
@Mixin(AbstractFurnaceMenu.class)
abstract class AbstractFurnaceMenuMixin implements MouseTweaks.FurnaceRules {
    @Shadow protected abstract boolean canSmelt(ItemStack stack);

    @Shadow protected abstract boolean isFuel(ItemStack stack);

    @Override
    public boolean polish$canSmelt(ItemStack stack) {
        return canSmelt(stack);
    }

    @Override
    public boolean polish$isFuel(ItemStack stack) {
        return isFuel(stack);
    }
}
