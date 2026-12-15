package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.UUID;

import java.util.Objects;
import java.util.function.Consumer;

public record OwnerComponent(UUID playerId) implements Component {
    public OwnerComponent {
        Objects.requireNonNull(playerId);
    }

    static Consumer<Entity> define(ComponentForm form, OwnerComponent initial) {
        var player = form.text("playerId", (initial == null ? form.context().roster().playerId() : initial.playerId()).toString());
        return entity -> {
            UUID id;
            try {
                id = UUID.fromString(player.value());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("editor.invalidPlayer");
            }
            if (!id.toString().equalsIgnoreCase(player.value())) throw new IllegalArgumentException("editor.invalidPlayer");
            if (initial != null && !id.equals(initial.playerId())) remove(entity, form.context());
            entity.add(new OwnerComponent(id));
        };
    }

    static void remove(Entity entity, ComponentForm.Context context) {
        if (entity.get(SquadComponent.class) != null) SquadComponent.remove(entity, context);
        entity.remove(OwnerComponent.class);
    }
}
