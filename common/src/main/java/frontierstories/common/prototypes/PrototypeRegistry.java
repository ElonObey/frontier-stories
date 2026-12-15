package frontierstories.common.prototypes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import frontierstories.common.Identifier;
import frontierstories.common.components.AppearanceComponent;
import frontierstories.common.components.BodyComponent;
import frontierstories.common.components.MovementComponent;
import frontierstories.common.components.SpriteComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;
import frontierstories.common.ecs.EntityRegistry;
import frontierstories.common.prototypes.EntityPrototype.ComponentFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class PrototypeRegistry {
    private static final String ROOT = "/data/prototypes/";
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();
    private final Map<Identifier, EntityPrototype> prototypes = new HashMap<>();
    private final Map<Identifier, BodyComponent.Slot> bodyParts = new HashMap<>();

    private PrototypeRegistry() {}

    public static PrototypeRegistry load() {
        var registry = new PrototypeRegistry();
        try (var index = reader("index.txt")) {
            var files = index.lines().filter(file -> !file.isBlank()).toList();
            for (var file : files) if (file.startsWith("body_parts/")) registry.loadFile(file);
            for (var file : files) if (!file.startsWith("body_parts/")) registry.loadFile(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read prototype index", e);
        }
        return registry;
    }

    public BodyComponent.Slot bodySlot(Identifier id) {
        var slot = bodyParts.get(id);
        if (slot == null) throw new IllegalArgumentException("Unknown body part: " + id);
        return slot;
    }

    public List<Identifier> entityIds() {
        return prototypes.keySet().stream().sorted(java.util.Comparator.comparing(Identifier::toString)).toList();
    }

    public Entity spawn(Identifier id, EntityRegistry entities, float x, float y) {
        var prototype = prototypes.get(id);
        if (prototype == null) throw new IllegalArgumentException("Unknown entity prototype: " + id);
        return prototype.spawn(entities, x, y);
    }

    private static BufferedReader reader(String file) {
        var input = PrototypeRegistry.class.getResourceAsStream(ROOT + file);
        if (input == null) throw new IllegalArgumentException("Missing resource: " + ROOT + file);
        return new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
    }

    private void loadFile(String file) {
        try (var reader = reader(file)) {
            var data = JSON.fromJson(reader, JsonObject.class);
            if (data == null) throw new IllegalArgumentException("Empty prototype file");
            if (file.startsWith("body_parts/")) {
                for (var key : data.keySet()) {
                    var id = Identifier.parse(key);
                    var slot = BodyComponent.Slot.parse(requiredString(data, key));
                    if (bodyParts.putIfAbsent(id, slot) != null) {
                        throw new IllegalArgumentException("Duplicate body part: " + id);
                    }
                }
                return;
            }
            if (!data.has("components") || !data.get("components").isJsonObject()) {
                throw new IllegalArgumentException("Expected a components object");
            }
            var id = Identifier.parse(requiredString(data, "id"));
            var components = new ArrayList<ComponentFactory>();
            for (var entry : data.getAsJsonObject("components").entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    throw new IllegalArgumentException("Expected an object for " + entry.getKey());
                }
                components.add(component(entry.getKey(), entry.getValue().getAsJsonObject()));
            }
            if (components.isEmpty()) throw new IllegalArgumentException("Empty prototype: " + id);
            if (prototypes.putIfAbsent(id, new EntityPrototype(id, components)) != null) {
                throw new IllegalArgumentException("Duplicate prototype: " + id);
            }
        } catch (IOException | RuntimeException e) {
            throw new IllegalArgumentException("Cannot load " + ROOT + file + ": " + e.getMessage(), e);
        }
    }

    private ComponentFactory component(String type, JsonObject data) {
        return switch (type) {
            case "movement" -> {
                var value = data.get("speed");
                if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()
                        || !(value.getAsFloat() >= 1 && value.getAsFloat() <= 512)) {
                    throw new IllegalArgumentException("Expected movement.speed between 1 and 512");
                }
                float speed = value.getAsFloat();
                yield (x, y) -> new MovementComponent(speed);
            }
            case "transform" -> {
                var direction = TransformComponent.Direction.valueOf(
                    requiredString(data, "direction").toUpperCase(Locale.ROOT));
                yield (x, y) -> new TransformComponent(x, y, direction);
            }
            case "sprite" -> {
                if (!data.has("layers") || !data.get("layers").isJsonArray()) {
                    throw new IllegalArgumentException("Expected an array for sprite.layers");
                }
                var layers = new ArrayList<SpriteComponent.Layer>();
                for (var value : data.getAsJsonArray("layers")) {
                    if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                        throw new IllegalArgumentException("Expected a sprite ID in sprite.layers");
                    }
                    layers.add(new SpriteComponent.Layer(Identifier.parse(value.getAsString())));
                }
                var sprite = new SpriteComponent(layers);
                yield (x, y) -> sprite;
            }
            case "body" -> {
                if (!data.has("parts") || !data.get("parts").isJsonObject()) {
                    throw new IllegalArgumentException("Expected an object for body.parts");
                }
                var parts = new EnumMap<BodyComponent.Slot, Identifier>(BodyComponent.Slot.class);
                var assignments = data.getAsJsonObject("parts");
                for (var key : assignments.keySet()) {
                    var slot = BodyComponent.Slot.parse(key);
                    if (assignments.get(key).isJsonNull()) continue;
                    var id = Identifier.parse(requiredString(assignments, key));
                    if (bodySlot(id) != slot) {
                        throw new IllegalArgumentException("Body part " + id + " does not fit slot " + key);
                    }
                    parts.put(slot, id);
                }
                yield (x, y) -> new BodyComponent(parts);
            }
            case "appearance" -> {
                var body = AppearanceComponent.BodyType.valueOf(
                    requiredString(data, "bodyType").toUpperCase(Locale.ROOT));
                var color = requiredString(data, "skinColor");
                if (!color.matches("#[0-9a-fA-F]{6}")) {
                    throw new IllegalArgumentException("Expected #RRGGBB for skinColor");
                }
                int rgb = Integer.parseInt(color.substring(1), 16);
                yield (x, y) -> new AppearanceComponent(body, rgb);
            }
            default -> throw new IllegalArgumentException("Unknown component: " + type);
        };
    }

    private static String requiredString(JsonObject data, String field) {
        var value = data.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
                || value.getAsString().isBlank()) {
            throw new IllegalArgumentException("Expected a non-empty string for " + field);
        }
        return value.getAsString().strip();
    }
}
