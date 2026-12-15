package frontierstories.common.components;

import frontierstories.common.Identifier;
import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.List;

import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.function.Consumer;

public record SpriteComponent(List<Layer> layers) implements Component {
    static Consumer<Entity> define(ComponentForm form, SpriteComponent initial) {
        var layers = new ArrayList<Supplier<Layer>>();
        int count = initial == null ? 0 : initial.layers().size();
        for (int i = 0; i <= count; i++) {
            var layer = i < count ? initial.layers().get(i) : null;
            var sprite = form.optionalId("sprite " + (i + 1), layer == null ? null : layer.sprite(),
                form.context().sprites());
            var rgb = form.color("rgb", layer == null ? 0xFFFFFF : layer.rgb());
            layers.add(() -> sprite.value() == null ? null : new Layer(sprite.value(), rgb.value()));
        }
        return entity -> {
            var result = new ArrayList<Layer>();
            for (var layer : layers) {
                var value = layer.get();
                if (value != null) result.add(value);
            }
            if (result.isEmpty()) throw new IllegalArgumentException("editor.emptySprite");
            entity.add(new SpriteComponent(result));
        };
    }

    public SpriteComponent {
        layers = List.copyOf(layers);
    }

    public record Layer(Identifier sprite, int rgb) {
        public Layer {
            java.util.Objects.requireNonNull(sprite);
            if ((rgb & ~0xFFFFFF) != 0) throw new IllegalArgumentException("editor.invalidColor");
        }

        public Layer(Identifier sprite) {
            this(sprite, 0xFFFFFF);
        }
    }
}
