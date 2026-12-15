package frontierstories.client.input;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.common.components.MovementComponent;
import frontierstories.common.components.MovementComponent.Target;
import frontierstories.common.components.SquadComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;
import frontierstories.common.simulation.MovementSystem.Order;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SquadOrders extends InputAdapter {
    private static final float SPACING = 48f;
    private static final float DRAG_THRESHOLD = 6f;
    private final PresentationContext context;
    private final UUID playerId;
    private final Set<Entity> selected;
    private final Vector2 start = new Vector2();
    private final Vector2 pointer = new Vector2();
    private final Vector2 origin = new Vector2();
    private final Vector2 world = new Vector2();
    private List<Entity> ordered = List.of();
    private boolean dragging;
    private int activeButton = -1;

    public SquadOrders(PresentationContext context, UUID playerId, Set<Entity> selected) {
        this.context = context;
        this.playerId = playerId;
        this.selected = selected;
    }

    private boolean canMove(Entity member) {
        var squad = member.get(SquadComponent.class);
        return squad != null && playerId.equals(squad.playerId()) && context.entityRegistry().contains(member)
            && member.get(TransformComponent.class) != null && member.get(MovementComponent.class) != null;
    }

    @Override
    public boolean touchDown(int x, int y, int pointerId, int button) {
        if (pointerId != 0 || !ordered.isEmpty()
                || !context.inputService().matchesButton(InputActions.SQUAD_MOVE, button)) return false;
        var stage = context.stage();
        var point = stage.screenToStageCoordinates(world.set(x, y));
        var hit = stage.hit(point.x, point.y, true);
        if (hit != null && hit != stage.getRoot()) return false;
        ordered = selected.stream().filter(this::canMove).toList();
        if (ordered.isEmpty()) return false;
        activeButton = button;
        start.set(x, y);
        pointer.set(start);
        context.viewport().unproject(origin.set(start));
        dragging = false;
        return true;
    }

    @Override
    public boolean touchDragged(int x, int y, int pointerId) {
        if (pointerId != 0 || ordered.isEmpty()) return false;
        pointer.set(x, y);
        dragging |= pointer.dst2(start) >= DRAG_THRESHOLD * DRAG_THRESHOLD;
        return true;
    }

    @Override
    public boolean touchUp(int x, int y, int pointerId, int button) {
        if (button != activeButton || !touchDragged(x, y, pointerId)) return false;
        destinations().forEach((member, target) -> context.events().publish(new Order(playerId, member, target)));
        return cancel();
    }

    @Override
    public boolean touchCancelled(int x, int y, int pointerId, int button) {
        return pointerId == 0 && button == activeButton && cancel();
    }

    public boolean cancel() {
        boolean active = !ordered.isEmpty();
        activeButton = -1;
        ordered = List.of();
        dragging = false;
        return active;
    }

    public Map<Entity, Target> preview() {
        return dragging ? destinations() : Map.of();
    }

    private Map<Entity, Target> destinations() {
        context.viewport().unproject(world.set(pointer));
        var members = ordered.stream().filter(this::canMove).toList();
        if (members.isEmpty()) return Map.of();
        var targets = new LinkedHashMap<Entity, Target>();
        if (dragging && members.size() > 1) {
            var axis = new Vector2(world).sub(origin);
            float spacing = Math.max(SPACING, axis.len() / (members.size() - 1));
            if (axis.isZero()) axis.set(1, 0);
            axis.nor();
            var sorted = members.stream().sorted(Comparator.comparingDouble(member -> {
                var position = member.get(TransformComponent.class);
                return axis.dot(position.x(), position.y());
            })).toList();
            for (int i = 0; i < sorted.size(); i++) {
                targets.put(sorted.get(i), new Target(origin.x + axis.x * spacing * i, origin.y + axis.y * spacing * i));
            }
        } else {
            targets.put(members.getFirst(), new Target(world.x, world.y));
            int count = members.size() - 1;
            double radius = count <= 2 ? SPACING : Math.max(SPACING, SPACING / (2 * Math.sin(Math.PI / count)));
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                targets.put(members.get(i + 1), new Target(world.x + (float) (radius * Math.cos(angle)),
                    world.y + (float) (radius * Math.sin(angle))));
            }
        }
        return targets;
    }
}
