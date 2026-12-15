package frontierstories.client.ui.window.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.config.AudioSettings;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.config.GeneralSettings;
import frontierstories.client.config.GraphicsSettings;
import frontierstories.client.config.InterfaceSettings;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputActions;
import frontierstories.client.localization.Localization;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.panel.Divider;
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
        group(page, "settings.group.developer");
        row(page, text("settings.developerMode"), enabled(general.developerMode()));
        return page;
    }

    private Table interfacePage() {
        var page = new Table().top();
        var settings = stage.settings();
        group(page, "settings.group.preferences");
        row(page, text("settings.language"), text("language.name"));
        row(page, text("settings.interfaceScale"), settings.scalePercent() + "%");
        row(page, text("settings.interfaceOpacity"), settings.interfaceOpacityPercent() + "%");
        row(page, text("settings.textOpacity"), settings.textOpacityPercent() + "%");
        row(page, text("settings.showFps"), enabled(settings.showFps()));
        group(page, "settings.group.windows");
        row(page, text("settings.maxWindowSize"), settings.maxWindowSizePercent() + "%");
        row(page, text("settings.windowOpacity"), settings.windowOpacityPercent() + "%");
        row(page, text("settings.rememberWindowPositions"), enabled(settings.rememberWindowPositions()));
        row(page, text("settings.rememberWindowSizes"), enabled(settings.rememberWindowSizes()));
        group(page, "settings.palette");
        page.add(palette()).colspan(2).growX().padLeft(8).padRight(8);
        return page;
    }

    private Table palette() {
        var grid = new Table();
        var theme = stage.theme();
        int column = 0;
        for (String name : InterfaceSettings.PALETTE) {
            String hex = stage.settings().color(name);
            var entry = new Table();
            entry.add(new Image(theme.swatch(hex))).size(16).padRight(8);
            entry.add(new UiLabel(text("palette." + name), theme.label, Align.left)).expandX().left();
            entry.add(new UiLabel(hex, theme.label, Align.right)).padLeft(8);
            grid.add(entry).uniformX().growX().height(26).spaceRight(24);
            if (++column % 2 == 0) grid.row();
        }
        return grid;
    }

    private String enabled(boolean value) {
        return text(value ? "ui.enabled" : "ui.disabled");
    }

    private Table graphics() {
        var graphics = new GraphicsSettings();
        var page = new Table().top();
        String mode = switch (graphics.displayMode) {
            case WINDOWED -> text("graphics.windowed");
            case BORDERLESS -> text("graphics.borderless");
            case FULLSCREEN -> text("graphics.fullscreen");
        };
        group(page, "settings.group.display");
        row(page, text("graphics.displayMode"), mode);
        String resolution = graphics.displayMode == GraphicsSettings.DisplayMode.WINDOWED
            ? graphics.width + " x " + graphics.height
            : Gdx.graphics.getWidth() + " x " + Gdx.graphics.getHeight();
        row(page, text("graphics.resolution"), resolution);
        group(page, "settings.group.framerate");
        row(page, text("graphics.vsync"), enabled(graphics.vsync));
        row(page, text("graphics.fpsLimit"), fpsLimit(graphics.fpsLimit));
        row(page, text("graphics.backgroundFpsLimit"), fpsLimit(graphics.backgroundFpsLimit));
        group(page, "settings.group.rendering");
        row(page, text("graphics.msaa"), graphics.msaa == 0 ? text("ui.off") : graphics.msaa + "x");
        row(page, text("graphics.backgroundAnimation"),
            enabled(graphics.backgroundAnimation));
        return page;
    }

    private String fpsLimit(int limit) {
        return limit == 0 ? text("graphics.unlimited") : Integer.toString(limit);
    }

    private Table audio() {
        var audio = new AudioSettings();
        var page = new Table().top();
        group(page, "settings.group.playback");
        row(page, text("settings.sound"), audio.enabled() ? text("ui.on") : text("ui.off"));
        group(page, "settings.group.volume");
        row(page, text("settings.masterVolume"), audio.masterVolume() + "%");
        row(page, text("settings.musicVolume"), audio.musicVolume() + "%");
        return page;
    }

    private Table controls(GameClockSettings clock) {
        var page = new Table().top();
        var keys = new ControlSettings();
        group(page, "settings.group.camera");
        binding(page, keys, text("controls.up"), InputActions.CAMERA_UP);
        binding(page, keys, text("controls.down"), InputActions.CAMERA_DOWN);
        binding(page, keys, text("controls.left"), InputActions.CAMERA_LEFT);
        binding(page, keys, text("controls.right"), InputActions.CAMERA_RIGHT);
        binding(page, keys, text("controls.boost"), InputActions.CAMERA_BOOST);
        binding(page, keys, text("controls.drag"), InputActions.CAMERA_DRAG);
        binding(page, keys, text("controls.zoomIn"), InputActions.CAMERA_ZOOM_IN);
        binding(page, keys, text("controls.zoomOut"), InputActions.CAMERA_ZOOM_OUT);
        group(page, "settings.group.squad");
        binding(page, keys, text("controls.squadSelect"), InputActions.SQUAD_SELECT);
        binding(page, keys, text("controls.squadMove"), InputActions.SQUAD_MOVE);
        binding(page, keys, text("controls.squadPrevious"), InputActions.SQUAD_PREVIOUS);
        binding(page, keys, text("controls.squadNext"), InputActions.SQUAD_NEXT);
        squadShortcut(page, keys, "controls.previousSquad", InputActions.SQUAD_PREVIOUS);
        squadShortcut(page, keys, "controls.nextSquad", InputActions.SQUAD_NEXT);
        binding(page, keys, text("controls.squadAll"), InputActions.SQUAD_ALL);
        binding(page, keys, text("controls.squadMulti"), InputActions.SQUAD_MULTI);
        for (int i = 0; i < InputActions.SQUAD_MEMBERS.size(); i++) {
            binding(page, keys, Localization.format("controls.squadMember", Integer.toString(i + 1)),
                InputActions.SQUAD_MEMBERS.get(i));
        }
        group(page, "settings.group.time");
        binding(page, keys, text("controls.pause"), InputActions.TIME_PAUSE);
        for (float speed : clock.speeds) {
            binding(page, keys, Localization.format("controls.speed", Localization.speedLabel(speed)), InputActions.timeSpeed(speed));
        }
        group(page, "settings.group.interface");
        row(page, text("controls.menu"), text("controls.escape"));
        return page;
    }

    private void squadShortcut(Table page, ControlSettings keys, String label, InputAction action) {
        var modifiers = String.join(",", keys.bindings(InputActions.SQUAD_SWITCH.id().path()));
        if (modifiers.replace(" ", "").equals("L-Shift,R-Shift")) modifiers = "Shift";
        row(page, text(label), modifiers + " + " + String.join(",", keys.bindings(action.id().path())));
    }

    private void binding(Table page, ControlSettings keys, String name, InputAction action) {
        var bindings = keys.optionalBindings(action.id().path());
        row(page, name, bindings.length == 0 ? text("controls.unbound") : String.join(",", bindings));
    }

    private void group(Table page, String titleKey) {
        var theme = stage.theme();
        var heading = new Table();
        heading.add(new UiLabel(text(titleKey), theme.title, Align.left)).padRight(10);
        heading.add(new Divider(theme)).growX().height(1);
        page.add(heading).colspan(2).growX().pad(0, 8, 4, 8).spaceTop(10).row();
    }

    private void row(Table page, String name, Object value) {
        var theme = stage.theme();
        page.add(new UiLabel(name, theme.label, Align.left)).left().height(24).padLeft(8);
        page.add(new UiLabel(value.toString(), theme.label, Align.right)).expandX().right().padRight(8).row();
    }
}
