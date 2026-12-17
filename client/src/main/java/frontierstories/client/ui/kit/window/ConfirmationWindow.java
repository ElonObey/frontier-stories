package frontierstories.client.ui.kit.window;

import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;

import static frontierstories.client.localization.Localization.text;

public final class ConfirmationWindow extends ModalWindow {
    public ConfirmationWindow(UiStage stage, String question, String confirmText,
                              Runnable onConfirm) {
        super(stage, 270, question);
        var theme = stage.theme();
        content.add(new UiButton(text("ui.cancel"), theme.primary, this::requestClose)).growX().height(38).row();
        content.add(new UiButton(confirmText, theme.danger, () -> {
            requestClose();
            onConfirm.run();
        })).growX().height(38).spaceTop(5);
    }
}
