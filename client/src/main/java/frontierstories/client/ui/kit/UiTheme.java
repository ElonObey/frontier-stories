package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class UiTheme implements Disposable {
    private final List<Texture> textures = new ArrayList<>();
    private final BitmapFont font;
    private final BitmapFont heading;
    public final Label.LabelStyle label;
    public final Label.LabelStyle title;
    public final TextButton.TextButtonStyle accent;
    public final TextButton.TextButtonStyle warning;
    public final Drawable header = solid("28211e");
    public final TextButton.TextButtonStyle close = new TextButton.TextButtonStyle();
    public final Drawable divider = solid("493d34");
    public final Drawable panel = surface(316, 538, "191617", "514236", false);
    public final TextButton.TextButtonStyle primary;
    public final TextButton.TextButtonStyle danger;

    public UiTheme() {
        var generator = new FreeTypeFontGenerator(Gdx.files.classpath("assets/fonts/oswald/Oswald.ttf"));
        try {
            var params = new FreeTypeFontGenerator.FreeTypeFontParameter();
            params.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "\u00d7";
            params.size = 18;
            font = generator.generateFont(params);
            params.size = 28;
            heading = generator.generateFont(params);
        } finally {
            generator.dispose();
        }
        label = new Label.LabelStyle(font, Color.valueOf("e1ebff"));
        accent = textButton("83e5ff");
        warning = textButton("ffbd76");
        title = new Label.LabelStyle(heading, Color.valueOf("948576"));
        close.font = font;
        close.fontColor = Color.valueOf("cfbcaa");
        close.overFontColor = Color.valueOf("ff625c");
        close.downFontColor = Color.valueOf("e33d37");
        primary = button("493b32", "89725c", "e3ceb7");
        danger = button("3b2b26", "724f42", "c6ac98");
        primary.disabled = surface(270, 38, "282322", "443b34", true);
        primary.disabledFontColor = Color.valueOf("948779");
    }

    private TextButton.TextButtonStyle textButton(String checked) {
        var style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.valueOf("abb9cb");
        style.overFontColor = Color.WHITE;
        style.downFontColor = Color.valueOf("70abbf");
        style.checkedFontColor = Color.valueOf(checked);
        return style;
    }

    private TextButton.TextButtonStyle button(String face, String edge, String text) {
        var style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.valueOf(text);
        style.up = surface(270, 38, face, edge, true);
        style.over = surface(270, 38, face, "c4a684", true);
        style.overFontColor = Color.valueOf("fff0da");
        style.down = surface(270, 38, "302521", edge, true);
        style.pressedOffsetY = -1;
        return style;
    }

    private Texture upload(Pixmap map) {
        try {
            var texture = new Texture(map);
            textures.add(texture);
            return texture;
        } finally {
            map.dispose();
        }
    }

    private Drawable solid(String color) {
        var map = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        map.setBlending(Pixmap.Blending.None);
        map.setColor(Color.valueOf(color));
        map.fill();
        return new TextureRegionDrawable(upload(map));
    }

    private Drawable surface(int width, int height, String face, String edge, boolean button) {
        var map = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        var random = new Random(42);
        var base = Color.valueOf(face);
        var rim = Color.valueOf(edge);
        var tint = new Color();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int dx = Math.min(x, width - 1 - x);
                int dy = Math.min(y, height - 1 - y);
                int inset = Math.min(dx, dy);
                boolean border = inset < (button ? 2 : 3);
                float light = 1f + (random.nextFloat() - 0.5f) * (border ? 0.36f : 0.12f);
                if (border && (x > width / 2 && dx == inset || y > height / 2 && dy == inset)) {
                    light *= 0.7f;
                }
                tint.set(border ? rim : base);
                if (button && inset == 0) tint.set(Color.BLACK);
                if (button && dx == 5 && dy == 5) tint.set(rim);
                map.drawPixel(x, y, Color.rgba8888(tint.mul(light, light, light, 1f)));
            }
        }
        var background = new NinePatchDrawable(new NinePatch(upload(map), 7, 7, 7, 7));
        background.setMinHeight(14);
        return background;
    }

    @Override
    public void dispose() {
        textures.forEach(Texture::dispose);
        font.dispose();
        heading.dispose();
    }
}
