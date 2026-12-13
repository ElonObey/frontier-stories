package frontierstories.client.presentation.systems.camera;

import com.badlogic.gdx.Gdx;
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

    public CameraControlSystem(PresentationContext context) {
        super(context);
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        direction.setZero();
        if (controls.cameraUp(Gdx.input)) direction.y--;
        if (controls.cameraDown(Gdx.input)) direction.y++;
        if (controls.cameraLeft(Gdx.input)) direction.x--;
        if (controls.cameraRight(Gdx.input)) direction.x++;
        if (direction.isZero()) {
            return;
        }

        float speed = settings.panSpeed();
        if (controls.cameraBoost(Gdx.input)) {
            speed *= settings.boostMultiplier();
        }
        direction.nor().scl(speed * delta);
        var camera = context().viewport().getCamera();
        camera.translate(direction.x, direction.y, 0f);
        camera.update();
    }
}
