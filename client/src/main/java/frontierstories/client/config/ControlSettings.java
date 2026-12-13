package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class ControlSettings extends Settings {
    public ControlSettings() {
        super("/config/controls.properties");
    }

    public String[] bindings(String property) {
        return readString(property).split(",", -1);
    }
}
