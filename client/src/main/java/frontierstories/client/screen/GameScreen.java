package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.audio.AudioService;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.config.GeneralSettings;
import frontierstories.client.input.DeveloperInput;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputService;
import frontierstories.client.input.SquadInput;
import frontierstories.client.input.SquadSelection;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationPipeline;
import frontierstories.client.presentation.systems.background.SpaceBackdropSystem;
import frontierstories.client.presentation.systems.background.render.SpaceBackdrop;
import frontierstories.client.presentation.systems.camera.CameraControlSystem;
import frontierstories.client.presentation.systems.movement.RouteRenderSystem;
import frontierstories.client.presentation.systems.sprites.BodySpriteSystem;
import frontierstories.client.presentation.systems.sprites.SpriteRenderSystem;
import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.client.presentation.systems.time.GameTimeSystem;
import frontierstories.client.ui.components.FpsDisplay;
import frontierstories.client.ui.components.GameBar;
import frontierstories.client.ui.components.SelectionOverlay;
import frontierstories.client.ui.components.SquadBar;
import frontierstories.client.ui.components.SquadTabs;
import frontierstories.client.ui.kit.UiStage;
import frontierstories.client.ui.window.DeveloperWindow;
import frontierstories.client.ui.window.EntityEditorWindow;
import frontierstories.client.ui.window.PauseMenu;
import frontierstories.common.ecs.EntityRegistry;
import frontierstories.common.event.EventBus;
import frontierstories.common.prototypes.PrototypeRegistry;
import frontierstories.common.simulation.GameClock;
import frontierstories.common.simulation.SquadRoster;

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
    private final PrototypeRegistry prototypes;
    private DeveloperInput developer;
    private final UUID localPlayerId;
    protected final SquadRoster roster;
    private SquadInput squadInput;
    private UiStage stage;
    private PauseMenu pauseMenu;
    private PresentationPipeline presentation;

    protected GameScreen(AudioService audioService, GameClock clock, Runnable returnToMenu,
                         SpaceBackdrop backdrop, SpriteRegistry sprites, UUID localPlayerId, PrototypeRegistry prototypes) {
        this.prototypes = prototypes;
        this.localPlayerId = localPlayerId;
        roster = new SquadRoster(entityRegistry, localPlayerId);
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
        var selection = new SquadSelection(roster, sprites);
        squadInput = new SquadInput(context, localPlayerId, selection);
        presentation.addSystem(new RouteRenderSystem(context, selection.members(), squadInput));
        presentation.addSystem(new SpriteRenderSystem(context, sprites));
        var time = new GameTimeSystem(context, clock);
        presentation.addSystem(time);

        var hud = new Table();
        hud.setFillParent(true);
        hud.setTouchable(Touchable.childrenOnly);
        hud.bottom();
        var squad = new SquadBar(stage.theme(), sprites, viewport().getCamera(), input, selection);
        var left = new Table();
        left.setTouchable(Touchable.childrenOnly);
        left.add(new SquadTabs(stage.theme(), selection)).minWidth(0).growX().padBottom(6).row();
        left.add(squad).grow();
        hud.add(left).grow().pad(12, 12, 6, 6);
        var right = new Table();
        right.setTouchable(Touchable.childrenOnly);
        if (stage.settings().showFps()) {
            right.add(new FpsDisplay(stage.theme())).top().right().padTop(12).row();
        }
        right.add(time.panel()).expand().bottom().right().padBottom(6);
        hud.add(right).fillY().padRight(12).row();
        Runnable openDeveloper = null;
        if (new GeneralSettings().developerMode()) {
            developer = new DeveloperInput(context, prototypes, sprites);
            var editor = new EntityEditorWindow(stage, entityRegistry, prototypes, sprites, roster);
            var window = new DeveloperWindow(stage, developer, editor::edit);
            openDeveloper = window::open;
        }
        hud.add(new GameBar(stage, selection, openDeveloper, pauseMenu::open)).colspan(2).growX();
        stage.addActor(new SelectionOverlay(context, squadInput));
        stage.addActor(hud);
    }

    @Override
    public void show() {
        if (stage == null) {
            stage = new UiStage();
            pauseMenu = new PauseMenu(stage, returnToMenu);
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
        if (Gdx.input.getInputProcessor() != processors) {
            previousInput = Gdx.input.getInputProcessor();
            processors.clear();
            processors.addProcessor(new InputAdapter() {
                @Override
                public boolean keyDown(int keycode) {
                    if (keycode != Input.Keys.ESCAPE) return false;
                    if (developer != null && developer.cancel()) return true;
                    if (!squadInput.cancel() && !stage.closeTopModal()) pauseMenu.open();
                    return true;
                }
            });
            if (previousInput != null) {
                processors.addProcessor(previousInput);
            }
            processors.addProcessor(stage);
            if (developer != null) processors.addProcessor(developer);
            processors.addProcessor(squadInput);
            processors.addProcessor(input);
            Gdx.input.setInputProcessor(processors);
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
        if (developer != null) developer.cancel();
        if (squadInput != null) squadInput.cancel();
        input.reset();
    }

    @Override
    public void hide() {
        detachInput();
    }

    private void detachInput() {
        if (developer != null) developer.cancel();
        if (squadInput != null) squadInput.cancel();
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
            squadInput = null;
            developer = null;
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
