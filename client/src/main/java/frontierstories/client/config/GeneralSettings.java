package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class GeneralSettings extends Settings {
    private final boolean developerMode;

    public GeneralSettings() {
        this(java.util.Map.of());
    }

    public GeneralSettings(java.util.Map<String, String> overrides) {
        super("/config/general.properties", overrides);
        developerMode = readBoolean("developerMode");
    }

    public boolean developerMode() {
        return developerMode;
    }
}
