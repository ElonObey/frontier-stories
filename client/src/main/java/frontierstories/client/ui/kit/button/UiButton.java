package frontierstories.client.ui.kit.button;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

public final class UiButton extends TextButton {
    public UiButton(String text, TextButtonStyle style, Runnable action) {
        super(text, style);
        if (action == null) {
            setDisabled(true);
            setTouchable(Touchable.disabled);
            return;
        }
        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!isDisabled()) action.run();
            }
        });
    }
}
