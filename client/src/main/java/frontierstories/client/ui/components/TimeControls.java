package frontierstories.client.ui.components;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.button.UiButton;

import java.util.List;
import java.util.function.Consumer;

public final class TimeControls extends Table {
    private final List<Float> speeds;
    private final UiButton[] buttons;

    public TimeControls(UiTheme theme, List<Float> speeds, Consumer<Float> onSpeedSelected) {
        this.speeds = List.copyOf(speeds);
        buttons = new UiButton[speeds.size()];
        for (int i = 0; i < buttons.length; i++) {
            float speed = speeds.get(i);
            var style = speed == 0 ? theme.warning : theme.accent;
            String label = Float.toString(speed).replaceFirst("\\.0$", "") + "x";
            var button = new UiButton(label, style, () -> onSpeedSelected.accept(speed));
            button.getLabel().setAlignment(Align.right);
            button.setProgrammaticChangeEvents(false);
            buttons[i] = button;
            add(button).size(44, 30);
        }
    }

    public void setSpeed(float speed) {
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setChecked(speeds.get(i) == speed);
        }
    }
}
