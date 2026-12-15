package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public record AppearanceComponent(BodyType bodyType, int skinRgb) implements Component {
    public AppearanceComponent {
        Objects.requireNonNull(bodyType);
        if ((skinRgb & ~0xFFFFFF) != 0) throw new IllegalArgumentException("editor.invalidColor");
    }

    static Consumer<Entity> define(ComponentForm form, AppearanceComponent initial) {
        var type = form.select("bodyType", initial == null ? BodyType.MALE : initial.bodyType(),
            List.of(BodyType.values()), BodyType::name);
        var color = form.color("skinColor", initial == null ? 0xE8BD9D : initial.skinRgb());
        return entity -> entity.add(new AppearanceComponent(type.value(), color.value()));
    }

    public enum BodyType { MALE, FEMALE }
}
