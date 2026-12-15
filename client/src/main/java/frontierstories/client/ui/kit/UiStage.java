package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Cursor.SystemCursor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import frontierstories.client.config.InterfaceSettings;
import frontierstories.client.ui.kit.window.ModalWindow;

public final class UiStage extends Stage {
    private final InterfaceSettings settings;
    private final UiTheme theme;

    public UiStage() {
        this(new InterfaceSettings());
    }

    private UiStage(InterfaceSettings settings) {
        this(settings, new UiTheme(settings));
    }

    private UiStage(InterfaceSettings settings, UiTheme theme) {
        super(viewport(settings.scalePercent()), new UiBatch(theme));
        this.settings = settings;
        this.theme = theme;
    }

    private static ScreenViewport viewport(int scalePercent) {
        var viewport = new ScreenViewport();
        viewport.setUnitsPerPixel(100f / scalePercent);
        return viewport;
    }

    @Override
    public boolean keyDown(int keycode) {
        boolean editing = getKeyboardFocus() instanceof TextField;
        return super.keyDown(keycode) || editing;
    }

    @Override
    public boolean touchDown(int x, int y, int pointer, int button) {
        if (getKeyboardFocus() instanceof TextField) setKeyboardFocus(null);
        return super.touchDown(x, y, pointer, button);
    }

    public InterfaceSettings settings() {
        return settings;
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
            window.layoutOnOpen();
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
        var actors = getActors();
        for (int i = actors.size - 1; i >= 0; i--) {
            if (actors.get(i) instanceof SelectBox.SelectBoxScrollPane<?> dropdown
                    && dropdown.getSelectBox().getList().isTouchable()) {
                dropdown.hide();
                return true;
            }
        }
        var window = topModal();
        if (window == null) return false;
        window.requestClose();
        return true;
    }

    @Override
    public void dispose() {
        theme.dispose();
        getBatch().dispose();
        super.dispose();
    }
}
