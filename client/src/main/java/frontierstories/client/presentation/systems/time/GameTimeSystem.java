package frontierstories.client.presentation.systems.time;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.client.ui.components.TimeControls;
import frontierstories.client.ui.components.TimeDisplay;
import frontierstories.common.ecs.Entity;
import frontierstories.common.simulation.GameClock;

public final class GameTimeSystem extends PresentationSystem {
    private final GameClock clock;
    private final BitmapFont font = new BitmapFont();
    private final Table panel = new Table();
    private final TimeDisplay display = new TimeDisplay(font);
    private final TimeControls controls;
    private long displayedMinute = -1;

    public GameTimeSystem(PresentationContext context, GameClock clock) {
        super(context);
        this.clock = clock;
        controls = new TimeControls(font, clock.speeds(), clock::setSpeed);
        panel.setFillParent(true);
        panel.bottom().right().padRight(18).padBottom(12);
        panel.add(display).right().padBottom(4).row();
        panel.add(controls).right();
        context.stage().addActor(panel);
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        if (displayedMinute != clock.elapsedMinutes()) {
            displayedMinute = clock.elapsedMinutes();
            display.setDate(clock.date());
        }
        controls.setSpeed(clock.speed());
    }

    @Override
    public void dispose() {
        panel.remove();
        font.dispose();
    }
}
