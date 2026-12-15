package frontierstories.client.presentation.systems.movement;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import frontierstories.client.input.SquadOrders;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.common.components.MovementComponent;
import frontierstories.common.components.MovementComponent.Target;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;

import java.util.Set;

public final class RouteRenderSystem extends PresentationSystem {
    private final ShapeRenderer lines = new ShapeRenderer();
    private final Set<Entity> selected;
    private final SquadOrders orders;

    public RouteRenderSystem(PresentationContext context, Set<Entity> selected, SquadOrders orders) {
        super(context);
        this.selected = selected;
        this.orders = orders;
        lines.setColor(Color.valueOf(context.stage().settings().color("muted")));
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        var viewport = context().viewport();
        if (viewport.getScreenWidth() <= 0) return;
        var preview = orders.preview();
        if (selected.isEmpty() && preview.isEmpty()) return;
        var camera = (OrthographicCamera) viewport.getCamera();
        float pixel = viewport.getWorldWidth() * camera.zoom / viewport.getScreenWidth();
        lines.setProjectionMatrix(camera.combined);
        lines.begin(ShapeRenderer.ShapeType.Filled);
        for (var member : selected) {
            var position = member.get(TransformComponent.class);
            var motion = member.get(MovementComponent.class);
            if (position == null || motion == null) continue;
            var target = preview.getOrDefault(member, motion.target());
            if (target != null) {
                lines.rectLine(position.x(), position.y(), target.x(), target.y(), pixel);
            }
        }
        Target previous = null;
        for (var target : preview.values()) {
            if (previous != null) lines.rectLine(previous.x(), previous.y(), target.x(), target.y(), pixel);
            lines.circle(target.x(), target.y(), 3 * pixel, 12);
            previous = target;
        }
        lines.end();
    }

    @Override
    public void dispose() {
        lines.dispose();
    }
}
