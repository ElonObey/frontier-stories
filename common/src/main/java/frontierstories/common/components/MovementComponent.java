package frontierstories.common.components;

import frontierstories.common.ecs.Component;

import java.util.ArrayList;
import java.util.List;

public record MovementComponent(float speed, float velocityX, float velocityY, List<Target> route) implements Component {
    public MovementComponent {
        route = List.copyOf(route);
    }

    public MovementComponent(float speed) {
        this(speed, 0, 0, List.of());
    }

    public MovementComponent withDestination(Target target, boolean append) {
        if (!append || route.isEmpty()) {
            return new MovementComponent(speed, velocityX, velocityY, List.of(target));
        }
        var points = new ArrayList<>(route);
        points.add(target);
        return new MovementComponent(speed, velocityX, velocityY, points);
    }

    public record Target(float x, float y) {
        public Target {
            if (!Float.isFinite(x) || !Float.isFinite(y)) throw new IllegalArgumentException("Invalid destination");
        }
    }
}
