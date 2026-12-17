package frontierstories.client.ui.components;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.localization.Localization;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.common.simulation.GameClock;

public final class TimeDisplay extends Table {
    private final UiLabel year;

    private final UiLabel season;

    private final UiLabel day;

    private final UiLabel time;

    public TimeDisplay(UiTheme theme) {
        setBackground(theme.panel);
        pad(5, 11, 5, 11);
        year = new UiLabel("", theme.label, Align.left);
        season = new UiLabel("", theme.label, Align.right);
        day = new UiLabel("", theme.label, Align.left);
        time = new UiLabel("", theme.clockTime, Align.right);

        defaults().height(20).growX();
        columnDefaults(0).minWidth(46).spaceRight(12);
        columnDefaults(1).minWidth(92);
        add(year);
        add(season).row();
        add(day);
        add(time);
    }

    public void setDate(GameClock.Date current) {
        year.setText(Long.toString(current.year()));
        season.setText(Localization.seasonName(current.season()));
        day.setText(Localization.format("time.day", current.day()));
        time.setText(Localization.format("time.clock", current.hour(), current.minute()));
    }
}
