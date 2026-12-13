package frontierstories.client.input;

import frontierstories.client.config.ControlSettings;

import java.util.List;

public final class InputActions {
    public static final InputAction CAMERA_UP = new InputAction("frontier:camera.up");
    public static final InputAction CAMERA_DOWN = new InputAction("frontier:camera.down");
    public static final InputAction CAMERA_LEFT = new InputAction("frontier:camera.left");
    public static final InputAction CAMERA_RIGHT = new InputAction("frontier:camera.right");
    public static final InputAction CAMERA_BOOST = new InputAction("frontier:camera.boost");
    public static final InputAction CAMERA_DRAG = new InputAction("frontier:camera.drag");
    public static final InputAction CAMERA_ZOOM_IN = new InputAction("frontier:camera.zoomIn");
    public static final InputAction CAMERA_ZOOM_OUT = new InputAction("frontier:camera.zoomOut");

    public static final InputAction TIME_PAUSE = new InputAction("frontier:time.pause");

    private InputActions() {}

    static void registerDefaults(InputService input, ControlSettings settings) {
        for (var action : List.of(CAMERA_UP, CAMERA_DOWN, CAMERA_LEFT, CAMERA_RIGHT,
                CAMERA_BOOST, CAMERA_DRAG, CAMERA_ZOOM_IN, CAMERA_ZOOM_OUT, TIME_PAUSE)) {
            input.register(action, settings.bindings(action.id().path()));
        }
    }

    public static InputAction timeSpeed(float multiplier) {
        return new InputAction("frontier:time.speed" + Float.toString(multiplier).replaceFirst("\\.0$", ""));
    }
}
