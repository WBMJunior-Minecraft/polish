package io.github.wbmjunior.clarity.core.module;

import java.util.Locale;

public enum ModuleState {
    AUTO, ON, OFF;

    public String key() { return name().toLowerCase(Locale.ROOT); }

    public static ModuleState parse(String s) {
        return switch (s.strip().toLowerCase(Locale.ROOT)) {
            case "on", "true", "yes" -> ON;
            case "off", "false", "no" -> OFF;
            default -> AUTO;
        };
    }
}
