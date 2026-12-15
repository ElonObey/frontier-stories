package frontierstories.client.input;

import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.common.components.SpriteComponent;
import frontierstories.common.components.SquadComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class SquadSelection {
    private final UUID playerId;
    private final SpriteRegistry sprites;
    private final LinkedHashSet<Entity> selected = new LinkedHashSet<>();
    private final Set<Entity> view = Collections.unmodifiableSet(selected);

    public SquadSelection(UUID playerId, SpriteRegistry sprites) {
        this.playerId = playerId;
        this.sprites = sprites;
    }

    public Entity primary() {
        return selected.isEmpty() ? null : selected.getLast();
    }

    public Set<Entity> members() {
        return view;
    }

    public boolean owns(Entity entity) {
        var squad = entity.get(SquadComponent.class);
        return squad != null && playerId.equals(squad.playerId());
    }

    public void retain(List<Entity> visible) {
        selected.retainAll(visible);
    }

    public void cycle(List<Entity> visible, int step) {
        if (visible.isEmpty()) return;
        var current = primary();
        int index = current == null ? -1 : visible.indexOf(current);
        if (index < 0) {
            select(step > 0 ? visible.getFirst() : visible.getLast(), false);
        } else {
            select(visible.get(Math.floorMod(index + step, visible.size())), false);
        }
    }

    public void toggleAll(List<Entity> visible) {
        if (selected.containsAll(visible)) selected.clear();
        else selected.addAll(visible);
    }

    public void select(Entity member, boolean extend) {
        if (!owns(member)) return;
        if (!extend) selected.clear();
        if (!selected.add(member)) selected.remove(member);
    }

    void selectWorld(Iterable<Entity> entities, float x, float y, float endX, float endY,
                     boolean box, boolean extend) {
        if (box && !extend) selected.clear();
        float left = Math.min(x, endX), right = Math.max(x, endX);
        float top = Math.min(y, endY), bottom = Math.max(y, endY);
        Entity hit = null;
        for (var member : entities) {
            if (!owns(member)) continue;
            var position = member.get(TransformComponent.class);
            var sprite = member.get(SpriteComponent.class);
            if (position == null || sprite == null) continue;
            for (var layer : sprite.layers()) {
                var frame = sprites.frame(layer.sprite(), position.direction());
                float halfWidth = frame.getRegionWidth() / 2f, halfHeight = frame.getRegionHeight() / 2f;
                if (position.x() + halfWidth < left || position.x() - halfWidth > right
                        || position.y() + halfHeight < top || position.y() - halfHeight > bottom) continue;
                if (box) selected.add(member);
                else hit = member; // Last drawn member is on top.
                break;
            }
        }
        if (hit != null) select(hit, extend);
    }
}
