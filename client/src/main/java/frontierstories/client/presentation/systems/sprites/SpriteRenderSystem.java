package frontierstories.client.presentation.systems.sprites;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import frontierstories.client.presentation.PresentationContext;
import frontierstories.client.presentation.PresentationSystem;
import frontierstories.common.components.SpriteComponent;
import frontierstories.common.components.TransformComponent;
import frontierstories.common.ecs.Entity;

public final class SpriteRenderSystem extends PresentationSystem {
    private final SpriteBatch batch = new SpriteBatch();
    private final SpriteRegistry sprites;

    public SpriteRenderSystem(PresentationContext context, SpriteRegistry sprites) {
        super(context);
        this.sprites = sprites;
    }

    @Override
    public void update(Iterable<Entity> entities, float delta) {
        batch.setProjectionMatrix(context().viewport().getCamera().combined);
        batch.begin();
        for (var entity : entities) {
            var sprite = entity.get(SpriteComponent.class);
            var transform = entity.get(TransformComponent.class);
            if (sprite == null || transform == null) continue;
            for (var layer : sprite.layers()) {
                var region = sprites.frame(layer.sprite(), transform.direction());
                int rgb = layer.rgb();
                batch.setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, 1);
                batch.draw(region, transform.x() - region.getRegionWidth() / 2f,
                    transform.y() - region.getRegionHeight() / 2f);
            }
        }
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
