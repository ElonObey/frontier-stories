package frontierstories.client.ui.window.settings;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.config.AudioSettings;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.config.GeneralSettings;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputActions;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.panel.TabPanel;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.client.ui.kit.window.ModalWindow;
import frontierstories.common.config.GameClockSettings;

public final class SettingsWindow extends ModalWindow {
    public SettingsWindow(UiStage stage) {
        super(stage, 560, "SETTINGS");
        var tabs = new TabPanel(stage.theme());
        tabs.addTab("GENERAL", general());
        tabs.addTab("INTERFACE", interfacePage());
        tabs.addTab("GRAPHICS", new Table());
        tabs.addTab("AUDIO", audio());
        tabs.addTab("CONTROLS", controls(new GameClockSettings()));
        content.add(tabs).grow().minHeight(400);
    }

    private Table general() {
        var general = new GeneralSettings();
        var page = new Table().top();
        row(page, "Developer mode", general.developerMode() ? "Enabled" : "Disabled");
        return page;
    }

    private Table interfacePage() {
        var page = new Table().top();
        row(page, "Interface size", stage.scalePercent() + "%");
        return page;
    }

    private Table audio() {
        var audio = new AudioSettings();
        var page = new Table().top();
        row(page, "Audio", audio.enabled() ? "On" : "Off");
        row(page, "Master volume", audio.masterVolume() + "%");
        row(page, "Music volume", audio.musicVolume() + "%");
        return page;
    }

    private Table controls(GameClockSettings clock) {
        var page = new Table().top();
        var keys = new ControlSettings();
        binding(page, keys, "Move up", InputActions.CAMERA_UP);
        binding(page, keys, "Move down", InputActions.CAMERA_DOWN);
        binding(page, keys, "Move left", InputActions.CAMERA_LEFT);
        binding(page, keys, "Move right", InputActions.CAMERA_RIGHT);
        binding(page, keys, "Camera boost", InputActions.CAMERA_BOOST);
        binding(page, keys, "Drag camera", InputActions.CAMERA_DRAG);
        binding(page, keys, "Zoom in", InputActions.CAMERA_ZOOM_IN);
        binding(page, keys, "Zoom out", InputActions.CAMERA_ZOOM_OUT);
        binding(page, keys, "Pause", InputActions.TIME_PAUSE);
        for (float speed : clock.speeds) {
            binding(page, keys, "Speed " + speed + "x", InputActions.timeSpeed(speed));
        }
        row(page, "Menu", "Esc");
        return page;
    }

    private void binding(Table page, ControlSettings keys, String name, InputAction action) {
        var bindings = keys.optionalBindings(action.id().path());
        row(page, name, bindings.length == 0 ? "Unbound" : String.join(",", bindings));
    }

    private void row(Table page, String name, Object value) {
        var theme = stage.theme();
        page.add(new UiLabel(name, theme.label, Align.left)).left().height(24).padLeft(8);
        page.add(new UiLabel(value.toString(), theme.label, Align.right)).expandX().right().padRight(8).row();
    }
}
