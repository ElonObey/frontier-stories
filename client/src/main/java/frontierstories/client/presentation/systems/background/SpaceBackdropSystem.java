package frontierstories.client.presentation.systems.background;

import frontierstories.client.config.GraphicsSettings;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.client.presentation.systems.background.render.SpaceBackdrop;
import frontierstories.common.ecs.Entity;
import frontierstories.common.simulation.GameClock;

public final class SpaceBackdropSystem extends PresentationSystem {
    private final SpaceBackdrop backdrop;
    private final boolean animated = new GraphicsSettings().backgroundAnimation;
    private final GameClock clock;

    public SpaceBackdropSystem(PresentationContext context, GameClock clock, SpaceBackdrop backdrop) {
        super(context);
        this.clock = clock;
        this.backdrop = backdrop;
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        backdrop.draw(context().viewport(), animated ? clock.elapsedSeconds() : 0);
    }

    @Override
    public void dispose() {
        backdrop.dispose();
    }
}
