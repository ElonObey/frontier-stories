package frontierstories.client.ui.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import frontierstories.common.simulation.GameClock;

import java.util.Locale;

public final class TimeDisplay extends Label {
    public TimeDisplay(BitmapFont font) {
        super("", new LabelStyle(font, Color.valueOf("e1ebff")));
        setAlignment(Align.right);
    }

    public void setDate(GameClock.Date current) {
        setText(String.format(Locale.ROOT, "%d  /  %s  /  Day %d  /  %02d:%02d",
            current.year(), current.season(), current.day(), current.hour(), current.minute()));
    }
}
