package frontierstories.common.components;

import frontierstories.common.ecs.Component;

import java.util.UUID;

public record OwnerComponent(UUID playerId) implements Component {}
