package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.Objects;
import java.util.UUID;


import java.util.function.Consumer;

public record SquadComponent(UUID squadId, UUID playerId, String name) implements Component {
    static Consumer<Entity> define(ComponentForm form, SquadComponent initial) {
        var roster = form.context().roster();
        var choices = java.util.List.copyOf(roster.squads());
        var destination = form.select("squad", initial != null && choices.contains(initial) ? initial : choices.getFirst(),
            choices, squad -> (choices.indexOf(squad) + 1) + ". " + squad.name());
        return entity -> {
            if (entity.get(SquadComponent.class) != initial) throw new IllegalArgumentException("editor.stale");
            var squad = destination.value();
            boolean assigned = roster.owns(entity) ? roster.assign(entity, squad) : roster.recruit(entity, squad);
            if (!assigned) throw new IllegalArgumentException("editor.unavailable");
        };
    }

    static void remove(Entity entity, ComponentForm.Context context) {
        var roster = context.roster();
        if (!roster.owns(entity)) throw new IllegalArgumentException("editor.unavailable");
        roster.dismiss(entity);
    }

    public SquadComponent(UUID squadId, UUID playerId) {
        this(squadId, playerId, "Unnamed");
    }

    public SquadComponent {
        Objects.requireNonNull(squadId, "squadId");
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) throw new IllegalArgumentException("editor.invalidName");
    }
}
