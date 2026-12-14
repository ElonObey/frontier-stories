package frontierstories.client.ui.window;

import com.badlogic.gdx.Gdx;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;
import frontierstories.client.ui.kit.panel.Divider;
import frontierstories.client.ui.kit.window.ConfirmationWindow;
import frontierstories.client.ui.kit.window.ModalWindow;
import frontierstories.client.ui.window.settings.SettingsWindow;

public final class PauseMenu extends ModalWindow {
    private SettingsWindow settings;

    public PauseMenu(UiStage stage) {
        super(stage, 270, "MENU");
        var theme = stage.theme();
        var quit = new ConfirmationWindow(stage, "QUIT GAME?", "QUIT GAME", () -> Gdx.app.exit());
        content.defaults().growX().height(38).spaceBottom(5);
        content.add(new UiButton("CONTINUE", theme.primary, this::requestClose)).row();
        disabled("QUICK SAVE");
        disabled("SAVE GAME");
        divider();
        disabled("LOAD GAME");
        content.add(new UiButton("SETTINGS", theme.primary, this::openSettings)).row();
        disabled("GUIDE");
        disabled("CREDITS");
        disabled("CHANGELOG");
        divider();
        disabled("RETURN TO MAIN MENU");
        content.add(new UiButton("QUIT GAME", theme.danger, quit::open));
    }

    private void openSettings() {
        if (settings == null) settings = new SettingsWindow(stage);
        settings.open();
    }

    private void disabled(String text) {
        content.add(new UiButton(text, stage.theme().primary, null)).row();
    }

    private void divider() {
        content.add(new Divider(stage.theme())).height(1).spaceTop(10).spaceBottom(10).row();
    }
}
