package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import frontierstories.client.config.SessionSettings;
import frontierstories.client.ui.components.VersionLabel;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.text.UiLabel;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static frontierstories.client.localization.Localization.text;

public final class LoadingScreen extends Screen {
    public enum Target { MENU, GAME }

    private static final float PROGRESS_DURATION = 0.65f;

    private static final float BACKGROUND_ALPHA = 0.55f;

    private final UiStage stage;

    private final Image background = new Image();

    private final String backgroundPath;

    private final Target target;

    private final Table footer = new Table();

    private final BitmapFont heading;

    private final AssetManager assets;

    private final Function<AssetManager, Supplier<Screen>> queue;

    private final Consumer<Screen> finish;

    private final String status = text("loading.status");

    private final UiLabel message;

    private final UiLabel percent;

    private final ProgressBar bar;

    private Supplier<Screen> destination;

    private float elapsed;

    private float progress;

    private float fade;

    private boolean failed;

    public LoadingScreen(SessionSettings session, Target target, String backgroundPath, AssetManager assets,
                         Function<AssetManager, Supplier<Screen>> queue,
                         Consumer<Screen> finish) {
        stage = new UiStage(session);
        heading = stage.theme().titleFont(text("menu.gameTitle"));
        this.target = target;
        this.backgroundPath = backgroundPath;
        this.assets = assets;
        this.queue = queue;
        this.finish = finish;

        var theme = stage.theme();
        background.setFillParent(true);
        background.setScaling(Scaling.fill);
        background.getColor().a = BACKGROUND_ALPHA;
        stage.addActor(background);

        var layout = new Table();
        layout.setFillParent(true);
        layout.pad(24, 40, 24, 40);
        var title = new UiLabel(text("menu.gameTitle"), new Label.LabelStyle(heading, theme.label.fontColor), Align.left);
        layout.add(title).colspan(2).expandY().top().left().row();


        message = new UiLabel(status, theme.label, Align.left);
        percent = new UiLabel("0%", theme.label, Align.right);
        footer.add(message).expandX().left();
        footer.add(percent).right().row();
        bar = new ProgressBar(0, 100, 0.1f, false, theme.progress);
        footer.add(bar).colspan(2).growX().height(8).padTop(10);
        layout.add(footer).left().prefWidth(500).growX().maxWidth(500);
        layout.add(new VersionLabel(theme)).bottom().right().padLeft(16);
        stage.addActor(layout);
    }

    private void updateLoading(float delta) {
        if (failed) {
            if (!Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) return;
            failed = false;
            destination = null;
            message.setText(status);
            elapsed = 0;
            progress = 0;
            percent.setText("0%");
        }
        try {
            if (destination == null) {
                background.setDrawable(null);
                assets.clear();
                assets.load(backgroundPath, Texture.class);
                destination = queue.apply(assets);
                return;
            }
            boolean ready = assets.update(4);
            if (background.getDrawable() == null && assets.isLoaded(backgroundPath)) {
                var texture = assets.get(backgroundPath, Texture.class);
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                background.setDrawable(new TextureRegionDrawable(texture));
            }
            if (background.getDrawable() == null) return;
            elapsed += delta;
            float limit = ready ? 1f : Math.min(0.99f, assets.getProgress());
            progress = Math.max(progress, Math.min(limit, progress + delta / PROGRESS_DURATION));
            bar.setValue(progress * 100);
            percent.setText((int) (progress * 100) + "%");
            if (progress >= 1f) fade += delta;
        } catch (RuntimeException error) {
            failed = true;
            Gdx.app.error("Loading", status, error);
            message.setText(text("loading.failed"));
            percent.setText("");
            bar.setValue(0);
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (width > 0 && height > 0) stage.resize(width, height);
    }

    @Override
    public void render(float delta) {
        super.render(delta);
        updateLoading(Math.min(delta, 1f / 30f));
        float reveal = Interpolation.smooth.apply(Math.min(1, elapsed / FADE_DURATION));
        float exit = Interpolation.smooth.apply(Math.min(1, fade / FADE_DURATION));
        stage.getRoot().getColor().a = failed || hasPreviousFrame() ? 1 : reveal;
        if (target == Target.MENU) {
            background.getColor().a = MathUtils.lerp(BACKGROUND_ALPHA, 1, exit);
            footer.getColor().a = 1 - exit;
        }
        boolean visible = failed || background.getDrawable() != null;
        drawStage(stage, visible ? delta : 0);
        if (target == Target.GAME && progress >= 1f) {
            var game = destination.get();
            game.capturePreviousFrame();
            finish.accept(game);
        } else if (target == Target.MENU && fade >= FADE_DURATION) {
            finish.accept(destination.get());
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        stage.dispose();
        heading.dispose();
    }
}
