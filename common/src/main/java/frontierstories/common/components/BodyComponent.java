package frontierstories.common.components;

import frontierstories.common.Identifier;
import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;
import frontierstories.common.prototypes.PrototypeRegistry;

import java.util.Map;

import java.util.EnumMap;
import java.util.function.Consumer;

public record BodyComponent(Map<Slot, Identifier> parts) implements Component {
    static Consumer<Entity> define(ComponentForm form, BodyComponent initial) {
        var slots = new EnumMap<Slot, ComponentForm.Field<Identifier>>(Slot.class);
        var prototypes = form.context().prototypes();
        for (var slot : Slot.values()) {
            var choices = prototypes.bodyParts(slot);
            var value = initial == null ? (choices.isEmpty() ? null : choices.getFirst()) : initial.parts().get(slot);
            slots.put(slot, form.optionalId(slot.id(), value, choices));
        }
        return entity -> {
            var parts = new EnumMap<Slot, Identifier>(Slot.class);
            slots.forEach((slot, field) -> {
                var value = field.value();
                if (value != null) parts.put(slot, value);
            });
            entity.add(validated(parts, prototypes));
        };
    }

    public static BodyComponent validated(Map<Slot, Identifier> parts, PrototypeRegistry prototypes) {
        parts.forEach((slot, id) -> {
            if (prototypes.bodySlot(id) != slot) throw new IllegalArgumentException("editor.invalidPart");
        });
        return new BodyComponent(parts);
    }

    public BodyComponent {
        parts = Map.copyOf(parts);
    }

    public enum Slot {
        HEAD("head"), TORSO("torso"),
        LEFT_ARM("leftArm"), RIGHT_ARM("rightArm"),
        LEFT_HAND("leftHand"), RIGHT_HAND("rightHand"),
        LEFT_LEG("leftLeg"), RIGHT_LEG("rightLeg"),
        LEFT_FOOT("leftFoot"), RIGHT_FOOT("rightFoot");

        private final String id;

        Slot(String id) {
            this.id = id;
        }

        public String id() { return id; }

        public static Slot parse(String id) {
            for (var part : values()) {
                if (part.id.equals(id)) return part;
            }
            throw new IllegalArgumentException("Unknown body slot: " + id);
        }
    }
}
