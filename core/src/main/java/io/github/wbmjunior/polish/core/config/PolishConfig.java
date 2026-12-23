package io.github.wbmjunior.polish.core.config;

import io.github.wbmjunior.polish.core.module.PolishModule;
import io.github.wbmjunior.polish.core.module.ModuleState;
import io.github.wbmjunior.polish.core.module.Modules;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * polish.properties: one {@code module.<id>=auto|on|off} line per module. Unknown lines are kept,
 * so a newer file read by an older build loses nothing when saved.
 */
public final class PolishConfig {
    public static final String FILE_NAME = "polish.properties";

    private final Map<String, ModuleState> states;
    private final Map<String, String> other;

    private PolishConfig(Map<String, ModuleState> states, Map<String, String> other) {
        this.states = Map.copyOf(states);
        this.other = Map.copyOf(other);
    }

    public static PolishConfig defaults() {
        return new PolishConfig(Map.of(), Map.of());
    }

    public static PolishConfig load(Path dir) throws IOException {
        Path file = dir.resolve(FILE_NAME);
        if (!Files.exists(file)) return defaults();
        try {
            return parse(Files.newBufferedReader(file, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            // java.util.Properties throws this for a broken unicode escape: report it like any other unreadable file.
            throw new IOException(FILE_NAME + " is damaged: " + e.getMessage(), e);
        }
    }

    /**
     * Moves a settings file that could not be read to polish.properties.bad (replacing an older
     * one), so the next save starts clean without destroying what was there. Returns where it
     * went, or null when there was nothing to move or the move failed.
     */
    public static Path setAside(Path dir) {
        Path file = dir.resolve(FILE_NAME);
        if (!Files.exists(file)) return null;
        Path aside = dir.resolve(FILE_NAME + ".bad");
        try {
            return Files.move(file, aside, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return null;
        }
    }

    public static PolishConfig parse(String text) {
        try {
            return parse(new StringReader(text));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static PolishConfig parse(Reader reader) throws IOException {
        Properties p = new Properties();
        try (reader) { p.load(reader); }
        Map<String, ModuleState> states = new LinkedHashMap<>();
        Map<String, String> other = new LinkedHashMap<>();
        for (String key : p.stringPropertyNames()) {
            String value = p.getProperty(key);
            if (key.startsWith("module.")) {
                ModuleState state = ModuleState.parse(value);
                if (state != ModuleState.AUTO) states.put(key.substring("module.".length()), state);
            }
            else other.put(key, value);
        }
        return new PolishConfig(states, other);
    }

    public ModuleState stateOf(PolishModule m) {
        return states.getOrDefault(m.id(), ModuleState.AUTO);
    }

    public PolishConfig withState(PolishModule m, ModuleState s) {
        Map<String, ModuleState> next = new LinkedHashMap<>(states);
        if (s == ModuleState.AUTO) next.remove(m.id());
        else next.put(m.id(), s);
        return new PolishConfig(next, other);
    }

    public PolishConfig withDefaults() {
        return new PolishConfig(Map.of(), other);
    }

    public boolean sameAs(PolishConfig o) {
        return states.equals(o.states) && other.equals(o.other);
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Polish settings. Each module is auto, on or off.\n");
        sb.append("# auto: on, unless another installed mod already does the same job.\n");
        for (PolishModule m : Modules.ALL) {
            sb.append("module.").append(m.id()).append('=').append(stateOf(m).key()).append('\n');
        }
        states.keySet().stream().filter(id -> Modules.byId(id).isEmpty()).sorted()
                .forEach(id -> sb.append("module.").append(id).append('=').append(states.get(id).key()).append('\n'));
        other.keySet().stream().sorted().forEach(k -> sb.append(k).append('=').append(other.get(k)).append('\n'));
        return sb.toString();
    }

    public void write(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(tmp, render(), StandardCharsets.UTF_8);
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
