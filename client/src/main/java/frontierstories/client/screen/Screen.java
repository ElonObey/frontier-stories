package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.GLOnlyTextureData;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import frontierstories.client.config.DisplaySettings;
import frontierstories.client.ui.kit.UiStage;

public abstract class Screen extends ScreenAdapter {
    protected static final float FADE_DURATION = 0.32f;

    private final ExtendViewport viewport;

    private Texture previousFrame;

    private float transitionTime;

    protected Screen() {
        var settings = new DisplaySettings();
        var camera = new OrthographicCamera();
        camera.setToOrtho(true, settings.viewportWidth(), settings.viewportHeight());
        camera.position.setZero();
        camera.update();
        viewport = new ExtendViewport(settings.viewportWidth(), settings.viewportHeight(), camera);
    }

    // Capture before the buffer swap so the outgoing screen can release its assets.
    public final void capturePreviousFrame() {
        int width = Gdx.graphics.getBackBufferWidth();
        int height = Gdx.graphics.getBackBufferHeight();
        if (width <= 0 || height <= 0) return;
        previousFrame = new Texture(new GLOnlyTextureData(width, height, 0,
            GL20.GL_RGB, GL20.GL_RGB, GL20.GL_UNSIGNED_BYTE));
        previousFrame.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        previousFrame.bind();
        Gdx.gl.glCopyTexSubImage2D(GL20.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
    }

    protected final boolean hasPreviousFrame() {
        return previousFrame != null;
    }

    protected void drawStage(UiStage stage, float delta) {
        float step = Math.min(delta, 1f / 30f);
        stage.getViewport().apply();
        stage.act(step);
        stage.draw();
        if (previousFrame == null) return;

        transitionTime = Math.min(transitionTime + step, FADE_DURATION);
        float opacity = 1 - Interpolation.smooth.apply(transitionTime / FADE_DURATION);
        var batch = stage.getBatch();
        batch.begin();
        batch.setColor(1, 1, 1, opacity);
        // Framebuffer pixels start at the bottom, unlike a loaded image.
        batch.draw(previousFrame, 0, 0, stage.getWidth(), stage.getHeight(), 0, 0, 1, 1);
        batch.setColor(1, 1, 1, 1);
        batch.end();
        if (transitionTime >= FADE_DURATION) releasePreviousFrame();
    }

    private void releasePreviousFrame() {
        if (previousFrame != null) {
            previousFrame.dispose();
            previousFrame = null;
        }
    }

    @Override
    public void dispose() {
        releasePreviousFrame();
    }

    protected Viewport viewport() {
        return viewport;
    }

    @Override
    public void resize(int width, int height) {
        if (width > 0 && height > 0) {
            viewport.update(width, height, false);
        }
    }

    @Override
    public void render(float delta) {
        viewport.apply();
        ScreenUtils.clear(0f, 0f, 0f, 1f);
    }
}
