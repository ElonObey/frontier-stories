package frontierstories.client.presentation.systems.camera;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import frontierstories.client.config.CameraSettings;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.common.ecs.Entity;

public final class CameraControlSystem extends PresentationSystem {
    private final ControlSettings controls = new ControlSettings();
    private final CameraSettings settings = new CameraSettings();
    private final Vector2 direction = new Vector2();
    private final OrthographicCamera camera;
    private final InputProcessor previousInput = Gdx.input.getInputProcessor();
    private final InputMultiplexer input = new InputMultiplexer();
    private float zoom = settings.initialZoom();

    public CameraControlSystem(PresentationContext context) {
        super(context);
        camera = (OrthographicCamera) context.viewport().getCamera();
        if (previousInput != null) {
            input.addProcessor(previousInput);
        }
        input.addProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                return adjustZoom(controls.scrollZoomSteps(amountY));
            }

            @Override
            public boolean keyDown(int keycode) {
                return adjustZoom(controls.zoomSteps(keycode));
            }
        });
        Gdx.input.setInputProcessor(input);
    }

    private boolean adjustZoom(float steps) {
        if (steps == 0f) {
            return false;
        }
        zoom = settings.adjustZoom(zoom, steps);
        return true;
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        direction.setZero();
        if (controls.cameraUp(Gdx.input)) direction.y--;
        if (controls.cameraDown(Gdx.input)) direction.y++;
        if (controls.cameraLeft(Gdx.input)) direction.x--;
        if (controls.cameraRight(Gdx.input)) direction.x++;
        float scale = 1f / zoom;
        if (direction.isZero() && camera.zoom == scale) {
            return;
        }

        camera.zoom = scale;
        float speed = settings.panSpeed();
        if (controls.cameraBoost(Gdx.input)) {
            speed *= settings.boostMultiplier();
        }
        direction.nor().scl(speed * delta * scale);
        camera.translate(direction.x, direction.y, 0f);
        camera.update();
    }

    @Override
    public void dispose() {
        if (Gdx.input.getInputProcessor() == input) {
            Gdx.input.setInputProcessor(previousInput);
        }
    }
}
