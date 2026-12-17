package frontierstories.common.simulation;

import frontierstories.common.components.MovementComponent;
import frontierstories.common.components.MovementComponent.Target;
import frontierstories.common.components.OwnerComponent;
import frontierstories.common.components.SquadComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.components.TransformComponent.Direction;
import frontierstories.common.ecs.Entity;
import frontierstories.common.event.EventRegistry.Subscription;

import java.util.UUID;

public final class MovementSystem implements SimulationSystem {
    public record Order(UUID playerId, Entity member, Target target, boolean append) { }

    private final Subscription orders;

    public MovementSystem(SimulationContext context) {
        orders = context.events().subscribe(Order.class, order -> {
            var member = order.member();
            var squad = member.get(SquadComponent.class);
            var owner = member.get(OwnerComponent.class);
            if (owner == null || !owner.playerId().equals(order.playerId())) return;
            var motion = member.get(MovementComponent.class);
            if (squad == null || !squad.playerId().equals(order.playerId()) || motion == null
                    || !context.entityRegistry().contains(member) || member.get(TransformComponent.class) == null) return;
            member.add(motion.withDestination(order.target(), order.append()));
        });
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        if (!(delta > 0) || !Float.isFinite(delta)) return;
        int steps = (int) Math.ceil(delta * 60);
        for (var entity : entities) {
            var motion = entity.get(MovementComponent.class);
            if (motion == null || motion.route().isEmpty()) continue;
            var transform = entity.get(TransformComponent.class);
            if (transform != null) move(entity, transform, motion, steps, delta / steps);
        }
    }

    private static void move(Entity entity, TransformComponent transform, MovementComponent motion,
                             int steps, float dt) {
        float x = transform.x();
        float y = transform.y();
        float vx = motion.velocityX();
        float vy = motion.velocityY();
        float acceleration = motion.speed() * 5f;
        var route = motion.route();
        int next = 0;
        var direction = transform.direction();
        for (int i = 0; i < steps; i++) {
            var target = route.get(next);
            float dx = target.x() - x;
            float dy = target.y() - y;
            float distance = (float) Math.hypot(dx, dy);
            if (distance <= 2f) {
                x = target.x();
                y = target.y();
                vx = vy = 0;
                if (++next == route.size()) break;
                continue;
            }
            float speed = Math.min(motion.speed(), (float) Math.sqrt(2 * acceleration * distance));
            float changeX = dx / distance * speed - vx;
            float changeY = dy / distance * speed - vy;
            float change = (float) Math.hypot(changeX, changeY);
            float factor = change > acceleration * dt ? acceleration * dt / change : 1f;
            float nextX = vx + changeX * factor;
            float nextY = vy + changeY * factor;
            x += (vx + nextX) * 0.5f * dt;
            y += (vy + nextY) * 0.5f * dt;
            vx = nextX;
            vy = nextY;
            if (Math.abs(vx) > Math.abs(vy)) direction = vx > 0 ? Direction.EAST : Direction.WEST;
            else if (vy != 0) direction = vy > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        entity.add(new TransformComponent(x, y, direction));
        entity.add(new MovementComponent(motion.speed(), vx, vy,
            next == 0 ? route : route.subList(next, route.size())));
    }

    @Override
    public void dispose() {
        orders.close();
    }
}
