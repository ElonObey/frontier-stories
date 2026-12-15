package frontierstories.common.components;

import frontierstories.common.ecs.Component;

public record AppearanceComponent(BodyType bodyType, int skinRgb) implements Component {
    public enum BodyType { MALE, FEMALE }
}
