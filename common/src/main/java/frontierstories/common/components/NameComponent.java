package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;


import java.util.function.Consumer;

public record NameComponent(String nickname) implements Component {
    public NameComponent {
        nickname = nickname.strip();
        if (nickname.isEmpty()) throw new IllegalArgumentException("editor.invalidName");
    }

    static Consumer<Entity> define(ComponentForm form, NameComponent initial) {
        var nickname = form.text("nickname", initial == null ? "" : initial.nickname());
        return entity -> entity.add(new NameComponent(nickname.value()));
    }
}
