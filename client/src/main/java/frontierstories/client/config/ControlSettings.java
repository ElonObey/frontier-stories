package frontierstories.client.config;

import com.badlogic.gdx.Input;
import frontierstories.common.config.Settings;

import java.util.Arrays;

public final class ControlSettings extends Settings {
    private final int[] cameraUp;
    private final int[] cameraDown;
    private final int[] cameraLeft;
    private final int[] cameraRight;
    private final int[] cameraBoost;
    private final int[] zoomIn;
    private final int[] zoomOut;

    public ControlSettings() {
        super("/config/controls.properties");
        cameraUp = readKeys("camera.up");
        cameraDown = readKeys("camera.down");
        cameraLeft = readKeys("camera.left");
        cameraRight = readKeys("camera.right");
        cameraBoost = readKeys("camera.boost");
        zoomIn = readZoomBindings("camera.zoomIn", 1);
        zoomOut = readZoomBindings("camera.zoomOut", -1);
    }

    private int scrollUp;
    private int scrollDown;

    private int[] readZoomBindings(String property, int direction) {
        String[] names = readString(property).split(",", -1);
        int[] keys = new int[names.length];
        int count = 0;
        for (String token : names) {
            String name = token.trim();
            switch (name) {
                case "ScrollUp" -> scrollUp = direction;
                case "ScrollDown" -> scrollDown = direction;
                default -> keys[count++] = parseKey(property, name);
            }
        }
        return Arrays.copyOf(keys, count);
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
        int code = switch (name) {
            case "=" -> Input.Keys.EQUALS;
            case "+" -> Input.Keys.PLUS;
            case "-" -> Input.Keys.MINUS;
            case "Numpad+" -> Input.Keys.NUMPAD_ADD;
            case "Numpad-" -> Input.Keys.NUMPAD_SUBTRACT;
            default -> Input.Keys.valueOf(name);
        };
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

    public float scrollZoomSteps(float amountY) {
        return Math.abs(amountY) * (amountY < 0f ? scrollUp : scrollDown);
    }

    public int zoomSteps(int keycode) {
        for (int key : zoomIn) {
            if (key == keycode) return 1;
        }
        for (int key : zoomOut) {
            if (key == keycode) return -1;
        }
        return 0;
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
