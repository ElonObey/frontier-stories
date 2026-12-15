package frontierstories.common.components;

import frontierstories.common.Identifier;
import frontierstories.common.ecs.Component;

import java.util.List;

public record SpriteComponent(List<Layer> layers) implements Component {
    public SpriteComponent {
        layers = List.copyOf(layers);
    }

    public record Layer(Identifier sprite, int rgb) {
        public Layer(Identifier sprite) {
            this(sprite, 0xFFFFFF);
        }
    }
}
