package frontierstories.client.ui.components;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import frontierstories.client.input.SquadInput;
import frontierstories.client.presentation.PresentationContext;

public final class SelectionOverlay extends Actor {
    private final SquadInput input;

    private final Drawable accent;

    private final Vector2 first = new Vector2();

    private final Vector2 last = new Vector2();

    public SelectionOverlay(PresentationContext context, SquadInput input) {
        this.input = input;
        var stage = context.stage();
        accent = stage.theme().swatch(stage.settings().color("accent"));
        setTouchable(Touchable.disabled);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float color = batch.getPackedColor();
        if (input.selectionBox(first, last)) {
            float x = Math.round(Math.min(first.x, last.x));
            float y = Math.round(Math.min(first.y, last.y));
            float width = Math.max(1, Math.round(Math.abs(first.x - last.x)));
            float height = Math.max(1, Math.round(Math.abs(first.y - last.y)));
            batch.setColor(1, 1, 1, parentAlpha * 0.16f);
            accent.draw(batch, x, y, width, height);
            batch.setColor(1, 1, 1, parentAlpha);
            accent.draw(batch, x, y, width, 1);
            accent.draw(batch, x, y + height - 1, width, 1);
            accent.draw(batch, x, y, 1, height);
            accent.draw(batch, x + width - 1, y, 1, height);
        }
        batch.setPackedColor(color);
    }
}
