package frontierstories.client.ui.kit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;

final class UiBatch extends SpriteBatch {
    private UiTheme theme;

    void setTheme(UiTheme theme) {
        this.theme = theme;
    }

    private final Matrix4 screen = new Matrix4();

    private float[] glyphs = new float[0];

    UiBatch(UiTheme theme) {
        this.theme = theme;
    }

    @Override
    public void draw(Texture texture, float[] vertices, int offset, int count) {
        if (!theme.isFontPage(texture)) {
            super.draw(texture, vertices, offset, count);
            return;
        }

        // Snap after Scene2D translations, without modifying the cached text layout.
        var m = screen.set(getProjectionMatrix()).mul(getTransformMatrix()).val;
        float halfWidth = Gdx.graphics.getBackBufferWidth() * 0.5f;
        float halfHeight = Gdx.graphics.getBackBufferHeight() * 0.5f;
        float sx = halfWidth * m[Matrix4.M00];
        float sy = halfHeight * m[Matrix4.M11];
        float tx = halfWidth * (1f + m[Matrix4.M03]);
        float ty = halfHeight * (1f + m[Matrix4.M13]);
        if (sx == 0 || sy == 0) return;
        if (glyphs.length < count) glyphs = new float[count];
        System.arraycopy(vertices, offset, glyphs, 0, count);
        for (int i = 0; i < count; i += 5) {
            glyphs[i] = (Math.round(glyphs[i] * sx + tx) - tx) / sx;
            glyphs[i + 1] = (Math.round(glyphs[i + 1] * sy + ty) - ty) / sy;
        }
        super.draw(texture, glyphs, 0, count);
    }
}
