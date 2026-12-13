package frontierstories.client.input;

import frontierstories.common.Identifier;

import java.util.Objects;

public record InputAction(Identifier id) {
    public InputAction {
        Objects.requireNonNull(id, "id");
    }

    public InputAction(String id) {
        this(Identifier.parse(id));
    }
}
