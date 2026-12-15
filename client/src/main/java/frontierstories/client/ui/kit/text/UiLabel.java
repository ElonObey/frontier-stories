package frontierstories.client.ui.kit.text;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class UiLabel extends Label {
    public UiLabel(String text, LabelStyle style, int alignment) {
        super(text, style);
        setAlignment(alignment);
    }

    @Override
    public final void setFontScale(float scale) {
        setFontScale(scale, scale);
    }

    @Override
    public final void setFontScale(float x, float y) {
        if (x != 1f || y != 1f) {
            throw new IllegalArgumentException("Use a UI font style at the required pixel size");
        }
    }

    @Override
    public final void setFontScaleX(float scale) {
        setFontScale(scale, 1f);
    }

    @Override
    public final void setFontScaleY(float scale) {
        setFontScale(1f, scale);
    }
}
