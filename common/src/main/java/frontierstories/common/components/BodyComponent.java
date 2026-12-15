package frontierstories.common.components;

import frontierstories.common.Identifier;
import frontierstories.common.ecs.Component;

import java.util.Map;

public record BodyComponent(Map<Slot, Identifier> parts) implements Component {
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

        public static Slot parse(String id) {
            for (var part : values()) {
                if (part.id.equals(id)) return part;
            }
            throw new IllegalArgumentException("Unknown body slot: " + id);
        }
    }
}
