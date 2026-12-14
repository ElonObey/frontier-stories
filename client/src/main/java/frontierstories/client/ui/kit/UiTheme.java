package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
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
    private final BitmapFont clockFont;
    public final Label.LabelStyle label;
    public final Label.LabelStyle title;
    public final Label.LabelStyle clockTime;
    public final TextButton.TextButtonStyle accent;
    public final TextButton.TextButtonStyle warning;
    public final ScrollPane.ScrollPaneStyle scrollPane = new ScrollPane.ScrollPaneStyle();
    public final Drawable header = solid("28211e");
    public final TextButton.TextButtonStyle restore = new TextButton.TextButtonStyle();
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

            params.characters = "0123456789:";
            params.kerning = false;
            clockFont = generator.generateFont(params);
            clockFont.setFixedWidthGlyphs("0123456789");
        } finally {
            generator.dispose();
        }
        label = new Label.LabelStyle(font, Color.valueOf("cfbcaa"));
        clockTime = new Label.LabelStyle(clockFont, Color.valueOf("ffd49a"));
        title = new Label.LabelStyle(font, Color.valueOf("948576"));
        scrollPane.vScroll = solid("382e28");
        scrollPane.vScrollKnob = solid("a48568");
        scrollPane.vScrollKnob.setMinWidth(6);
        scrollPane.vScrollKnob.setMinHeight(24);
        var arrows = restoreIcon();
        restore.font = font;
        restore.up = arrows.tint(label.fontColor);
        restore.over = arrows.tint(Color.valueOf("ffd49a"));
        restore.down = arrows.tint(Color.valueOf("a48568"));
        var cross = closeIcon();
        close.font = font;
        close.up = cross.tint(label.fontColor);
        close.over = cross.tint(Color.valueOf("ff625c"));
        close.down = cross.tint(Color.valueOf("e33d37"));
        primary = button("493b32", "89725c", "e3ceb7");
        danger = button("3b2b26", "724f42", "c6ac98");
        primary.disabled = surface(270, 38, "282322", "443b34", true);
        accent = toggleButton("604731", "bc8c56", "ffd49a");
        warning = toggleButton("5b3228", "b76449", "ffb29a");
        primary.disabledFontColor = Color.valueOf("948779");
    }

    private TextButton.TextButtonStyle toggleButton(String face, String edge, String text) {
        var style = new TextButton.TextButtonStyle(primary);
        style.up = surface(36, 38, "282322", "443b34", true);
        style.over = surface(36, 38, "493b32", "c4a684", true);
        style.down = surface(36, 38, "302521", edge, true);
        style.fontColor = Color.valueOf("c1b09e");
        style.checked = surface(36, 38, face, edge, true);
        style.checkedOver = surface(36, 38, face, "d6af87", true);
        style.checkedFontColor = Color.valueOf(text);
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

    private TextureRegionDrawable restoreIcon() {
        var map = new Pixmap(22, 28, Pixmap.Format.RGBA8888);
        map.setColor(Color.WHITE);
        map.drawLine(16, 8, 12, 12);
        map.drawLine(12, 9, 12, 12);
        map.drawLine(12, 12, 15, 12);

        map.drawLine(5, 19, 9, 15);
        map.drawLine(6, 15, 9, 15);
        map.drawLine(9, 15, 9, 18);
        return new TextureRegionDrawable(upload(map));
    }

    private TextureRegionDrawable closeIcon() {
        var map = new Pixmap(22, 28, Pixmap.Format.RGBA8888);
        map.setColor(Color.WHITE);
        map.drawLine(5, 8, 16, 19);
        map.drawLine(5, 19, 16, 8);
        return new TextureRegionDrawable(upload(map));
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
        if (!button) background.setMinWidth(14);
        background.setMinHeight(14);
        return background;
    }

    @Override
    public void dispose() {
        textures.forEach(Texture::dispose);
        clockFont.dispose();
        font.dispose();
    }
}
