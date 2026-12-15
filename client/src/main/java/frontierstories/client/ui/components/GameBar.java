package frontierstories.client.ui.components;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.input.DeveloperInput;
import frontierstories.client.input.SquadSelection;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;
import frontierstories.client.ui.window.DeveloperWindow;
import frontierstories.client.ui.window.SquadsWindow;
import frontierstories.client.ui.window.UnitInfoWindow;

import static frontierstories.client.localization.Localization.text;

public final class GameBar extends Table {
    private final UnitInfoWindow info;
    private final UiButton infoButton;

    public GameBar(UiStage stage, SquadSelection selection, DeveloperInput developer, Runnable openMenu) {
        var theme = stage.theme();
        info = new UnitInfoWindow(stage, selection);
        infoButton = new UiButton(text("unit.info"), theme.primary, info::open);
        infoButton.setDisabled(!info.available());
        pad(0, 12, 12, 12);
        defaults().size(100, 34).space(6);
        add(infoButton);
        var squads = new SquadsWindow(stage, selection);
        add(new UiButton(text("squads.title"), theme.primary, squads::open));
        if (developer != null) {
            var window = new DeveloperWindow(stage, developer);
            add(new UiButton(text("developer.title"), theme.primary, window::open)).width(120);
        }
        add().expandX().width(0);
        add(new UiButton(text("menu.title"), theme.primary, openMenu));
    }

    @Override
    public void act(float delta) {
        infoButton.setDisabled(!info.available());
        super.act(delta);
    }
}
