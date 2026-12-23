package io.github.wbmjunior.polish.client;

import io.github.wbmjunior.polish.Polish;
import io.github.wbmjunior.polish.core.module.Area;
import io.github.wbmjunior.polish.core.module.PolishModule;
import io.github.wbmjunior.polish.core.module.ModuleState;
import io.github.wbmjunior.polish.core.module.Modules;
import io.github.wbmjunior.polish.core.module.Resolver;
import io.github.wbmjunior.polish.core.module.Resolver.Resolution;
import io.github.wbmjunior.polish.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Polish's settings: one row per module, grouped by area. A change applies the moment it is made
 * (and is saved), so the player sees it straight away. The only exception is a module whose mixins
 * were left out at launch because another mod does its job: switching that one on needs a restart.
 */
public final class PolishSettingsScreen extends OptionsSubScreen {
    private final Map<String, CycleButton<ModuleState>> buttons = new LinkedHashMap<>();
    private final Map<CycleButton<?>, Integer> rowOf = new HashMap<>();
    private StringWidget note;

    public PolishSettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options,
                Component.translatableWithFallback("polish.settings.title", "Polish settings"));
    }

    @Override
    protected void addTitle() {
        LinearLayout header = LinearLayout.vertical().spacing(4);
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        note = header.addChild(new StringWidget(noteText(), this.font));
        this.layout.setHeaderHeight(46);
        this.layout.addToHeader(header);
    }

    @Override
    protected void addOptions() {
        buttons.clear();
        rowOf.clear();
        int row = 0;
        for (Area area : Area.values()) {
            List<PolishModule> modules = Modules.ALL.stream().filter(m -> m.area() == area).toList();
            if (modules.isEmpty()) continue;
            this.list.addSmall(new StringWidget(310, 20, Component.translatableWithFallback("polish.area." + area.key(), area.title()), this.font), null);
            row++;
            for (PolishModule m : modules) {
                CycleButton<ModuleState> button = CycleButton.<ModuleState>builder(s -> stateText(m, s))
                        .withValues(ModuleState.AUTO, ModuleState.ON, ModuleState.OFF)
                        .withInitialValue(Polish.config().stateOf(m))
                        .withTooltip(s -> Tooltip.create(rowHelp(m)))
                        .create(moduleName(m), (b, s) -> set(m, s));
                button.setWidth(310); // a full-width row; the list has none for a plain button
                this.list.addSmall(button, null);
                buttons.put(m.id(), button);
                rowOf.put(button, row++);
            }
        }
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = LinearLayout.horizontal().spacing(8);
        footer.addChild(Button.builder(Component.translatableWithFallback("polish.settings.reset", "Reset to defaults"), b -> {
                    Polish.apply(Polish.config().withDefaults());
                    for (PolishModule m : Modules.ALL) buttons.get(m.id()).setValue(Polish.config().stateOf(m));
                    refresh();
                })
                .tooltip(Tooltip.create(Component.translatableWithFallback("polish.settings.reset.help",
                        "Every module back to Auto.")))
                .width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(150).build());
        this.layout.addToFooter(footer);
    }

    private void set(PolishModule m, ModuleState s) {
        Polish.apply(Polish.config().withState(m, s));
        refresh();
    }

    private void refresh() {
        for (CycleButton<ModuleState> b : buttons.values()) b.setValue(b.getValue());
        if (note != null) {
            note.setMessage(noteText());
            repositionElements();
        }
    }

    private static Resolution now(PolishModule m) {
        return Resolver.resolve(m, Polish.config().stateOf(m), Polish.loadedMods());
    }

    private static boolean needsRestart(PolishModule m) {
        return Resolver.needsRestart(Polish.atLoad(m.id()), Polish.config().stateOf(m), Polish.loadedMods());
    }

    private Component noteText() {
        boolean restart = Modules.ALL.stream().anyMatch(PolishSettingsScreen::needsRestart);
        return restart
                ? Component.translatableWithFallback("polish.settings.restart", "Restart Minecraft to switch on what you chose")
                        .withStyle(ChatFormatting.YELLOW)
                : Component.translatableWithFallback("polish.settings.hint",
                        "Changes apply right away. Hover over a row to see what it does").withStyle(ChatFormatting.GRAY);
    }

    static Component moduleName(PolishModule m) {
        return Component.translatableWithFallback("polish.module." + m.id(), titleFromId(m.id()));
    }

    static String titleFromId(String id) {
        String name = id.substring(id.indexOf('.') + 1).replace('_', ' ');
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

    private Component stateText(PolishModule m, ModuleState s) {
        Resolution r = now(m);
        MutableComponent text = switch (s) {
            case AUTO -> Component.translatableWithFallback("polish.state.auto", "Auto");
            case ON -> Component.translatableWithFallback("polish.state.on", "On");
            case OFF -> Component.translatableWithFallback("polish.state.off", "Off");
        };
        if (s == ModuleState.AUTO) {
            return text.append(Component.literal(r.active() ? " (on)" : " (off)").withStyle(ChatFormatting.GRAY));
        }
        if (s == ModuleState.ON && needsRestart(m)) {
            return text.append(Component.literal(" (after restart)").withStyle(ChatFormatting.YELLOW));
        }
        if (s == ModuleState.ON && r.otherMod().isPresent()) {
            return text.append(Component.literal(" (may conflict)").withStyle(ChatFormatting.RED));
        }
        return text;
    }

    private Component rowHelp(PolishModule m) {
        MutableComponent help = Component.translatableWithFallback("polish.module." + m.id() + ".help", m.summary())
                .append("\n\n");
        Resolution r = now(m);
        String reason = r.reason();
        for (String id : m.stepAsideFor()) {
            if (reason.contains(id)) reason = reason.replace(id, Services.PLATFORM.modName(id));
        }
        help.append(Component.literal(capitalise(reason) + ".").withStyle(ChatFormatting.GRAY));
        if (needsRestart(m)) {
            help.append("\n").append(Component.translatableWithFallback("polish.settings.restart_on",
                    "Switches on after a restart.").withStyle(ChatFormatting.YELLOW));
        }
        return help;
    }

    private static String capitalise(String s) {
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }

    // ---- For the client tests ----------------------------------------------------------------

    public CycleButton<ModuleState> buttonForTest(String moduleId) {
        return buttons.get(moduleId);
    }

    public Component noteForTest() {
        return note.getMessage();
    }

    public void showForTest(CycleButton<?> button) {
        this.list.setScrollAmount(rowOf.get(button) * 25 - this.list.getHeight() / 2.0); // rows are 25 tall
    }
}
