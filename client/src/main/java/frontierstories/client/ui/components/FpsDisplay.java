package frontierstories.client.ui.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.text.UiLabel;

public final class FpsDisplay extends UiLabel {
    private int displayedFps = -1;

    public FpsDisplay(UiTheme theme) {
        super("", theme.label, Align.left);
        setTouchable(Touchable.disabled);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        int fps = Gdx.graphics.getFramesPerSecond();
        if (fps != displayedFps) {
            displayedFps = fps;
            setText(fps);
        }
    }
}
