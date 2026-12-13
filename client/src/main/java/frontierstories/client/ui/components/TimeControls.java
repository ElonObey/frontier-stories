package frontierstories.client.ui.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

import java.util.List;
import java.util.function.Consumer;

public final class TimeControls extends Table {
    private final List<Float> speeds;
    private final TextButton[] buttons;

    public TimeControls(BitmapFont font, List<Float> speeds, Consumer<Float> onSpeedSelected) {
        this.speeds = List.copyOf(speeds);
        buttons = new TextButton[speeds.size()];
        for (int i = 0; i < buttons.length; i++) {
            float speed = speeds.get(i);
            var style = new TextButton.TextButtonStyle();
            style.font = font;
            style.fontColor = Color.valueOf("abb9cb");
            style.overFontColor = Color.WHITE;
            style.downFontColor = Color.valueOf("70abbf");
            style.checkedFontColor = Color.valueOf(speed == 0 ? "ffbd76" : "83e5ff");
            String label = Float.toString(speed).replaceFirst("\\.0$", "") + "x";
            var button = new TextButton(label, style);
            button.getLabel().setAlignment(Align.right);
            button.setProgrammaticChangeEvents(false);
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onSpeedSelected.accept(speed);
                }
            });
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
