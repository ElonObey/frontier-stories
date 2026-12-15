package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class ControlSettings extends Settings {
    public ControlSettings() {
        super("/config/controls.properties");
    }

    public String[] optionalBindings(String property) {
        String value = readOptionalString(property);
        return value.isEmpty() ? new String[0] : value.split(",", -1);
    }

    public String[] bindings(String property) {
        return readString(property).split(",", -1);
    }
}
