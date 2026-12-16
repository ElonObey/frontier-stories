package frontierstories.client.presentation.systems.sprites;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.common.Identifier;
import frontierstories.common.components.AppearanceComponent;
import frontierstories.common.components.AppearanceComponent.BodyType;
import frontierstories.common.components.BodyComponent;
import frontierstories.common.components.SpriteComponent;
import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

public final class BodySpriteSystem extends PresentationSystem {
    private record Rule(Identifier part, Identifier sprite, boolean tinted) { }

    private record Composition(BodyComponent body, AppearanceComponent appearance,
                               SpriteComponent base, SpriteComponent result) implements Component { }

    private final EnumMap<BodyType, List<Rule>> rules = new EnumMap<>(BodyType.class);

    public BodySpriteSystem(PresentationContext context) {
        super(context);
        var config = new JsonReader().parse(Gdx.files.classpath("data/sprites/body.json"));
        for (var type : BodyType.values()) {
            var layers = new ArrayList<Rule>();
            for (var entry : config) {
                var part = Identifier.parse(entry.getString("part"));
                var key = entry.has("sprite") ? "sprite" : type.name().toLowerCase(Locale.ROOT);
                layers.add(new Rule(part, Identifier.parse(entry.getString(key)), entry.getBoolean("tinted", true)));
            }
            rules.put(type, layers);
        }
    }

    public static SpriteComponent renderedSprite(Entity entity) {
        var composition = entity.get(Composition.class);
        return composition == null ? entity.get(SpriteComponent.class) : composition.result();
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        for (var entity : entities) {
            var body = entity.get(BodyComponent.class);
            var appearance = entity.get(AppearanceComponent.class);
            var previous = entity.get(Composition.class);
            if (body == null || appearance == null) {
                if (previous != null) {
                    entity.remove(Composition.class);
                    entity.remove(PortraitComponent.class);
                }
                continue;
            }
            var base = entity.get(SpriteComponent.class);
            if (previous != null && previous.base() == base && previous.body() == body
                    && previous.appearance() == appearance) continue;

            var layers = new ArrayList<SpriteComponent.Layer>();
            var portrait = new ArrayList<SpriteComponent.Layer>();
            var head = body.parts().get(BodyComponent.Slot.HEAD);
            for (var rule : rules.get(appearance.bodyType())) {
                if (body.parts().containsValue(rule.part())) {
                    int rgb = rule.tinted() ? appearance.skinRgb() : 0xFFFFFF;
                    var layer = new SpriteComponent.Layer(rule.sprite(), rgb);
                    layers.add(layer);
                    if (rule.part().equals(head)) portrait.add(layer);
                }
            }
            if (base != null) layers.addAll(base.layers());
            var result = new SpriteComponent(layers);
            entity.add(new PortraitComponent(new SpriteComponent(portrait)));
            entity.add(new Composition(body, appearance, base, result));
        }
    }
}
