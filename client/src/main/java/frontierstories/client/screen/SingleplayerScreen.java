package frontierstories.client.screen;

import frontierstories.client.audio.AudioService;
import frontierstories.client.input.InputAction;
import frontierstories.client.input.InputActions;
import frontierstories.client.input.InputService;
import frontierstories.client.presentation.systems.background.render.SpaceBackdrop;
import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.common.Identifier;
import frontierstories.common.components.NameComponent;
import frontierstories.common.components.OwnerComponent;
import frontierstories.common.prototypes.PrototypeRegistry;
import frontierstories.common.simulation.GameClock;
import frontierstories.common.simulation.MovementSystem;
import frontierstories.common.simulation.SimulationContext;
import frontierstories.common.simulation.SimulationPipeline;

import java.util.List;
import java.util.UUID;

public class SingleplayerScreen extends GameScreen {
    private final SimulationContext simulationContext;
    private final List<InputAction> speedActions = clock().speeds().stream().map(InputActions::timeSpeed).toList();
    private SimulationPipeline simulation;

    public SingleplayerScreen(AudioService audioService, Runnable returnToMenu,
                              SpaceBackdrop backdrop, SpriteRegistry sprites, PrototypeRegistry prototypes) {
        super(audioService, new GameClock(), returnToMenu, backdrop, sprites, UUID.randomUUID(), prototypes);
        simulationContext = new SimulationContext(entityRegistry(), events(), clock(), prototypes);
        var owner = new OwnerComponent(localPlayerId());
        var human = Identifier.parse("frontierstories:human");
        for (int i = 0; i < 16; i++) {
            var unit = prototypes.spawn(human, entityRegistry(), (i % 4) * 40, (i / 4) * 40)
                .add(owner)
                .add(new NameComponent("Alex"));
            int index = i / roster.capacity();
            if (index >= roster.squads().size() && roster.canCreate()) roster.create();
            if (index < roster.squads().size()) roster.assign(unit, roster.squads().get(index));
        }
        speedActions.forEach(this::registerOptionalAction);
    }

    protected void registerSimulationSystems(SimulationPipeline simulation, SimulationContext context) {
        simulation.addSystem(new MovementSystem(context));
    }

    @Override
    public void show() {
        super.show();
        if (simulation == null) {
            simulation = new SimulationPipeline(simulationContext);
            try {
                registerSimulationSystems(simulation, simulationContext);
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
    protected void updateGame(InputService input, float delta) {
        if (input.isJustPressed(InputActions.TIME_PAUSE)) clock().togglePause();
        for (int i = 0; i < speedActions.size(); i++) {
            if (input.isJustPressed(speedActions.get(i))) clock().setSpeed(clock().speeds().get(i));
        }
        float simulationDelta = clock().advance(delta);
        if (simulationDelta > 0f) simulation.update(simulationDelta);
    }

    @Override
    public void dispose() {
        try {
            if (simulation != null) {
                simulation.dispose();
            }
        } finally {
            simulation = null;
            super.dispose();
        }
    }
}
