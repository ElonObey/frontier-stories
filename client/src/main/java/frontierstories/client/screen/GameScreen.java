package frontierstories.client.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import frontierstories.client.audio.AudioService;
import frontierstories.client.config.ControlSettings;
import frontierstories.client.input.InputService;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationPipeline;
import frontierstories.client.presentation.systems.background.SpaceBackdropSystem;
import frontierstories.client.presentation.systems.camera.CameraControlSystem;
import frontierstories.common.ecs.EntityRegistry;
import frontierstories.common.event.EventBus;

public abstract class GameScreen extends Screen {
    private final EventBus events = new EventBus();
    private final EntityRegistry entityRegistry = new EntityRegistry();
    private final InputService input = new InputService(new ControlSettings());
    private final InputMultiplexer processors = new InputMultiplexer();
    private InputProcessor previousInput;
    private final PresentationContext presentationContext;
    private PresentationPipeline presentation;

    protected GameScreen(AudioService audioService) {
        presentationContext = new PresentationContext(entityRegistry, events, viewport(), audioService, input);
    }

    protected EntityRegistry entityRegistry() {
        return entityRegistry;
    }

    protected EventBus events() {
        return events;
    }

    protected void registerPresentationSystems(PresentationPipeline presentation, PresentationContext context) {
        presentation.addSystem(new CameraControlSystem(context));
        presentation.addSystem(new SpaceBackdropSystem(context));
    }

    @Override
    public void show() {
        if (Gdx.input.getInputProcessor() != processors) {
            previousInput = Gdx.input.getInputProcessor();
            processors.clear();
            if (previousInput != null) {
                processors.addProcessor(previousInput);
            }
            processors.addProcessor(input);
            Gdx.input.setInputProcessor(processors);
        }
        if (presentation == null) {
            presentation = new PresentationPipeline(presentationContext);
            try {
                registerPresentationSystems(presentation, presentationContext);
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
    public void render(float delta) {
        events.dispatch();
        super.render(delta);
        input.beginFrame(Gdx.input);
        try {
            presentation.update(delta);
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
            entityRegistry.clear();
            events.clear();
            super.dispose();
        }
    }
}
