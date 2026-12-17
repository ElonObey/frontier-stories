package frontierstories.common.components;

import frontierstories.common.ecs.Component;
import frontierstories.common.ecs.Entity;

import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;
import java.util.function.Consumer;

public record MovementComponent(float speed, float velocityX, float velocityY, List<Target> route) implements Component {
    static Consumer<Entity> define(ComponentForm form, MovementComponent initial) {
        var start = initial == null ? new MovementComponent(64) : initial;
        var speed = form.number("speed", start.speed());
        var vx = form.number("velocityX", start.velocityX());
        var vy = form.number("velocityY", start.velocityY());
        var points = start.route().stream().map(p -> p.x() + "," + p.y()).collect(Collectors.joining("; "));
        var route = form.text("route (x,y; x,y)", points);
        return entity -> {
            var current = initial == null ? start : entity.get(MovementComponent.class);
            var path = points.equals(route.value()) ? current.route() : parseRoute(route.value());
            float x = vx.orCurrent(current.velocityX());
            float y = vy.orCurrent(current.velocityY());
            if (path.isEmpty() && (x != current.velocityX() || y != current.velocityY()) && (x != 0 || y != 0)) {
                throw new IllegalArgumentException("editor.velocityRoute");
            }
            entity.add(new MovementComponent(speed.orCurrent(current.speed()), path.isEmpty() ? 0 : x,
                path.isEmpty() ? 0 : y, path));
        };
    }

    private static List<Target> parseRoute(String value) {
        var result = new ArrayList<Target>();
        if (value.isBlank()) return result;
        for (var point : value.split(";", -1)) {
            var pair = point.split(",", -1);
            if (pair.length != 2) throw new IllegalArgumentException("editor.invalidRoute");
            result.add(new Target(ComponentForm.parseNumber(pair[0]), ComponentForm.parseNumber(pair[1])));
        }
        return result;
    }

    public MovementComponent {
        if (!(speed >= 1 && speed <= 512)) throw new IllegalArgumentException("editor.invalidSpeed");
        if (!Float.isFinite(velocityX) || !Float.isFinite(velocityY)) {
            throw new IllegalArgumentException("editor.invalidNumber");
        }
        route = List.copyOf(route);
    }

    public MovementComponent(float speed) {
        this(speed, 0, 0, List.of());
    }

    public MovementComponent withDestination(Target target, boolean append) {
        if (!append || route.isEmpty()) {
            return new MovementComponent(speed, velocityX, velocityY, List.of(target));
        }
        var points = new ArrayList<>(route);
        points.add(target);
        return new MovementComponent(speed, velocityX, velocityY, points);
    }

    public record Target(float x, float y) {
        public Target {
            if (!Float.isFinite(x) || !Float.isFinite(y)) throw new IllegalArgumentException("Invalid destination");
        }
    }
}
