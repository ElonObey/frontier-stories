package frontierstories.client.ui.kit.text;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class UiLabel extends Label {
    public UiLabel(String text, LabelStyle style, int alignment) {
        super(text, style);
        setAlignment(alignment);
    }
}
