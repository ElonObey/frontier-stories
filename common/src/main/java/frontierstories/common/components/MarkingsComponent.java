package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record MarkingsComponent(Map<Slot, Mark> marks) implements Component {
    public enum Slot {
        TAIL("smooth", "plume", "feather"),
        WINGS("moth"),
        APPENDAGES("spider"),
        SCALES("vox"),
        VINES("diona"),
        EARS("pointed"),
        ANTENNAE("moth"),
        SNOUT("round", "muzzle", "beak"),
        NOSE("button", "wide", "long", "upturned", "small", "canine"),
        FANGS("spider");

        private final List<String> styles;

        Slot(String... styles) { this.styles = List.of(styles); }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public record Mark(String style, Integer rgb) {
        public Mark {
            if (rgb != null && (rgb & ~0xFFFFFF) != 0) throw new IllegalArgumentException("editor.invalidColor");
        }
    }

    public MarkingsComponent {
        marks = Map.copyOf(marks);
        marks.forEach((slot, mark) -> {
            if (!slot.styles.contains(mark.style())) {
                throw new IllegalArgumentException("Unknown " + slot.id() + " style: " + mark.style());
            }
        });
    }

    static Consumer<Entity> define(ComponentForm form, MarkingsComponent initial) {
        var fields = new EnumMap<Slot, Supplier<Mark>>(Slot.class);
        for (var slot : Slot.values()) {
            var mark = initial == null ? null : initial.marks().get(slot);
            var choices = new ArrayList<>(slot.styles);
            choices.addFirst("-");
            var style = form.select(slot.id(), mark == null ? "-" : mark.style(), choices, value -> value);
            String tint = mark == null || mark.rgb() == null ? "skin" : "#%06X".formatted(mark.rgb());
            var color = form.text("tint", tint);
            fields.put(slot, () -> {
                if (style.value().equals("-")) return null;
                Integer rgb = color.value().equalsIgnoreCase("skin") ? null : ComponentForm.parseColor(color.value());
                return new Mark(style.value(), rgb);
            });
        }
        return entity -> {
            var result = new EnumMap<Slot, Mark>(Slot.class);
            fields.forEach((slot, field) -> {
                var mark = field.get();
                if (mark != null) result.put(slot, mark);
            });
            entity.add(new MarkingsComponent(result));
        };
    }
}
