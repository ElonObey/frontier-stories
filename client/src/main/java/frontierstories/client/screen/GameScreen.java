package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.audio.AudioService;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputService;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationPipeline;
import frontierstories.client.presentation.systems.background.SpaceBackdropSystem;
import frontierstories.client.presentation.systems.background.render.SpaceBackdrop;
import frontierstories.client.presentation.systems.camera.CameraControlSystem;
import frontierstories.client.presentation.systems.sprites.BodySpriteSystem;
import frontierstories.client.presentation.systems.sprites.SpriteRenderSystem;
import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.client.presentation.systems.time.GameTimeSystem;
import frontierstories.client.ui.components.FpsDisplay;
import frontierstories.client.ui.components.GameBar;
import frontierstories.client.ui.components.SquadBar;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.window.PauseMenu;
import frontierstories.common.ecs.EntityRegistry;
import frontierstories.common.event.EventBus;
import frontierstories.common.simulation.GameClock;

import java.util.UUID;

public abstract class GameScreen extends Screen {
    private final EventBus events = new EventBus();
    private final GameClock clock;
    private final EntityRegistry entityRegistry = new EntityRegistry();
    private final ControlSettings controls = new ControlSettings();
    private final InputService input = new InputService(controls);
    private final InputMultiplexer processors = new InputMultiplexer();
    private InputProcessor previousInput;
    private final AudioService audioService;
    private final Runnable returnToMenu;
    private final SpaceBackdrop backdrop;
    private final SpriteRegistry sprites;
    private final UUID localPlayerId;
    private UiStage stage;
    private PauseMenu pauseMenu;
    private PresentationPipeline presentation;

    protected GameScreen(AudioService audioService, GameClock clock, Runnable returnToMenu,
                         SpaceBackdrop backdrop, SpriteRegistry sprites, UUID localPlayerId) {
        this.localPlayerId = localPlayerId;
        this.returnToMenu = returnToMenu;
        this.backdrop = backdrop;
        this.sprites = sprites;
        this.clock = clock;
        this.audioService = audioService;
    }

    protected void registerOptionalAction(InputAction action) {
        input.register(action, controls.optionalBindings(action.id().path()));
    }

    protected UUID localPlayerId() {
        return localPlayerId;
    }

    protected GameClock clock() {
        return clock;
    }

    protected void updateGame(InputService input, float delta) {
    }

    protected EntityRegistry entityRegistry() {
        return entityRegistry;
    }

    protected EventBus events() {
        return events;
    }

    private void registerPresentationSystems(PresentationPipeline presentation, PresentationContext context) {
        presentation.addSystem(new CameraControlSystem(context));
        presentation.addSystem(new SpaceBackdropSystem(context, clock, backdrop));
        presentation.addSystem(new BodySpriteSystem(context));
        presentation.addSystem(new SpriteRenderSystem(context, sprites));
        var time = new GameTimeSystem(context, clock);
        presentation.addSystem(time);

        var hud = new Table();
        hud.setFillParent(true);
        hud.bottom();
        var squad = new SquadBar(stage.theme(), entityRegistry, localPlayerId, sprites, viewport().getCamera(), input);
        var list = new ScrollPane(squad, stage.theme().scrollPane);
        list.setScrollingDisabled(true, false);
        list.setFadeScrollBars(false);
        list.setOverscroll(false, false);
        hud.add(list).minHeight(0).expandY().top().left().pad(12, 12, 6, 0);
        var right = new Table();
        if (stage.settings().showFps()) {
            right.add(new FpsDisplay(stage.theme())).top().right().padTop(12).row();
        }
        right.add(time.panel()).expand().bottom().right().padBottom(6);
        hud.add(right).grow().padRight(12).row();
        hud.add(new GameBar(stage.theme(), pauseMenu::open)).colspan(2).growX();
        stage.addActor(hud);
    }

    @Override
    public void show() {
        if (stage == null) {
            stage = new UiStage();
            pauseMenu = new PauseMenu(stage, returnToMenu);
        }
        if (Gdx.input.getInputProcessor() != processors) {
            previousInput = Gdx.input.getInputProcessor();
            processors.clear();
            processors.addProcessor(new InputAdapter() {
                @Override
                public boolean keyDown(int keycode) {
                    if (keycode != Input.Keys.ESCAPE) return false;
                    if (!stage.closeTopModal()) pauseMenu.open();
                    return true;
                }
            });
            if (previousInput != null) {
                processors.addProcessor(previousInput);
            }
            processors.addProcessor(stage);
            processors.addProcessor(input);
            Gdx.input.setInputProcessor(processors);
        }
        if (presentation == null) {
            try {
                var context = new PresentationContext(entityRegistry, events, viewport(), audioService, input, stage);
                presentation = new PresentationPipeline(context);
                registerPresentationSystems(presentation, context);
            } catch (RuntimeException exception) {
                try {
                    dispose();
                } catch (RuntimeException cleanupFailure) {
                    if (cleanupFailure != exception) {
                        exception.addSuppressed(cleanupFailure);
                    }
                }
                throw exception;
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (stage != null && width > 0 && height > 0) {
            stage.resize(width, height);
        }
    }

    @Override
    public void render(float delta) {
        input.beginFrame(Gdx.input);
        try {
            updateGame(input, delta);
            events.dispatch();
            super.render(delta);
            presentation.update(delta);
            drawStage(stage, delta);
        } finally {
            input.endFrame();
        }
    }

    @Override
    public void pause() {
        input.reset();
    }

    @Override
    public void hide() {
        detachInput();
    }

    private void detachInput() {
        if (Gdx.input.getInputProcessor() == processors) {
            Gdx.input.setInputProcessor(previousInput);
        }
        processors.clear();
        previousInput = null;
        input.reset();
    }

    @Override
    public void dispose() {
        detachInput();
        try {
            if (presentation != null) {
                presentation.dispose();
            }
        } finally {
            presentation = null;
            if (stage != null) {
                pauseMenu = null;
                stage.dispose();
                stage = null;
            }
            entityRegistry.clear();
            events.clear();
            super.dispose();
        }
    }
}
