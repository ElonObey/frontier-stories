package frontierstories.common.components;

import frontierstories.common.ecs.Component;

import java.util.Objects;
import java.util.UUID;

public record SquadComponent(UUID squadId, UUID playerId) implements Component {
    public SquadComponent {
        Objects.requireNonNull(squadId, "squadId");
        Objects.requireNonNull(playerId, "playerId");
    }
}
