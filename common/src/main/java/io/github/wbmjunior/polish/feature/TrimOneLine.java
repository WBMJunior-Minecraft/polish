package io.github.wbmjunior.polish.feature;

import io.github.wbmjunior.polish.Polish;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

import java.util.function.Consumer;

/**
 * fixes.trim_one_line: vanilla spends three tooltip lines on a trim ("Upgrade:", the pattern, the
 * material). This writes one: the pattern in the material's colour, then the material in brackets.
 */
public final class TrimOneLine {
    public static final String ID = "fixes.trim_one_line";

    private TrimOneLine() {}

    /** Returns true when it wrote the line, so vanilla's three lines are skipped. */
    public static boolean write(Holder<TrimMaterial> material, Holder<TrimPattern> pattern, Consumer<Component> out) {
        if (!Polish.on(ID)) return false;
        out.accept(line(material, pattern));
        return true;
    }

    public static Component line(Holder<TrimMaterial> material, Holder<TrimPattern> pattern) {
        return Component.empty()
                .append(pattern.value().copyWithStyle(material))
                .append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                .append(material.value().description())
                .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
    }
}
