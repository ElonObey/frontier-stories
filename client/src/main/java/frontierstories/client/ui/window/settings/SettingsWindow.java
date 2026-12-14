package frontierstories.client.ui.window.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.config.AudioSettings;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.config.GeneralSettings;
import frontierstories.client.config.GraphicsSettings;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputActions;
import frontierstories.client.localization.Localization;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.panel.TabPanel;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.client.ui.kit.window.ModalWindow;
import frontierstories.common.config.GameClockSettings;

import static frontierstories.client.localization.Localization.text;

public final class SettingsWindow extends ModalWindow {
    public SettingsWindow(UiStage stage) {
        super(stage, 560, text("menu.settings"));
        var tabs = new TabPanel(stage.theme());
        tabs.addTab(text("settings.general"), general());
        tabs.addTab(text("settings.interface"), interfacePage());
        tabs.addTab(text("settings.graphics"), graphics());
        tabs.addTab(text("settings.audio"), audio());
        tabs.addTab(text("settings.controls"), controls(new GameClockSettings()));
        content.add(tabs).grow().minHeight(400);
    }

    private Table general() {
        var general = new GeneralSettings();
        var page = new Table().top();
        row(page, text("settings.developerMode"), general.developerMode() ? text("ui.enabled") : text("ui.disabled"));
        return page;
    }

    private Table interfacePage() {
        var page = new Table().top();
        row(page, text("settings.language"), text("language.name"));
        row(page, text("settings.interfaceScale"), stage.scalePercent() + "%");
        return page;
    }

    private Table graphics() {
        var graphics = new GraphicsSettings();
        var page = new Table().top();
        String mode = switch (graphics.displayMode) {
            case WINDOWED -> text("graphics.windowed");
            case BORDERLESS -> text("graphics.borderless");
            case FULLSCREEN -> text("graphics.fullscreen");
        };
        row(page, text("graphics.displayMode"), mode);
        String resolution = graphics.displayMode == GraphicsSettings.DisplayMode.WINDOWED
            ? graphics.width + " x " + graphics.height
            : Gdx.graphics.getWidth() + " x " + Gdx.graphics.getHeight();
        row(page, text("graphics.resolution"), resolution);
        row(page, text("graphics.vsync"), graphics.vsync ? text("ui.enabled") : text("ui.disabled"));
        row(page, text("graphics.fpsLimit"), fpsLimit(graphics.fpsLimit));
        row(page, text("graphics.backgroundFpsLimit"), fpsLimit(graphics.backgroundFpsLimit));
        row(page, text("graphics.msaa"), graphics.msaa == 0 ? text("ui.off") : graphics.msaa + "x");
        row(page, text("graphics.backgroundAnimation"),
            graphics.backgroundAnimation ? text("ui.enabled") : text("ui.disabled"));
        return page;
    }

    private String fpsLimit(int limit) {
        return limit == 0 ? text("graphics.unlimited") : Integer.toString(limit);
    }

    private Table audio() {
        var audio = new AudioSettings();
        var page = new Table().top();
        row(page, text("settings.sound"), audio.enabled() ? text("ui.on") : text("ui.off"));
        row(page, text("settings.masterVolume"), audio.masterVolume() + "%");
        row(page, text("settings.musicVolume"), audio.musicVolume() + "%");
        return page;
    }

    private Table controls(GameClockSettings clock) {
        var page = new Table().top();
        var keys = new ControlSettings();
        binding(page, keys, text("controls.up"), InputActions.CAMERA_UP);
        binding(page, keys, text("controls.down"), InputActions.CAMERA_DOWN);
        binding(page, keys, text("controls.left"), InputActions.CAMERA_LEFT);
        binding(page, keys, text("controls.right"), InputActions.CAMERA_RIGHT);
        binding(page, keys, text("controls.boost"), InputActions.CAMERA_BOOST);
        binding(page, keys, text("controls.drag"), InputActions.CAMERA_DRAG);
        binding(page, keys, text("controls.zoomIn"), InputActions.CAMERA_ZOOM_IN);
        binding(page, keys, text("controls.zoomOut"), InputActions.CAMERA_ZOOM_OUT);
        binding(page, keys, text("controls.pause"), InputActions.TIME_PAUSE);
        for (float speed : clock.speeds) {
            binding(page, keys, Localization.format("controls.speed", Localization.speedLabel(speed)), InputActions.timeSpeed(speed));
        }
        row(page, text("controls.menu"), text("controls.escape"));
        return page;
    }

    private void binding(Table page, ControlSettings keys, String name, InputAction action) {
        var bindings = keys.optionalBindings(action.id().path());
        row(page, name, bindings.length == 0 ? text("controls.unbound") : String.join(",", bindings));
    }

    private void row(Table page, String name, Object value) {
        var theme = stage.theme();
        page.add(new UiLabel(name, theme.label, Align.left)).left().height(24).padLeft(8);
        page.add(new UiLabel(value.toString(), theme.label, Align.right)).expandX().right().padRight(8).row();
    }
}
