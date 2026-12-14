package frontierstories.client.ui.components;

import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.common.simulation.GameClock;

import java.util.Locale;

public final class TimeDisplay extends UiLabel {
    public TimeDisplay(UiTheme theme) {
        super("", theme.label, Align.right);
    }

    public void setDate(GameClock.Date current) {
        setText(String.format(Locale.ROOT, "%d  /  %s  /  Day %d  /  %02d:%02d",
            current.year(), current.season(), current.day(), current.hour(), current.minute()));
    }
}
