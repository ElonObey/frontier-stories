package frontierstories.common.components;

import frontierstories.common.ecs.Component;

public record TransformComponent(float x, float y, Direction direction) implements Component {
    public enum Direction { NORTH, EAST, SOUTH, WEST }
}
