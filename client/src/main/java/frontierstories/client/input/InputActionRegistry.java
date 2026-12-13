package frontierstories.client.input;

import frontierstories.common.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InputActionRegistry {
    private final Map<Identifier, InputAction> actions = new HashMap<>();

    void register(InputAction action) {
        if (actions.putIfAbsent(action.id(), action) != null) {
            throw new IllegalArgumentException("Duplicate input action: " + action.id());
        }
    }

    public Optional<InputAction> find(Identifier id) {
        return Optional.ofNullable(actions.get(id));
    }
}
