package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class GeneralSettings extends Settings {
    private final boolean developerMode;

    public GeneralSettings() {
        super("/config/general.properties");
        developerMode = readBoolean("developerMode");
    }

    public boolean developerMode() {
        return developerMode;
    }
}
