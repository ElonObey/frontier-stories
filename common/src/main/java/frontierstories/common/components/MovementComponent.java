package frontierstories.common.components;

import frontierstories.common.ecs.Component;

public record MovementComponent(float speed, float velocityX, float velocityY, Target target) implements Component {
    public MovementComponent(float speed) {
        this(speed, 0, 0, null);
    }

    public record Target(float x, float y) {
        public Target {
            if (!Float.isFinite(x) || !Float.isFinite(y)) throw new IllegalArgumentException("Invalid destination");
        }
    }
}
