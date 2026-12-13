package frontierstories.client.config;

import frontierstories.common.config.Settings;

public final class CameraSettings extends Settings {
    private final float panSpeed;
    private final float boostMultiplier;

    public CameraSettings() {
        super("/config/camera.properties");
        panSpeed = readFloat("panSpeed", 0f, Float.MAX_VALUE);
        boostMultiplier = readFloat("boostMultiplier", 1f, Float.MAX_VALUE);
    }

    public float panSpeed() {
        return panSpeed;
    }

    public float boostMultiplier() {
        return boostMultiplier;
    }
}
