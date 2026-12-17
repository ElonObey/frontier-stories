package frontierstories.client.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.common.Identifier;
import frontierstories.common.ecs.Entity;
import frontierstories.common.prototypes.PrototypeRegistry;

import java.util.List;
import java.util.function.Consumer;

public final class DeveloperInput extends InputAdapter {
    private final PresentationContext context;

    private final PrototypeRegistry prototypes;

    private final SpriteRegistry sprites;

    private final Vector2 point = new Vector2();

    private Identifier prototype;

    private boolean deleting;

    private Consumer<Entity> editor;

    public DeveloperInput(PresentationContext context, PrototypeRegistry prototypes, SpriteRegistry sprites) {
        this.context = context;
        this.prototypes = prototypes;
        this.sprites = sprites;
    }

    public List<Identifier> prototypes() {
        return prototypes.entityIds();
    }

    public Identifier prototype() { return prototype; }

    public boolean deleting() { return deleting; }

    public boolean editing() { return editor != null; }

    public void toggleEdit(Consumer<Entity> openEditor) {
        boolean active = editing();
        cancel();
        if (!active) editor = openEditor;
    }

    public void toggleSpawn(Identifier id) {
        editor = null;
        deleting = false;
        prototype = id.equals(prototype) ? null : id;
    }

    public void toggleDelete() {
        editor = null;
        prototype = null;
        deleting = !deleting;
    }

    public boolean cancel() {
        boolean active = prototype != null || deleting || editing();
        editor = null;
        prototype = null;
        deleting = false;
        return active;
    }

    @Override
    public boolean touchDown(int x, int y, int pointer, int button) {
        if (pointer != 0 || (prototype == null && !deleting && !editing())) return false;
        if (button == Input.Buttons.RIGHT) return cancel();
        if (button != Input.Buttons.LEFT) return false;
        var stage = context.stage();
        var hit = stage.screenToStageCoordinates(point.set(x, y));
        var actor = stage.hit(hit.x, hit.y, true);
        if (actor != null && actor != stage.getRoot()) return false;
        context.viewport().unproject(point.set(x, y));
        var registry = context.entityRegistry();
        if (prototype != null) {
            prototypes.spawn(prototype, registry, point.x, point.y);
        } else {
            Entity target = null;
            for (var entity : registry.entities()) {
                if (sprites.intersects(entity, point.x, point.y, point.x, point.y)) target = entity;
            }
            if (target != null && editing()) {
                var openEditor = editor;
                cancel();
                openEditor.accept(target);
            } else if (target != null && deleting) {
                registry.removeEntity(target);
            }
        }
        return true;
    }
}
