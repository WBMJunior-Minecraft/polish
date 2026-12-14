package io.github.wbmjunior.clarity.core.config;

import io.github.wbmjunior.clarity.core.module.ClarityModule;
import io.github.wbmjunior.clarity.core.module.ModuleState;
import io.github.wbmjunior.clarity.core.module.Modules;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * clarity.properties: one {@code module.<id>=auto|on|off} line per module. Unknown lines are kept,
 * so a newer file read by an older build loses nothing when saved.
 */
public final class ClarityConfig {
    public static final String FILE_NAME = "clarity.properties";

    private final Map<String, ModuleState> states;
    private final Map<String, String> other;

    private ClarityConfig(Map<String, ModuleState> states, Map<String, String> other) {
        this.states = Map.copyOf(states);
        this.other = Map.copyOf(other);
    }

    public static ClarityConfig defaults() {
        return new ClarityConfig(Map.of(), Map.of());
    }

    public static ClarityConfig load(Path dir) throws IOException {
        Path file = dir.resolve(FILE_NAME);
        if (!Files.exists(file)) return defaults();
        return parse(Files.newBufferedReader(file, StandardCharsets.UTF_8));
    }

    public static ClarityConfig parse(String text) {
        try {
            return parse(new StringReader(text));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ClarityConfig parse(Reader reader) throws IOException {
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
        return new ClarityConfig(states, other);
    }

    public ModuleState stateOf(ClarityModule m) {
        return states.getOrDefault(m.id(), ModuleState.AUTO);
    }

    public ClarityConfig withState(ClarityModule m, ModuleState s) {
        Map<String, ModuleState> next = new LinkedHashMap<>(states);
        if (s == ModuleState.AUTO) next.remove(m.id());
        else next.put(m.id(), s);
        return new ClarityConfig(next, other);
    }

    public ClarityConfig withDefaults() {
        return new ClarityConfig(Map.of(), other);
    }

    public boolean sameAs(ClarityConfig o) {
        return states.equals(o.states) && other.equals(o.other);
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Clarity settings. Each module is auto, on or off.\n");
        sb.append("# auto: on, unless another installed mod already does the same job.\n");
        for (ClarityModule m : Modules.ALL) {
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
        Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }
}
