package frontierstories.client.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;
import frontierstories.client.config.GraphicsSettings;
import frontierstories.client.config.SessionSettings;
import org.lwjgl.opengl.GL;

import java.util.Arrays;
import java.util.Comparator;

import static org.lwjgl.opengl.GL30.GL_COLOR_ATTACHMENT0;
import static org.lwjgl.opengl.GL30.GL_COLOR_BUFFER_BIT;
import static org.lwjgl.opengl.GL30.GL_DRAW_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER_COMPLETE;
import static org.lwjgl.opengl.GL30.GL_MAX_SAMPLES;
import static org.lwjgl.opengl.GL30.GL_MULTISAMPLE;
import static org.lwjgl.opengl.GL30.GL_NEAREST;
import static org.lwjgl.opengl.GL30.GL_READ_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.GL_RENDERBUFFER;
import static org.lwjgl.opengl.GL30.GL_RGBA8;
import static org.lwjgl.opengl.GL30.glBindFramebuffer;
import static org.lwjgl.opengl.GL30.glBindRenderbuffer;
import static org.lwjgl.opengl.GL30.glBlitFramebuffer;
import static org.lwjgl.opengl.GL30.glCheckFramebufferStatus;
import static org.lwjgl.opengl.GL30.glDeleteFramebuffers;
import static org.lwjgl.opengl.GL30.glDeleteRenderbuffers;
import static org.lwjgl.opengl.GL30.glEnable;
import static org.lwjgl.opengl.GL30.glFramebufferRenderbuffer;
import static org.lwjgl.opengl.GL30.glGenFramebuffers;
import static org.lwjgl.opengl.GL30.glGenRenderbuffers;
import static org.lwjgl.opengl.GL30.glGetInteger;
import static org.lwjgl.opengl.GL30.glRenderbufferStorageMultisample;

final class DesktopDisplay extends Lwjgl3WindowAdapter implements SessionSettings.Display {
    private GraphicsSettings current;

    private boolean focused = true;

    private int framebuffer;

    private int color;

    private int width;

    private int height;

    private int samples;

    private boolean rendering;

    private int maximum = -1;

    DesktopDisplay(GraphicsSettings settings) {
        current = settings;
    }

    @Override
    public void focusLost() {
        focused = false;
        Gdx.graphics.setForegroundFPS(current.backgroundFpsLimit);
    }

    @Override
    public void focusGained() {
        focused = true;
        Gdx.graphics.setForegroundFPS(current.fpsLimit);
    }

    @Override
    public int maxSamples() {
        if (maximum < 0) maximum = GL.getCapabilities().OpenGL30 ? glGetInteger(GL_MAX_SAMPLES) : 0;
        return maximum;
    }

    @Override
    public void apply(GraphicsSettings next) {
        if (next.msaa > maxSamples()) throw new IllegalArgumentException("settings.displayError");
        if (current.displayMode != next.displayMode || current.width != next.width || current.height != next.height) {
            if (!changeMode(next)) {
                changeMode(current);
                throw new IllegalArgumentException("settings.displayError");
            }
        }
        Gdx.graphics.setVSync(next.vsync);
        Gdx.graphics.setForegroundFPS(focused ? next.fpsLimit : next.backgroundFpsLimit);
        current = next;
    }

    private boolean changeMode(GraphicsSettings settings) {
        var graphics = Gdx.graphics;
        if (settings.displayMode == GraphicsSettings.DisplayMode.FULLSCREEN) {
            var mode = Arrays.stream(graphics.getDisplayModes())
                .filter(m -> m.width == settings.width && m.height == settings.height)
                .max(Comparator.comparingInt(m -> m.refreshRate));
            return mode.isPresent() && graphics.setFullscreenMode(mode.get());
        }
        boolean borderless = settings.displayMode == GraphicsSettings.DisplayMode.BORDERLESS;
        var desktop = graphics.getDisplayMode();
        graphics.setUndecorated(borderless);
        int w = borderless ? desktop.width : settings.width;
        int h = borderless ? desktop.height : settings.height;
        if (!graphics.setWindowedMode(w, h)) return false;
        var monitor = graphics.getMonitor();
        ((Lwjgl3Graphics) graphics).getWindow().setPosition(monitor.virtualX + (desktop.width - w) / 2,
            monitor.virtualY + (desktop.height - h) / 2);
        return true;
    }

    // GLFW fixes the window sample count at creation. Resolve a resizable multisample target instead.
    @Override
    public void beginFrame() {
        int w = Gdx.graphics.getBackBufferWidth();
        int h = Gdx.graphics.getBackBufferHeight();
        int count = Math.min(current.msaa, maxSamples());
        if (count != samples || w != width || h != height) dispose();
        if (count == 0 || w <= 0 || h <= 0) return;
        if (framebuffer == 0) {
            width = w;
            height = h;
            samples = count;
            framebuffer = glGenFramebuffers();
            color = glGenRenderbuffers();
            glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
            glBindRenderbuffer(GL_RENDERBUFFER, color);
            glRenderbufferStorageMultisample(GL_RENDERBUFFER, samples, GL_RGBA8, width, height);
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, color);
            glBindRenderbuffer(GL_RENDERBUFFER, 0);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                glBindFramebuffer(GL_FRAMEBUFFER, 0);
                dispose();
                maximum = 0;
                Gdx.app.error("Display", "Multisampling unavailable for this framebuffer");
                return;
            }
        } else {
            glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
        }
        glEnable(GL_MULTISAMPLE);
        rendering = true;
    }

    @Override
    public void endFrame() {
        if (!rendering) return;
        glBindFramebuffer(GL_READ_FRAMEBUFFER, framebuffer);
        glBindFramebuffer(GL_DRAW_FRAMEBUFFER, 0);
        glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, GL_COLOR_BUFFER_BIT, GL_NEAREST);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        rendering = false;
    }

    @Override
    public void dispose() {
        if (framebuffer != 0) glDeleteFramebuffers(framebuffer);
        if (color != 0) glDeleteRenderbuffers(color);
        framebuffer = color = samples = 0;
    }
}
