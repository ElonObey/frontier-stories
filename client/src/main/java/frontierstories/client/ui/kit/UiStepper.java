package frontierstories.client.ui.kit;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.button.UiButton;

import java.util.function.IntConsumer;

public final class UiStepper extends Table {
    public UiStepper(UiTheme theme, TextField field, IntConsumer step) {
        field.setAlignment(Align.center);
        add(field).minWidth(0).growX().height(32);
        add(new UiButton("-", theme.primary, () -> step.accept(-1))).size(32).spaceLeft(6);
        add(new UiButton("+", theme.primary, () -> step.accept(1))).size(32).padLeft(6);
    }

    public UiStepper(UiTheme theme, TextField field, int min, int max) {
        this(theme, field, delta -> {
            long value = field.getText().isEmpty() ? 0 : Long.parseLong(field.getText());
            field.setText(Long.toString(Math.max(min, Math.min(max, value + delta))));
        });
    }
}
