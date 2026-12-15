package frontierstories.client.ui.components;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import frontierstories.client.input.InputActions;
import frontierstories.client.input.InputService;
import frontierstories.client.presentation.systems.sprites.PortraitComponent;
import frontierstories.client.presentation.systems.sprites.SpriteRegistry;
import frontierstories.client.ui.kit.UiTheme;
import frontierstories.client.ui.kit.text.UiLabel;
import frontierstories.common.components.NameComponent;
import frontierstories.common.components.SpriteComponent;
import frontierstories.common.components.SquadComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;
import frontierstories.common.ecs.EntityRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class SquadBar extends WidgetGroup {
    private static final float WIDTH = 140, HEIGHT = 30, GAP = 2;
    private final EntityRegistry entities;
    private final UUID playerId;
    private final SpriteRegistry sprites;
    private final Camera camera;
    private final UiTheme theme;
    private final Button.ButtonStyle style;
    private final List<Entity> visible = new ArrayList<>();
    private final List<Card> cards = new ArrayList<>();
    private final Set<Entity> selected;
    private final InputService input;

    public SquadBar(UiTheme theme, EntityRegistry entities, UUID playerId, SpriteRegistry sprites, Camera camera,
                    InputService input, Set<Entity> selected) {
        this.selected = selected;
        this.input = input;
        this.entities = entities;
        this.playerId = playerId;
        this.sprites = sprites;
        this.camera = camera;
        this.theme = theme;
        style = new Button.ButtonStyle(theme.primary);
        style.up = null;
        style.checked = theme.accent.up;
        setTouchable(Touchable.childrenOnly);
        setTransform(false);
    }

    @Override
    public void layout() {
        if (cards.isEmpty()) return;
        int rows = Math.max(1, (int) ((getHeight() + GAP) / (HEIGHT + GAP)));
        int columns = (cards.size() + rows - 1) / rows;
        float width = Math.min(WIDTH, Math.max(0, (getWidth() + GAP) / columns - GAP));
        for (int i = 0; i < cards.size(); i++) {
            float x = (i / rows) * (width + GAP);
            float y = getHeight() - HEIGHT - (i % rows) * (HEIGHT + GAP);
            cards.get(i).button().setBounds(x, y, width, HEIGHT);
        }
    }

    @Override
    public void act(float delta) {
        visible.clear();
        for (var entity : entities.entities()) {
            var squad = entity.get(SquadComponent.class);
            if (squad != null && playerId.equals(squad.playerId())) visible.add(entity);
        }
        boolean rebuild = cards.size() != visible.size();
        for (int i = 0; !rebuild && i < cards.size(); i++) {
            rebuild = cards.get(i).member() != visible.get(i);
        }
        if (rebuild) {
            clearChildren();
            cards.clear();
            selected.retainAll(visible);
            for (var member : visible) {
                var card = createCard(member);
                cards.add(card);
                addActor(card.button());
            }
            invalidateHierarchy();
        }
        if (input.isJustPressed(InputActions.SQUAD_ALL)) {
            if (selected.containsAll(visible)) selected.clear();
            else selected.addAll(visible);
        } else {
            int count = Math.min(visible.size(), InputActions.SQUAD_MEMBERS.size());
            for (int i = 0; i < count; i++) {
                if (input.isJustPressed(InputActions.SQUAD_MEMBERS.get(i))) select(visible.get(i));
            }
        }
        for (var card : cards) {
            var name = card.member().get(NameComponent.class);
            card.name().setText(name == null ? "" : name.nickname());
            card.button().setChecked(selected.contains(card.member()));
        }
        super.act(delta);
    }

    private void select(Entity member) {
        if (!input.isPressed(InputActions.SQUAD_MULTI)) selected.clear();
        if (!selected.add(member)) selected.remove(member);
    }

    private Card createCard(Entity member) {
        var button = new Button(style);
        button.setProgrammaticChangeEvents(false);
        button.pad(2);
        var portrait = new Actor() {
            @Override
            public void draw(Batch batch, float parentAlpha) {
                var head = member.get(PortraitComponent.class);
                var sprite = head == null ? member.get(SpriteComponent.class) : head.sprite();
                if (sprite == null) return;
                float color = batch.getPackedColor();
                for (var layer : sprite.layers()) {
                    var frame = sprites.frame(layer.sprite(), TransformComponent.Direction.SOUTH);
                    int rgb = layer.rgb();
                    batch.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f,
                        parentAlpha * theme.opacity);
                    if (head != null) {
                        // The face is centered at (15.5, 6.5) in the 32px south-facing frame.
                        int top = frame.getRegionY() - (frame.isFlipY() ? frame.getRegionHeight() : 0);
                        batch.draw(frame.getTexture(), getX(), getY(), getWidth(), getHeight(),
                            frame.getRegionX() + 9, top, 13, 13, false, false);
                    } else {
                        batch.draw(frame, getX(), getY() + getHeight(), getWidth(), -getHeight());
                    }
                }
                batch.setPackedColor(color);
            }
        };
        portrait.setTouchable(Touchable.disabled);
        button.add(portrait).size(26).padRight(6);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                select(member);
                var transform = member.get(TransformComponent.class);
                if (getTapCount() == 2 && transform != null) {
                    camera.position.set(transform.x(), transform.y(), camera.position.z);
                    camera.update();
                }
            }
        });
        var name = new UiLabel("", theme.smallLabel, Align.left);
        name.setEllipsis(true);
        name.setTouchable(Touchable.disabled);
        button.add(name).minWidth(0).growX().padRight(8);
        return new Card(member, button, name);
    }

    private record Card(Entity member, Button button, UiLabel name) {}
}
