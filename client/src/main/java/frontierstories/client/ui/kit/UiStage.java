package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor.SystemCursor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import frontierstories.client.config.InterfaceSettings;
import frontierstories.client.ui.kit.window.ModalWindow;

public final class UiStage extends Stage {
    private final int scalePercent;
    private final UiTheme theme = new UiTheme();

    public UiStage() {
        this(new InterfaceSettings().scalePercent());
    }

    private UiStage(int scalePercent) {
        super(viewport(scalePercent));
        this.scalePercent = scalePercent;
    }

    private static ScreenViewport viewport(int scalePercent) {
        var viewport = new ScreenViewport();
        viewport.setUnitsPerPixel(100f / scalePercent);
        return viewport;
    }

    public int scalePercent() {
        return scalePercent;
    }

    public UiTheme theme() {
        return theme;
    }

    private ModalWindow topModal() {
        var actors = getActors();
        for (int i = actors.size - 1; i >= 0; i--) {
            if (actors.get(i) instanceof ModalWindow window) return window;
        }
        return null;
    }

    public void showModal(ModalWindow window) {
        if (window.getStage() != this) {
            addActor(window);
            window.fitToStage();
        }
        window.toFront();
        setKeyboardFocus(window);
    }

    public void dismissModal(ModalWindow window) {
        if (window.getStage() != this) return;
        window.remove();
        Gdx.graphics.setSystemCursor(SystemCursor.Arrow);
        if (getKeyboardFocus() == null) setKeyboardFocus(topModal());
    }

    public void resize(int width, int height) {
        getViewport().update(width, height, true);
        for (var actor : getActors()) {
            if (actor instanceof ModalWindow window) window.fitToStage();
        }
    }

    public boolean closeTopModal() {
        var window = topModal();
        if (window == null) return false;
        window.requestClose();
        return true;
    }

    @Override
    public void dispose() {
        theme.dispose();
        super.dispose();
    }
}
