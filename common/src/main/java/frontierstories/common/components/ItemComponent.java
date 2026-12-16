package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.function.Consumer;

public record ItemComponent(String name, int weightGrams) implements Component {
    public ItemComponent {
        name = name.strip();
        if (name.isEmpty()) throw new IllegalArgumentException("editor.invalidName");
        if (weightGrams <= 0) throw new IllegalArgumentException("editor.invalidWeight");
    }

    static int grams(float value) {
        if (value <= 0 || value >= Integer.MAX_VALUE || value != (int) value) {
            throw new IllegalArgumentException("editor.invalidWeight");
        }
        return (int) value;
    }

    static Consumer<Entity> define(ComponentForm form, ItemComponent initial) {
        var name = form.text("name", initial == null ? "" : initial.name());
        var weight = form.number("weightGrams", initial == null ? 1000 : initial.weightGrams());
        return entity -> entity.add(new ItemComponent(name.value(), grams(weight.value())));
    }
}
