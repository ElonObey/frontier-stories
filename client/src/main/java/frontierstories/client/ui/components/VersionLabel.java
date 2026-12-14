package frontierstories.client.ui.components;

import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.text.UiLabel;

import java.util.ResourceBundle;

public final class VersionLabel extends UiLabel {
    public VersionLabel(UiTheme theme) {
        super("v" + ResourceBundle.getBundle("build-info").getString("version"), theme.title, Align.right);
    }
}
