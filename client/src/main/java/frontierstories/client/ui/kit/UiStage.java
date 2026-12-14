package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor.SystemCursor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import frontierstories.client.ui.kit.window.ModalWindow;

public final class UiStage extends Stage {
    private final UiTheme theme = new UiTheme();
    private ModalWindow modal;

    public UiStage() {
        super(new ScreenViewport());
    }

    public UiTheme theme() {
        return theme;
    }

    public boolean hasModal() {
        return modal != null;
    }

    public void showModal(ModalWindow window) {
        if (modal != null) {
            modal.remove();
            Gdx.graphics.setSystemCursor(SystemCursor.Arrow);
        }
        modal = window;
        if (window != null) {
            cancelTouchFocus();
            addActor(window);
            window.fitToStage();
            setKeyboardFocus(window);
        }
    }

    public void resize(int width, int height) {
        getViewport().update(width, height, true);
        if (modal != null) modal.fitToStage();
    }

    public void closeModal() {
        if (modal != null) modal.requestClose();
    }

    @Override
    public void dispose() {
        theme.dispose();
        super.dispose();
    }
}
