package frontierstories.client.ui.window;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.UiSelector;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.UiStepper;
import frontierstories.client.ui.kit.button.UiButton;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.client.ui.kit.window.ModalWindow;
import frontierstories.common.components.ComponentForm;
import frontierstories.common.components.ComponentType;
import frontierstories.common.ecs.Entity;
import frontierstories.common.ecs.EntityRegistry;

import java.util.ArrayList;
import java.util.List;

import static frontierstories.client.localization.Localization.text;

final class ComponentWindow extends ModalWindow {
    private final EntityRegistry entities;

    private final Entity entity;

    private final ComponentType<?> type;

    private final ComponentForm.Context context;

    private final boolean installed;

    private final List<Runnable> inputs = new ArrayList<>();

    private final UiLabel status;

    private Runnable apply;

    ComponentWindow(UiStage stage, EntityRegistry entities, Entity entity, ComponentType<?> type,
                    ComponentForm.Context context) {
        super(stage, 490, type.type().getSimpleName());
        this.entities = entities;
        this.entity = entity;
        this.type = type;
        this.context = context;
        installed = type.present(entity);
        status = new UiLabel("", stage.theme().title, Align.left);
        content.top();
        reload();
    }

    private boolean valid() {
        return entities.contains(entity) && type.present(entity) == installed;
    }

    @Override
    public void act(float delta) {
        if (!valid()) {
            requestClose();
            return;
        }
        super.act(delta);
    }

    private void reload() {
        if (!valid()) {
            requestClose();
            return;
        }
        var theme = stage.theme();
        var form = new ComponentForm(context);
        apply = type.bind(entity, form);
        content.clearChildren();
        inputs.clear();
        status.setText("");
        for (var field : form.fields()) {
            content.add(new UiLabel(field.name(), theme.title, Align.left)).width(124).left().padRight(8);
            content.add(widget(field)).minWidth(0).growX().height(32).padBottom(4).row();
        }
        content.add(status).colspan(2).growX().height(24).row();
        var actions = new Table();
        actions.add(new UiButton(text("editor.reload"), theme.primary, this::reload)).growX().height(34).padRight(6);
        actions.add(new UiButton(text(installed ? "editor.apply" : "editor.add"), theme.accent, this::commit))
            .growX().height(34);
        content.add(actions).colspan(2).growX();
    }

    private Actor widget(ComponentForm.Field<?> field) {
        var theme = stage.theme();
        if (field.kind() == ComponentForm.Kind.SELECT) {
            var selector = new UiSelector<>(theme, field.options(), field.initial(), value -> value);
            inputs.add(() -> field.set(selector.value()));
            return selector;
        }
        var input = new TextField(field.initial(), theme.textField);
        inputs.add(() -> field.set(input.getText()));
        if (field.kind() == ComponentForm.Kind.COLOR) input.setMessageText("#RRGGBB");
        if (field.kind() == ComponentForm.Kind.NUMBER) {
            input.setMessageText("0");
            return new UiStepper(theme, input, delta -> {
                try {
                    float value = input.getText().isEmpty() ? 0 : ComponentForm.parseNumber(input.getText());
                    input.setText(Float.toString(value + delta));
                } catch (IllegalArgumentException ex) {
                    status.setText(text(ex.getMessage()));
                }
            });
        }
        return input;
    }

    private void commit() {
        if (!valid()) {
            requestClose();
            return;
        }
        try {
            inputs.forEach(Runnable::run);
            apply.run();
            requestClose();
        } catch (IllegalArgumentException error) {
            status.setText(text(error.getMessage()));
        }
    }
}
