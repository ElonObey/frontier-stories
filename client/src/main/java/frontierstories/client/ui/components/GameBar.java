package frontierstories.client.ui.components;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.button.UiButton;

import static frontierstories.client.localization.Localization.text;

public final class GameBar extends Table {
    public GameBar(UiTheme theme, Runnable openMenu) {
        right().pad(0, 12, 12, 12);
        defaults().size(100, 34).space(6);
        add(new UiButton(text("menu.title"), theme.primary, openMenu));
    }
}
