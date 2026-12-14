package frontierstories.client.ui.kit.window;

import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;

public final class ConfirmationWindow extends ModalWindow {
    private final Runnable onCancel;

    public ConfirmationWindow(UiStage stage, String question, String confirmText,
                              Runnable onConfirm, Runnable onCancel) {
        super(stage, 270, question);
        this.onCancel = onCancel;
        var theme = stage.theme();
        content.add(new UiButton("CANCEL", theme.primary, this::requestClose)).growX().height(38).row();
        content.add(new UiButton(confirmText, theme.danger, () -> {
            super.requestClose();
            onConfirm.run();
        })).growX().height(38).spaceTop(5);
    }

    @Override
    public void requestClose() {
        super.requestClose();
        onCancel.run();
    }
}
