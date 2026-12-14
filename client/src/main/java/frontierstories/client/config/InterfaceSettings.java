package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class InterfaceSettings extends Settings {
    private final int scalePercent;

    public InterfaceSettings() {
        super("/config/interface.properties");
        scalePercent = readInt("scale.default", 50, 150);
    }

    public int scalePercent() {
        return scalePercent;
    }
}
