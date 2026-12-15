package frontierstories.common.components;

import frontierstories.common.components.BodyComponent.Slot;
import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public record BodyPartComponent(Slot slot) implements Component {
    public BodyPartComponent {
        Objects.requireNonNull(slot);
    }

    static Consumer<Entity> define(ComponentForm form, BodyPartComponent initial) {
        var choice = form.select("slot", initial == null ? Slot.HEAD : initial.slot(), List.of(Slot.values()), Slot::id);
        return entity -> entity.add(new BodyPartComponent(choice.value()));
    }
}
