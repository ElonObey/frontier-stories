package frontierstories.common.prototypes;

import frontierstories.common.Identifier;
import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;
import frontierstories.common.ecs.EntityRegistry;

import java.util.List;

record EntityPrototype(Identifier id, List<ComponentFactory> components) {
    EntityPrototype {
        components = List.copyOf(components);
    }

    @FunctionalInterface
    interface ComponentFactory {
        Component create(float x, float y);
    }

    Entity spawn(EntityRegistry registry, float x, float y) {
        var entity = registry.createEntity();
        for (var component : components) {
            entity.add(component.create(x, y));
        }
        return entity;
    }
}
