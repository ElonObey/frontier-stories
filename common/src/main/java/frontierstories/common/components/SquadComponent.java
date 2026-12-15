package frontierstories.common.components;

import frontierstories.common.ecs.Component;

import java.util.Objects;
import java.util.UUID;

public record SquadComponent(UUID squadId, UUID playerId, String name) implements Component {
    public SquadComponent(UUID squadId, UUID playerId) {
        this(squadId, playerId, "Unnamed");
    }

    public SquadComponent {
        Objects.requireNonNull(squadId, "squadId");
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(name, "name");
    }
}
