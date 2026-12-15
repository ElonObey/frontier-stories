package frontierstories.client.config;

import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputBinding;
import frontierstories.client.input.InputBindingParser;
import frontierstories.common.config.Settings;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ControlSettings extends Settings {
    public ControlSettings() {
        super("/config/controls.properties");
    }

    private final Map<InputAction, List<InputBinding>> bindings = new HashMap<>();

    public ControlSettings(ControlSettings source) {
        this();
        bindings.putAll(source.bindings);
    }

    public List<InputBinding> bindings(InputAction action) {
        return bindings.computeIfAbsent(action, key -> {
            String property = key.id().path();
            String value = readOptionalString(property);
            if (value.isEmpty()) return List.of();
            return Arrays.stream(value.split(",", -1))
                .map(token -> InputBindingParser.parse(property, token)).distinct().toList();
        });
    }

    public void setBindings(InputAction action, List<InputBinding> values) {
        bindings.put(action, List.copyOf(values));
    }
}
