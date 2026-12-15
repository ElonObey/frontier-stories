package frontierstories.client.ui.window;

import com.badlogic.gdx.utils.Align;
import frontierstories.client.input.DeveloperInput;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;
import frontierstories.client.ui.kit.panel.Divider;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.client.ui.kit.window.ModalWindow;
import frontierstories.common.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

import static frontierstories.client.localization.Localization.text;

public final class SpawnPrototypeWindow extends ModalWindow {
    private final DeveloperInput tools;
    private final Map<Identifier, UiButton> buttons = new LinkedHashMap<>();
    private final UiLabel hint;

    public SpawnPrototypeWindow(UiStage stage, DeveloperInput tools) {
        super(stage, 360, text("developer.spawn"));
        this.tools = tools;
        var theme = stage.theme();
        content.top().defaults().growX().space(6);
        hint = new UiLabel(text("developer.choosePrototype"), theme.title, Align.left);
        content.add(hint).height(24).row();
        content.add(new Divider(theme)).height(1).row();
        for (var id : tools.prototypes()) {
            var button = new UiButton(id.toString(), theme.accent, () -> tools.toggleSpawn(id));
            button.getLabel().setEllipsis(true);
            button.setProgrammaticChangeEvents(false);
            buttons.put(id, button);
            content.add(button).height(34).row();
        }
    }

    @Override
    public void open() {
        if (tools.deleting() || tools.editing()) tools.cancel();
        super.open();
    }

    @Override
    public void act(float delta) {
        buttons.forEach((id, button) -> button.setChecked(id.equals(tools.prototype())));
        hint.setText(text(tools.prototype() == null ? "developer.choosePrototype" : "developer.placing"));
        super.act(delta);
    }

    @Override
    public void requestClose() {
        if (tools.prototype() != null) tools.cancel();
        super.requestClose();
    }
}
