package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.kit.button.UiButton;
import frontierstories.client.ui.kit.panel.Divider;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.client.ui.kit.window.ConfirmationWindow;
import frontierstories.client.ui.window.settings.SettingsWindow;

import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.ThreadLocalRandom;

import static frontierstories.client.localization.Localization.text;

public final class MainMenuScreen extends Screen {
    private static final List<String> BACKGROUNDS = List.of(
        "background-00.png", "background-01.png", "background-02.png"
    );

    private final Image background = new Image();
    private Texture backgroundTexture;
    private final UiStage stage = new UiStage();
    private final BitmapFont heading = titleFont();
    private final InputMultiplexer input = new InputMultiplexer();
    private InputProcessor previousInput;
    private SettingsWindow settings;

    public MainMenuScreen(Runnable startGame) {
        background.setFillParent(true);
        background.setScaling(Scaling.fill);
        background.setTouchable(Touchable.disabled);
        stage.addActor(background);

        var theme = stage.theme();
        var quit = new ConfirmationWindow(stage, text("menu.confirmQuit"), text("menu.quit"), () -> Gdx.app.exit());
        var buttons = new Table();
        buttons.pad(14);
        buttons.defaults().width(240).height(36).space(5);
        buttons.add(new UiButton(text("menu.newGame"), theme.primary,
            () -> Gdx.app.postRunnable(startGame))).height(42).row();
        buttons.add(new UiButton(text("menu.continue"), theme.primary, null)).row();
        buttons.add(new UiButton(text("menu.loadGame"), theme.primary, null)).row();
        buttons.add(new Divider(theme)).height(1).space(10).row();
        buttons.add(new UiButton(text("menu.settings"), theme.primary, this::openSettings)).row();
        buttons.add(new UiButton(text("menu.guide"), theme.primary, null)).row();
        buttons.add(new UiButton(text("menu.credits"), theme.primary, null)).row();
        buttons.add(new UiButton(text("menu.changelog"), theme.primary, null)).row();
        buttons.add(new Divider(theme)).height(1).space(10).row();
        buttons.add(new UiButton(text("menu.quit"), theme.danger, quit::open));

        var layout = new Table();
        layout.pad(24, 40, 24, 40);
        var title = new UiLabel(text("menu.gameTitle"), new Label.LabelStyle(heading, theme.label.fontColor), Align.left);
        layout.add(title).colspan(2).left().padBottom(12).row();
        layout.add().expand();
        layout.add(buttons).right().row();
        String version = ResourceBundle.getBundle("build-info").getString("version");
        layout.add(new UiLabel("v" + version, theme.title, Align.right)).colspan(2).right().padTop(12);

        var scroll = new ScrollPane(layout, theme.scrollPane);
        scroll.setFillParent(true);
        scroll.setFadeScrollBars(false);
        scroll.setOverscroll(false, false);
        scroll.setScrollingDisabled(true, false);
        stage.addActor(scroll);
        input.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode != Input.Keys.ESCAPE) return false;
                if (!stage.closeTopModal()) quit.open();
                return true;
            }
        });
        input.addProcessor(stage);
    }

    private void openSettings() {
        if (settings == null) settings = new SettingsWindow(stage);
        settings.open();
    }

    private static BitmapFont titleFont() {
        var generator = new FreeTypeFontGenerator(Gdx.files.classpath("assets/fonts/oswald/Oswald.ttf"));
        try {
            var params = new FreeTypeFontGenerator.FreeTypeFontParameter();
            params.size = 48;
            params.characters = text("menu.gameTitle");
            return generator.generateFont(params);
        } finally {
            generator.dispose();
        }
    }

    @Override
    public void show() {
        String file = BACKGROUNDS.get(ThreadLocalRandom.current().nextInt(BACKGROUNDS.size()));
        backgroundTexture = new Texture(Gdx.files.classpath("assets/backgrounds/" + file));
        backgroundTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        background.setDrawable(new TextureRegionDrawable(backgroundTexture));
        previousInput = Gdx.input.getInputProcessor();
        Gdx.input.setInputProcessor(input);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == input) Gdx.input.setInputProcessor(previousInput);
        if (backgroundTexture != null) {
            background.setDrawable(null);
            backgroundTexture.dispose();
            backgroundTexture = null;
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
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        hide();
        stage.dispose();
        heading.dispose();
    }
}
