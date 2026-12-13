package frontierstories.client.config;

import com.badlogic.gdx.Input;
import frontierstories.common.config.Settings;

public final class ControlSettings extends Settings {
    private final int[] cameraUp;
    private final int[] cameraDown;
    private final int[] cameraLeft;
    private final int[] cameraRight;
    private final int[] cameraBoost;

    public ControlSettings() {
        super("/config/controls.properties");
        cameraUp = readKeys("camera.up");
        cameraDown = readKeys("camera.down");
        cameraLeft = readKeys("camera.left");
        cameraRight = readKeys("camera.right");
        cameraBoost = readKeys("camera.boost");
    }

    private int[] readKeys(String property) {
        String[] names = readString(property).split(",", -1);
        int[] keys = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            keys[i] = parseKey(property, names[i].trim());
        }
        return keys;
    }

    private int parseKey(String property, String name) {
        int code = Input.Keys.valueOf(name);
        if (code < 0 || code == Input.Keys.UNKNOWN) {
            throw new IllegalArgumentException("Invalid key for " + property + " in controls.properties: " + name);
        }
        return code;
    }

    public boolean cameraUp(Input input) {
        return isPressed(input, cameraUp);
    }

    public boolean cameraDown(Input input) {
        return isPressed(input, cameraDown);
    }

    public boolean cameraLeft(Input input) {
        return isPressed(input, cameraLeft);
    }

    public boolean cameraRight(Input input) {
        return isPressed(input, cameraRight);
    }

    public boolean cameraBoost(Input input) {
        return isPressed(input, cameraBoost);
    }

    private static boolean isPressed(Input input, int[] keys) {
        for (int key : keys) {
            if (input.isKeyPressed(key)) {
                return true;
            }
        }
        return false;
    }
}
